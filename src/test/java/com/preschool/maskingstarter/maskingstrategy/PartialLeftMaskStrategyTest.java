package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.dto.Config;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class PartialLeftMaskStrategyTest {

    private final PartialLeftMaskStrategy strategy = new PartialLeftMaskStrategy();

    @Test
    void mask_shouldReturnNull_whenInputIsNull() {
        Config cfg = Config.of(true, MaskType.PARTIAL_LEFT, 0, 3, '*', 0);
        assertThat(strategy.mask(null, cfg)).isNull();
    }

    @Test
    void mask_shouldReturnEmpty_whenInputIsEmpty() {
        Config cfg = Config.of(true, MaskType.PARTIAL_LEFT, 0, 3, '*', 0);
        assertThat(strategy.mask("", cfg)).isEmpty();
    }

    @Test
    void mask_shouldMaskHeadAndKeepTail() {
        Config cfg = Config.of(true, MaskType.PARTIAL_LEFT, 0, 4, '*', 0);
        assertThat(strategy.mask("password123", cfg)).isEqualTo("*******d123");
    }

    @Test
    void mask_shouldKeepAllWhenKeepTailIsLargerThanInputLength() {
        Config cfg = Config.of(true, MaskType.PARTIAL_LEFT, 0, 20, '*', 0);
        assertThat(strategy.mask("short", cfg)).isEqualTo("*short");
    }

    @Test
    void mask_shouldMaskAtLeastOneCharacter_whenKeepTailEqualsInputLength() {
        Config cfg = Config.of(true, MaskType.PARTIAL_LEFT, 0, 5, '*', 0);
        assertThat(strategy.mask("hello", cfg)).isEqualTo("*hello");
    }

    @Test
    void mask_shouldUseFixedMaskLength_whenFixedMaskLenIsSet() {
        Config cfg = Config.of(true, MaskType.PARTIAL_LEFT, 0, 4, '*', 8);
        assertThat(strategy.mask("password", cfg)).isEqualTo("********word");
    }

    @Test
    void mask_shouldKeepZeroTail_whenKeepTailIsZero() {
        Config cfg = Config.of(true, MaskType.PARTIAL_LEFT, 0, 0, '*', 0);
        assertThat(strategy.mask("test", cfg)).isEqualTo("****");
    }

    @Test
    void mask_shouldUseDifferentMaskChar() {
        Config cfg = Config.of(true, MaskType.PARTIAL_LEFT, 0, 3, '#', 0);
        assertThat(strategy.mask("secret", cfg)).isEqualTo("###ret");
    }

    @ParameterizedTest
    @MethodSource("provideTestCases")
    void mask_shouldHandleVariousInputs(String input, Config cfg, String expected) {
        assertThat(strategy.mask(input, cfg)).isEqualTo(expected);
    }

    static Stream<Arguments> provideTestCases() {
        return Stream.of(
            Arguments.of("a", Config.of(true, MaskType.PARTIAL_LEFT, 0, 0, '*', 0), "*"),
            Arguments.of("ab", Config.of(true, MaskType.PARTIAL_LEFT, 0, 1, '*', 0), "*b"),
            Arguments.of("test@email.com", Config.of(true, MaskType.PARTIAL_LEFT, 0, 9, '*', 0), "*****email.com"),
            Arguments.of("1234567890", Config.of(true, MaskType.PARTIAL_LEFT, 0, 4, 'X', 0), "XXXXXX7890"),
            Arguments.of("card", Config.of(true, MaskType.PARTIAL_LEFT, 0, 2, '*', 6), "******rd")
        );
    }
}
