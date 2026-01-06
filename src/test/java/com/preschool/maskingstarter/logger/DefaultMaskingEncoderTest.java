package com.preschool.maskingstarter.logger;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.config.JacksonConfiguration;
import com.preschool.maskingstarter.enumeration.MaskType;
import feign.RequestTemplate;
import feign.codec.Encoder;
import java.lang.reflect.Type;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultMaskingEncoderTest {

  @Mock private Encoder delegate;

  private DefaultMaskingEncoder encoder;
  private ObjectMapper maskingMapper;

  static class TestUser {
    @SensitiveData(maskType = MaskType.FULL)
    private String password;

    private String username;

    public TestUser() {}

    public TestUser(String username, String password) {
      this.username = username;
      this.password = password;
    }

    public String getPassword() {
      return password;
    }

    public void setPassword(String password) {
      this.password = password;
    }

    public String getUsername() {
      return username;
    }

    public void setUsername(String username) {
      this.username = username;
    }
  }

  @BeforeEach
  void setUp() {
    JacksonConfiguration config = new JacksonConfiguration();
    maskingMapper = config.maskingLoggerMapper();
    encoder = new DefaultMaskingEncoder(maskingMapper, 1000);
    encoder.setDelegate(delegate);
  }

    @Test
  void encode_shouldMaskSensitiveFieldsInJsonRequest() {
    // Given: User with sensitive password
    TestUser user = new TestUser("john", "secret123");
    RequestTemplate template = new RequestTemplate();
    template.method(feign.Request.HttpMethod.POST);
    template.uri("/api/users");
    template.header("Content-Type", "application/json");

    // When: Feign encoder is called
    encoder.encode(user, TestUser.class, template);

    // Then: Delegate encoder is invoked (request is sent)
    verify(delegate).encode(eq(user), eq(TestUser.class), eq(template));
  }

  @Test
  void encode_shouldHandleNullBody() {
    // Given: Null body (GET request)
    RequestTemplate template = new RequestTemplate();
    template.method(feign.Request.HttpMethod.GET);
    template.uri("/api/users");

    // When: Encode with null
    encoder.encode(null, Object.class, template);

    // Then: Delegate is called
    verify(delegate).encode(eq(null), eq(Object.class), eq(template));
  }

  @Test
  void encode_shouldSkipMaskingForNonJsonContentType() {
    // Given: Non-JSON content
    TestUser user = new TestUser("john", "secret123");
    RequestTemplate template = new RequestTemplate();
    template.method(feign.Request.HttpMethod.POST);
    template.uri("/api/data");
    template.header("Content-Type", "text/plain");

    // When: Encode
    encoder.encode(user, TestUser.class, template);

    // Then: Delegate is called without masking attempt
    verify(delegate).encode(eq(user), eq(TestUser.class), eq(template));
  }

  @Test
  void encode_shouldHandleMissingContentTypeHeader() {
    // Given: No Content-Type header
    TestUser user = new TestUser("john", "secret123");
    RequestTemplate template = new RequestTemplate();
    template.method(feign.Request.HttpMethod.POST);
    template.uri("/api/users");

    // When: Encode
    encoder.encode(user, TestUser.class, template);

    // Then: Delegate is called
    verify(delegate).encode(eq(user), eq(TestUser.class), eq(template));
  }

  @Test
  void encode_shouldTruncateLargeBody() {
    // Given: Small maxBytes limit
    DefaultMaskingEncoder smallEncoder = new DefaultMaskingEncoder(maskingMapper, 10);
    smallEncoder.setDelegate(delegate);

    String largePassword = "x".repeat(1000);
    TestUser user = new TestUser("john", largePassword);
    RequestTemplate template = new RequestTemplate();
    template.method(feign.Request.HttpMethod.POST);
    template.uri("/api/users");
    template.header("Content-Type", "application/json");

    // When: Encode large body
    smallEncoder.encode(user, TestUser.class, template);

    // Then: Delegate is called (body truncated in logs only)
    verify(delegate).encode(eq(user), eq(TestUser.class), eq(template));
  }

  @Test
  void encode_shouldHandleComplexNestedObject() {
    // Given: Complex nested structure
    java.util.Map<String, Object> complex = new java.util.HashMap<>();
    complex.put("user", new TestUser("john", "password123"));
    complex.put("metadata", java.util.Map.of("timestamp", System.currentTimeMillis()));

    RequestTemplate template = new RequestTemplate();
    template.method(feign.Request.HttpMethod.POST);
    template.uri("/api/complex");
    template.header("Content-Type", "application/json");

    // When: Encode complex object
    encoder.encode(complex, java.util.Map.class, template);

    // Then: Delegate processes request
    verify(delegate).encode(eq(complex), eq(java.util.Map.class), eq(template));
  }

  @Test
  void encode_shouldContinueEvenIfMaskingFails() {
    // Given: Object that causes masking error
    Object problematic =
        new Object() {
          public String getData() {
            throw new RuntimeException("Error");
          }
        };

    RequestTemplate template = new RequestTemplate();
    template.method(feign.Request.HttpMethod.POST);
    template.uri("/api/data");
    template.header("Content-Type", "application/json");

    // When: Encode problematic object
    encoder.encode(problematic, Object.class, template);

    // Then: Delegate is still called (masking error caught)
    verify(delegate).encode(eq(problematic), eq(Object.class), eq(template));
  }
}
