package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.dto.Config;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class FullMaskStrategyTest {

    private final FullMaskStrategy strategy = new FullMaskStrategy();

    @Test
    void mask_shouldReturnNull_whenInputIsNull() {
        Config cfg = Config.of(true, MaskType.FULL, 0, 0, '*', 0);
        assertThat(strategy.mask(null, cfg)).isNull();
    }

    @Test
    void mask_shouldReturnEmpty_whenInputIsEmpty() {
        Config cfg = Config.of(true, MaskType.FULL, 0, 0, '*', 0);
        assertThat(strategy.mask("", cfg)).isEmpty();
    }

    @Test
    void mask_shouldMaskAllCharacters_whenFixedMaskLenIsZero() {
        Config cfg = Config.of(true, MaskType.FULL, 0, 0, '*', 0);
        assertThat(strategy.mask("password123", cfg)).isEqualTo("***********");
    }

    @Test
    void mask_shouldMaskWithFixedLength_whenFixedMaskLenIsSet() {
        Config cfg = Config.of(true, MaskType.FULL, 0, 0, '*', 5);
        assertThat(strategy.mask("password123", cfg)).isEqualTo("*****");
    }

    @Test
    void mask_shouldUseDifferentMaskChar_whenMaskCharIsSet() {
        Config cfg = Config.of(true, MaskType.FULL, 0, 0, '#', 0);
        assertThat(strategy.mask("secret", cfg)).isEqualTo("######");
    }

    @ParameterizedTest
    @MethodSource("provideTestCases")
    void mask_shouldHandleVariousInputs(String input, Config cfg, String expected) {
        assertThat(strategy.mask(input, cfg)).isEqualTo(expected);
    }

    static Stream<Arguments> provideTestCases() {
        return Stream.of(
            Arguments.of("a", Config.of(true, MaskType.FULL, 0, 0, '*', 0), "*"),
            Arguments.of("ab", Config.of(true, MaskType.FULL, 0, 0, '*', 0), "**"),
            Arguments.of("test", Config.of(true, MaskType.FULL, 0, 0, 'X', 10), "XXXXXXXXXX"),
            Arguments.of("123456789", Config.of(true, MaskType.FULL, 0, 0, '-', 3), "---"),
            Arguments.of("email@example.com", Config.of(true, MaskType.FULL, 0, 0, '*', 0), "*****************")
        );
    }
}
