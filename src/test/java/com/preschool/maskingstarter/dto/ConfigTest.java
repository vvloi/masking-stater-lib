package com.preschool.maskingstarter.dto;

import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class ConfigTest {

    @Test
    void of_shouldCreateConfigWithGivenValues() {
        Config config = Config.of(true, MaskType.FULL, 3, 4, '*', 10);
        
        assertThat(config.enabled()).isTrue();
        assertThat(config.type()).isEqualTo(MaskType.FULL);
        assertThat(config.keepHead()).isEqualTo(3);
        assertThat(config.keepTail()).isEqualTo(4);
        assertThat(config.maskChar()).isEqualTo('*');
        assertThat(config.fixedMaskLen()).isEqualTo(10);
    }

    @Test
    void of_shouldNormalizeNegativeKeepHead_toZero() {
        Config config = Config.of(true, MaskType.PARTIAL_RIGHT, -5, 0, '*', 0);
        assertThat(config.keepHead()).isEqualTo(0);
    }

    @Test
    void of_shouldNormalizeNegativeKeepTail_toZero() {
        Config config = Config.of(true, MaskType.PARTIAL_LEFT, 0, -3, '*', 0);
        assertThat(config.keepTail()).isEqualTo(0);
    }

    @Test
    void of_shouldNormalizeNegativeFixedMaskLen_toZero() {
        Config config = Config.of(true, MaskType.FULL, 0, 0, '*', -10);
        assertThat(config.fixedMaskLen()).isEqualTo(0);
    }

    @Test
    void of_shouldAllowZeroValues() {
        Config config = Config.of(false, MaskType.FULL, 0, 0, '*', 0);
        
        assertThat(config.enabled()).isFalse();
        assertThat(config.keepHead()).isEqualTo(0);
        assertThat(config.keepTail()).isEqualTo(0);
        assertThat(config.fixedMaskLen()).isEqualTo(0);
    }

    @Test
    void of_shouldHandleDifferentMaskChars() {
        Config config1 = Config.of(true, MaskType.FULL, 0, 0, '#', 0);
        Config config2 = Config.of(true, MaskType.FULL, 0, 0, 'X', 0);
        Config config3 = Config.of(true, MaskType.FULL, 0, 0, '-', 0);
        
        assertThat(config1.maskChar()).isEqualTo('#');
        assertThat(config2.maskChar()).isEqualTo('X');
        assertThat(config3.maskChar()).isEqualTo('-');
    }

    @ParameterizedTest
    @MethodSource("provideConfigTestCases")
    void of_shouldHandleVariousInputs(boolean enabled, MaskType type, int keepHead, int keepTail, 
                                      char maskChar, int fixedMaskLen, 
                                      int expectedKeepHead, int expectedKeepTail, int expectedFixedMaskLen) {
        Config config = Config.of(enabled, type, keepHead, keepTail, maskChar, fixedMaskLen);
        
        assertThat(config.enabled()).isEqualTo(enabled);
        assertThat(config.type()).isEqualTo(type);
        assertThat(config.keepHead()).isEqualTo(expectedKeepHead);
        assertThat(config.keepTail()).isEqualTo(expectedKeepTail);
        assertThat(config.maskChar()).isEqualTo(maskChar);
        assertThat(config.fixedMaskLen()).isEqualTo(expectedFixedMaskLen);
    }

    static Stream<Arguments> provideConfigTestCases() {
        return Stream.of(
            Arguments.of(true, MaskType.FULL, 5, 3, '*', 10, 5, 3, 10),
            Arguments.of(false, MaskType.PARTIAL_RIGHT, -1, -1, '#', -1, 0, 0, 0),
            Arguments.of(true, MaskType.PARTIAL_LEFT, 100, 200, 'X', 50, 100, 200, 50),
            Arguments.of(true, MaskType.PARTIAL_MIDDLE, 0, 0, '-', 0, 0, 0, 0),
            Arguments.of(false, MaskType.FULL, -10, -20, '*', -30, 0, 0, 0)
        );
    }

    @Test
    void recordConstructor_shouldCreateConfig() {
        Config config = new Config(true, MaskType.PARTIAL_MIDDLE, 2, 3, '*', 5);
        
        assertThat(config.enabled()).isTrue();
        assertThat(config.type()).isEqualTo(MaskType.PARTIAL_MIDDLE);
        assertThat(config.keepHead()).isEqualTo(2);
        assertThat(config.keepTail()).isEqualTo(3);
        assertThat(config.maskChar()).isEqualTo('*');
        assertThat(config.fixedMaskLen()).isEqualTo(5);
    }

    @Test
    void config_shouldSupportRecordEquals() {
        Config config1 = Config.of(true, MaskType.FULL, 3, 4, '*', 10);
        Config config2 = Config.of(true, MaskType.FULL, 3, 4, '*', 10);
        Config config3 = Config.of(false, MaskType.FULL, 3, 4, '*', 10);
        
        assertThat(config1).isEqualTo(config2);
        assertThat(config1).isNotEqualTo(config3);
    }

    @Test
    void config_shouldSupportRecordHashCode() {
        Config config1 = Config.of(true, MaskType.FULL, 3, 4, '*', 10);
        Config config2 = Config.of(true, MaskType.FULL, 3, 4, '*', 10);
        
        assertThat(config1.hashCode()).isEqualTo(config2.hashCode());
    }

    @Test
    void config_shouldSupportRecordToString() {
        Config config = Config.of(true, MaskType.FULL, 3, 4, '*', 10);
        String toString = config.toString();
        
        assertThat(toString).contains("enabled=true");
        assertThat(toString).contains("type=FULL");
        assertThat(toString).contains("keepHead=3");
        assertThat(toString).contains("keepTail=4");
        assertThat(toString).contains("maskChar=*");
        assertThat(toString).contains("fixedMaskLen=10");
    }
}
