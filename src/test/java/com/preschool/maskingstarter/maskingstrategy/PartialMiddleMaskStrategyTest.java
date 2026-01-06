package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.dto.Config;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class PartialMiddleMaskStrategyTest {

    private final PartialMiddleMaskStrategy strategy = new PartialMiddleMaskStrategy();

    @Test
    void mask_shouldReturnNull_whenInputIsNull() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 2, 2, '*', 0);
        assertThat(strategy.mask(null, cfg)).isNull();
    }

    @Test
    void mask_shouldReturnEmpty_whenInputIsEmpty() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 2, 2, '*', 0);
        assertThat(strategy.mask("", cfg)).isEmpty();
    }

    @Test
    void mask_shouldKeepHeadAndTailAndMaskMiddle() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 3, 3, '*', 0);
        assertThat(strategy.mask("password123", cfg)).isEqualTo("pas*****123");
    }

    @Test
    void mask_shouldHandleWhenHeadAndTailOverlap() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 3, 3, '*', 0);
        assertThat(strategy.mask("hello", cfg)).isEqualTo("hel*lo");
    }

    @Test
    void mask_shouldMaskAtLeastOneCharacter_whenInputIsCoveredByHeadAndTail() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 2, 2, '*', 0);
        assertThat(strategy.mask("test", cfg)).isEqualTo("te*st");
    }

    @Test
    void mask_shouldUseFixedMaskLength_whenFixedMaskLenIsSet() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 2, 2, '*', 10);
        assertThat(strategy.mask("password", cfg)).isEqualTo("pa**********rd");
    }

    @Test
    void mask_shouldKeepZeroHeadAndTail_whenBothAreZero() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 0, 0, '*', 0);
        assertThat(strategy.mask("test", cfg)).isEqualTo("****");
    }

    @Test
    void mask_shouldHandleSingleCharacter() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 0, 0, '*', 0);
        assertThat(strategy.mask("a", cfg)).isEqualTo("*");
    }

    @Test
    void mask_shouldHandleTwoCharacters() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 1, 1, '*', 0);
        assertThat(strategy.mask("ab", cfg)).isEqualTo("a*b");
    }

    @Test
    void mask_shouldUseDifferentMaskChar() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 2, 2, '#', 0);
        assertThat(strategy.mask("secret", cfg)).isEqualTo("se##et");
    }

    @Test
    void mask_shouldAdjustTailWhenHeadIsLargerThanInput() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 10, 3, '*', 0);
        assertThat(strategy.mask("short", cfg)).isEqualTo("short*");
    }

    @Test
    void mask_shouldHandleWhenOnlyHeadFits() {
        Config cfg = Config.of(true, MaskType.PARTIAL_MIDDLE, 4, 2, '*', 0);
        assertThat(strategy.mask("test", cfg)).isEqualTo("test*");
    }

    @ParameterizedTest
    @MethodSource("provideTestCases")
    void mask_shouldHandleVariousInputs(String input, Config cfg, String expected) {
        assertThat(strategy.mask(input, cfg)).isEqualTo(expected);
    }

    static Stream<Arguments> provideTestCases() {
        return Stream.of(
            Arguments.of("a", Config.of(true, MaskType.PARTIAL_MIDDLE, 0, 0, '*', 0), "*"),
            Arguments.of("abc", Config.of(true, MaskType.PARTIAL_MIDDLE, 1, 1, '*', 0), "a*c"),
            Arguments.of("test@email.com", Config.of(true, MaskType.PARTIAL_MIDDLE, 4, 4, '*', 0), "test******.com"),
            Arguments.of("1234567890", Config.of(true, MaskType.PARTIAL_MIDDLE, 3, 3, 'X', 0), "123XXXX890"),
            Arguments.of("card1234", Config.of(true, MaskType.PARTIAL_MIDDLE, 4, 4, '*', 6), "card******1234"),
            Arguments.of("ab", Config.of(true, MaskType.PARTIAL_MIDDLE, 1, 1, '*', 0), "a*b"),
            Arguments.of("email@domain.com", Config.of(true, MaskType.PARTIAL_MIDDLE, 5, 4, '*', 0), "email*******.com")
        );
    }
}
