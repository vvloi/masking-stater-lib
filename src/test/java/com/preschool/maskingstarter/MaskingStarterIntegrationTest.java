package com.preschool.maskingstarter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.AnnotationIntrospectorPair;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the entire masking starter functionality.
 * Tests the complete flow from annotation to JSON serialization with masking.
 */
@DisplayName("Masking Starter Integration Tests")
class MaskingStarterIntegrationTest {

    private ObjectMapper maskingMapper;
    private ObjectMapper normalMapper;

    @BeforeEach
    void setUp() {
        // Setup masking mapper
        maskingMapper = new ObjectMapper();
        var custom = new SensitiveFieldMaskingIntrospector();
        var defaults = new JacksonAnnotationIntrospector();
        maskingMapper.setAnnotationIntrospector(AnnotationIntrospectorPair.pair(custom, defaults));

        // Setup normal mapper for comparison
        normalMapper = new ObjectMapper();
    }

    @Nested
    @DisplayName("POJO Masking Tests")
    class PojoMaskingTests {

        static class CreditCard {
            @SensitiveData(maskType = MaskType.PARTIAL_MIDDLE, visiblePrefixLength = 4, visibleSuffixLength = 4)
            private String cardNumber;

            @SensitiveData(maskType = MaskType.FULL)
            private String cvv;

            private String holderName;

            public CreditCard(String cardNumber, String cvv, String holderName) {
                this.cardNumber = cardNumber;
                this.cvv = cvv;
                this.holderName = holderName;
            }

            public String getCardNumber() { return cardNumber; }
            public String getCvv() { return cvv; }
            public String getHolderName() { return holderName; }
        }

        @Test
        @DisplayName("Should mask credit card information correctly")
        void shouldMaskCreditCardInfo() throws Exception {
            CreditCard card = new CreditCard("1234567890123456", "123", "John Doe");

            String maskedJson = maskingMapper.writeValueAsString(card);
            String normalJson = normalMapper.writeValueAsString(card);

            // Verify masking is applied
            assertThat(maskedJson).contains("\"cardNumber\":\"1234********3456\"");
            assertThat(maskedJson).contains("\"cvv\":\"***\"");
            assertThat(maskedJson).contains("\"holderName\":\"John Doe\"");

            // Verify normal mapper does not mask
            assertThat(normalJson).contains("\"cardNumber\":\"1234567890123456\"");
            assertThat(normalJson).contains("\"cvv\":\"123\"");
        }
    }

    @Nested
    @DisplayName("Record Masking Tests")
    class RecordMaskingTests {

        record UserProfile(
            String username,
            @SensitiveData(maskType = MaskType.PARTIAL_RIGHT, visiblePrefixLength = 3) String email,
            @SensitiveData(maskType = MaskType.FULL) String password,
            @SensitiveData(maskType = MaskType.PARTIAL_MIDDLE, visiblePrefixLength = 3, visibleSuffixLength = 3) String phone
        ) {}

        @Test
        @DisplayName("Should mask record components correctly")
        void shouldMaskRecordComponents() throws Exception {
            UserProfile user = new UserProfile(
                "johndoe",
                "john.doe@example.com",
                "SuperSecret123",
                "0123456789"
            );

            String json = maskingMapper.writeValueAsString(user);

            assertThat(json).contains("\"username\":\"johndoe\"");
            assertThat(json).contains("\"email\":\"joh*****************\"");
            assertThat(json).contains("\"password\":\"**************\"");
            assertThat(json).contains("\"phone\":\"012****789\"");
        }

        @Test
        @DisplayName("Should handle null values in records")
        void shouldHandleNullValuesInRecords() throws Exception {
            UserProfile user = new UserProfile("johndoe", null, null, null);

            String json = maskingMapper.writeValueAsString(user);

            assertThat(json).contains("\"username\":\"johndoe\"");
            assertThat(json).contains("\"email\":null");
            assertThat(json).contains("\"password\":null");
            assertThat(json).contains("\"phone\":null");
        }
    }

    @Nested
    @DisplayName("Inheritance Masking Tests")
    class InheritanceMaskingTests {

        static class BaseEntity {
            @SensitiveData(maskType = MaskType.FULL)
            protected String secretKey;

            public BaseEntity(String secretKey) {
                this.secretKey = secretKey;
            }

            public String getSecretKey() { return secretKey; }
        }

        static class ExtendedEntity extends BaseEntity {
            @SensitiveData(maskType = MaskType.PARTIAL_RIGHT, visiblePrefixLength = 2)
            private String apiToken;

            private String publicId;

            public ExtendedEntity(String secretKey, String apiToken, String publicId) {
                super(secretKey);
                this.apiToken = apiToken;
                this.publicId = publicId;
            }

            public String getApiToken() { return apiToken; }
            public String getPublicId() { return publicId; }
        }

        @Test
        @DisplayName("Should mask fields from parent and child classes")
        void shouldMaskInheritedFields() throws Exception {
            ExtendedEntity entity = new ExtendedEntity("parent-secret", "child-api-token", "PUBLIC123");

            String json = maskingMapper.writeValueAsString(entity);

            assertThat(json).contains("\"secretKey\":\"*************\"");
            assertThat(json).contains("\"apiToken\":\"ch*************\"");
            assertThat(json).contains("\"publicId\":\"PUBLIC123\"");
        }
    }

    @Nested
    @DisplayName("Custom Mask Character Tests")
    class CustomMaskCharacterTests {

        static class CustomMasking {
            @SensitiveData(maskType = MaskType.FULL, maskChar = "#")
            private String field1;

            @SensitiveData(maskType = MaskType.PARTIAL_RIGHT, visiblePrefixLength = 2, maskChar = "X")
            private String field2;

            @SensitiveData(maskType = MaskType.PARTIAL_LEFT, visibleSuffixLength = 2, maskChar = "-")
            private String field3;

            public CustomMasking(String field1, String field2, String field3) {
                this.field1 = field1;
                this.field2 = field2;
                this.field3 = field3;
            }

            public String getField1() { return field1; }
            public String getField2() { return field2; }
            public String getField3() { return field3; }
        }

        @Test
        @DisplayName("Should use custom mask characters")
        void shouldUseCustomMaskCharacters() throws Exception {
            CustomMasking obj = new CustomMasking("secret", "token123", "password");

            String json = maskingMapper.writeValueAsString(obj);

            assertThat(json).contains("\"field1\":\"######\"");
            assertThat(json).contains("\"field2\":\"toXXXXXX\"");
            assertThat(json).contains("\"field3\":\"------rd\"");
        }
    }

    @Nested
    @DisplayName("Fixed Mask Length Tests")
    class FixedMaskLengthTests {

        static class FixedLengthMasking {
            @SensitiveData(maskType = MaskType.FULL, maskLength = 8)
            private String shortValue;

            @SensitiveData(maskType = MaskType.FULL, maskLength = 8)
            private String longValue;

            @SensitiveData(maskType = MaskType.PARTIAL_RIGHT, visiblePrefixLength = 2, maskLength = 6)
            private String partialFixed;

            public FixedLengthMasking(String shortValue, String longValue, String partialFixed) {
                this.shortValue = shortValue;
                this.longValue = longValue;
                this.partialFixed = partialFixed;
            }

            public String getShortValue() { return shortValue; }
            public String getLongValue() { return longValue; }
            public String getPartialFixed() { return partialFixed; }
        }

        @Test
        @DisplayName("Should use fixed mask length regardless of input length")
        void shouldUseFixedMaskLength() throws Exception {
            FixedLengthMasking obj = new FixedLengthMasking("abc", "verylongpassword", "token");

            String json = maskingMapper.writeValueAsString(obj);

            assertThat(json).contains("\"shortValue\":\"********\"");
            assertThat(json).contains("\"longValue\":\"********\"");
            assertThat(json).contains("\"partialFixed\":\"to******\"");
        }
    }

    @Nested
    @DisplayName("Deserialization Tests")
    class DeserializationTests {

        static class SensitiveDto {
            @SensitiveData(maskType = MaskType.FULL)
            private String secret;

            private String normal;

            public SensitiveDto() {}

            public SensitiveDto(String secret, String normal) {
                this.secret = secret;
                this.normal = normal;
            }

            public String getSecret() { return secret; }
            public void setSecret(String secret) { this.secret = secret; }
            public String getNormal() { return normal; }
            public void setNormal(String normal) { this.normal = normal; }
        }

        @Test
        @DisplayName("Should not mask during deserialization")
        void shouldNotMaskDuringDeserialization() throws Exception {
            String json = "{\"secret\":\"actualSecret\",\"normal\":\"normalValue\"}";

            SensitiveDto dto = maskingMapper.readValue(json, SensitiveDto.class);

            assertThat(dto.getSecret()).isEqualTo("actualSecret");
            assertThat(dto.getNormal()).isEqualTo("normalValue");
        }

        @Test
        @DisplayName("Should mask after serialization of deserialized object")
        void shouldMaskAfterRoundTrip() throws Exception {
            String originalJson = "{\"secret\":\"actualSecret\",\"normal\":\"normalValue\"}";
            
            SensitiveDto dto = maskingMapper.readValue(originalJson, SensitiveDto.class);
            String serializedJson = maskingMapper.writeValueAsString(dto);

            assertThat(serializedJson).contains("\"secret\":\"************\"");
            assertThat(serializedJson).contains("\"normal\":\"normalValue\"");
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        static class EdgeCases {
            @SensitiveData(maskType = MaskType.FULL)
            private String nullValue;

            @SensitiveData(maskType = MaskType.FULL)
            private String emptyValue;

            @SensitiveData(maskType = MaskType.PARTIAL_MIDDLE, visiblePrefixLength = 1, visibleSuffixLength = 1)
            private String singleChar;

            public EdgeCases(String nullValue, String emptyValue, String singleChar) {
                this.nullValue = nullValue;
                this.emptyValue = emptyValue;
                this.singleChar = singleChar;
            }

            public String getNullValue() { return nullValue; }
            public String getEmptyValue() { return emptyValue; }
            public String getSingleChar() { return singleChar; }
        }

        @Test
        @DisplayName("Should handle edge cases correctly")
        void shouldHandleEdgeCases() throws Exception {
            EdgeCases obj = new EdgeCases(null, "", "x");

            String json = maskingMapper.writeValueAsString(obj);

            assertThat(json).contains("\"nullValue\":null");
            assertThat(json).contains("\"emptyValue\":\"\"");
            assertThat(json).contains("\"singleChar\":\"x*\"");
        }
    }
}
