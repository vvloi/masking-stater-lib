package com.preschool.maskingstarter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.AnnotationIntrospectorPair;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SensitiveFieldMaskingIntrospectorTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        var custom = new SensitiveFieldMaskingIntrospector();
        var defaults = new JacksonAnnotationIntrospector();
        objectMapper.setAnnotationIntrospector(AnnotationIntrospectorPair.pair(custom, defaults));
    }

    // Test classes
    static class SimpleUser {
        @SensitiveData(maskType = MaskType.FULL)
        private String password;

        @SensitiveData(maskType = MaskType.PARTIAL_RIGHT, visiblePrefixLength = 3)
        private String email;

        private String username;

        public SimpleUser() {
        }

        public SimpleUser(String password, String email, String username) {
            this.password = password;
            this.email = email;
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }
    }

    record UserRecord(
        @SensitiveData(maskType = MaskType.FULL) String password,
        @SensitiveData(maskType = MaskType.PARTIAL_MIDDLE, visiblePrefixLength = 2, visibleSuffixLength = 2) String phone,
        String name
    ) {}

    @Test
    void serialize_shouldMaskPasswordWithFullMask() throws Exception {
        SimpleUser user = new SimpleUser("secret123", "user@example.com", "john");

        String json = objectMapper.writeValueAsString(user);

        assertThat(json).contains("\"password\":\"*********\"");
        assertThat(json).contains("\"username\":\"john\"");
    }

    @Test
    void serialize_shouldMaskEmailWithPartialRightMask() throws Exception {
        SimpleUser user = new SimpleUser("secret123", "user@example.com", "john");

        String json = objectMapper.writeValueAsString(user);

        assertThat(json).contains("\"email\":\"use*************\"");
    }

    @Test
    void serialize_shouldNotMaskNonSensitiveFields() throws Exception {
        SimpleUser user = new SimpleUser("secret123", "user@example.com", "john");

        String json = objectMapper.writeValueAsString(user);

        assertThat(json).contains("\"username\":\"john\"");
        assertThat(json).doesNotContain("john*");
    }

    @Test
    void serialize_shouldMaskRecordComponents() throws Exception {
        UserRecord user = new UserRecord("password123", "0123456789", "John Doe");

        String json = objectMapper.writeValueAsString(user);

        assertThat(json).contains("\"password\":\"***********\"");
        assertThat(json).contains("\"phone\":\"01******89\"");
        assertThat(json).contains("\"name\":\"John Doe\"");
    }

    @Test
    void deserialize_shouldNotMask_whenDeserializing() throws Exception {
        String json = "{\"password\":\"secret123\",\"email\":\"user@example.com\",\"username\":\"john\"}";

        SimpleUser user = objectMapper.readValue(json, SimpleUser.class);

        // Deserialization should not mask values
        assertThat(user.getPassword()).isEqualTo("secret123");
        assertThat(user.getEmail()).isEqualTo("user@example.com");
        assertThat(user.getUsername()).isEqualTo("john");
    }

    @Test
    void serialize_shouldHandleNullValues() throws Exception {
        SimpleUser user = new SimpleUser(null, null, "john");

        String json = objectMapper.writeValueAsString(user);

        assertThat(json).contains("\"password\":null");
        assertThat(json).contains("\"email\":null");
        assertThat(json).contains("\"username\":\"john\"");
    }

    @Test
    void serialize_shouldHandleEmptyStrings() throws Exception {
        SimpleUser user = new SimpleUser("", "", "john");

        String json = objectMapper.writeValueAsString(user);

        assertThat(json).contains("\"password\":\"\"");
        assertThat(json).contains("\"email\":\"\"");
    }

    static class MultiLevelMasking {
        @SensitiveData(maskType = MaskType.FULL, maskChar = "#")
        private String secret;

        @SensitiveData(maskType = MaskType.PARTIAL_LEFT, visibleSuffixLength = 4, maskChar = "X")
        private String cardNumber;

        public MultiLevelMasking(String secret, String cardNumber) {
            this.secret = secret;
            this.cardNumber = cardNumber;
        }

        public String getSecret() {
            return secret;
        }

        public String getCardNumber() {
            return cardNumber;
        }
    }

    @Test
    void serialize_shouldUseCustomMaskChar() throws Exception {
        MultiLevelMasking data = new MultiLevelMasking("topsecret", "1234567890123456");

        String json = objectMapper.writeValueAsString(data);

        assertThat(json).contains("\"secret\":\"#########\"");
        assertThat(json).contains("\"cardNumber\":\"XXXXXXXXXXXX3456\"");
    }
}
