package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.dto.Config;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class PartialRightMaskStrategyTest {

    private final PartialRightMaskStrategy strategy = new PartialRightMaskStrategy();

    @Test
    void mask_shouldReturnNull_whenInputIsNull() {
        Config cfg = Config.of(true, MaskType.PARTIAL_RIGHT, 3, 0, '*', 0);
        assertThat(strategy.mask(null, cfg)).isNull();
    }

    @Test
    void mask_shouldReturnEmpty_whenInputIsEmpty() {
        Config cfg = Config.of(true, MaskType.PARTIAL_RIGHT, 3, 0, '*', 0);
        assertThat(strategy.mask("", cfg)).isEmpty();
    }

    @Test
    void mask_shouldKeepHeadAndMaskRest() {
        Config cfg = Config.of(true, MaskType.PARTIAL_RIGHT, 3, 0, '*', 0);
        assertThat(strategy.mask("password123", cfg)).isEqualTo("pas********");
    }

    @Test
    void mask_shouldKeepAllWhenKeepHeadIsLargerThanInputLength() {
        Config cfg = Config.of(true, MaskType.PARTIAL_RIGHT, 20, 0, '*', 0);
        assertThat(strategy.mask("short", cfg)).isEqualTo("short*");
    }

    @Test
    void mask_shouldMaskAtLeastOneCharacter_whenKeepHeadEqualsInputLength() {
        Config cfg = Config.of(true, MaskType.PARTIAL_RIGHT, 5, 0, '*', 0);
        assertThat(strategy.mask("hello", cfg)).isEqualTo("hello*");
    }

    @Test
    void mask_shouldUseFixedMaskLength_whenFixedMaskLenIsSet() {
        Config cfg = Config.of(true, MaskType.PARTIAL_RIGHT, 3, 0, '*', 5);
        assertThat(strategy.mask("password", cfg)).isEqualTo("pas*****");
    }

    @Test
    void mask_shouldKeepZeroHead_whenKeepHeadIsZero() {
        Config cfg = Config.of(true, MaskType.PARTIAL_RIGHT, 0, 0, '*', 0);
        assertThat(strategy.mask("test", cfg)).isEqualTo("****");
    }

    @Test
    void mask_shouldUseDifferentMaskChar() {
        Config cfg = Config.of(true, MaskType.PARTIAL_RIGHT, 2, 0, '#', 0);
        assertThat(strategy.mask("secret", cfg)).isEqualTo("se####");
    }

    @ParameterizedTest
    @MethodSource("provideTestCases")
    void mask_shouldHandleVariousInputs(String input, Config cfg, String expected) {
        assertThat(strategy.mask(input, cfg)).isEqualTo(expected);
    }

    static Stream<Arguments> provideTestCases() {
        return Stream.of(
            Arguments.of("a", Config.of(true, MaskType.PARTIAL_RIGHT, 0, 0, '*', 0), "*"),
            Arguments.of("ab", Config.of(true, MaskType.PARTIAL_RIGHT, 1, 0, '*', 0), "a*"),
            Arguments.of("test@email.com", Config.of(true, MaskType.PARTIAL_RIGHT, 4, 0, '*', 0), "test**********"),
            Arguments.of("1234567890", Config.of(true, MaskType.PARTIAL_RIGHT, 6, 0, 'X', 0), "123456XXXX"),
            Arguments.of("card", Config.of(true, MaskType.PARTIAL_RIGHT, 1, 0, '*', 8), "c********")
        );
    }
}
