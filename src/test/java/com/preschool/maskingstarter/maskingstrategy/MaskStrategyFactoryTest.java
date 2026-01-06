package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class MaskStrategyFactoryTest {

    @Test
    void getInstance_shouldReturnFullMaskStrategy_whenMaskTypeIsFull() {
        MaskStrategy strategy = MaskStrategyFactory.getInstance(MaskType.FULL);
        assertThat(strategy).isInstanceOf(FullMaskStrategy.class);
    }

    @Test
    void getInstance_shouldReturnPartialRightMaskStrategy_whenMaskTypeIsPartialRight() {
        MaskStrategy strategy = MaskStrategyFactory.getInstance(MaskType.PARTIAL_RIGHT);
        assertThat(strategy).isInstanceOf(PartialRightMaskStrategy.class);
    }

    @Test
    void getInstance_shouldReturnPartialLeftMaskStrategy_whenMaskTypeIsPartialLeft() {
        MaskStrategy strategy = MaskStrategyFactory.getInstance(MaskType.PARTIAL_LEFT);
        assertThat(strategy).isInstanceOf(PartialLeftMaskStrategy.class);
    }

    @Test
    void getInstance_shouldReturnPartialMiddleMaskStrategy_whenMaskTypeIsPartialMiddle() {
        MaskStrategy strategy = MaskStrategyFactory.getInstance(MaskType.PARTIAL_MIDDLE);
        assertThat(strategy).isInstanceOf(PartialMiddleMaskStrategy.class);
    }

    @ParameterizedTest
    @EnumSource(MaskType.class)
    void getInstance_shouldReturnNonNullStrategy_forAllMaskTypes(MaskType maskType) {
        MaskStrategy strategy = MaskStrategyFactory.getInstance(maskType);
        assertThat(strategy).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(MaskType.class)
    void getInstance_shouldReturnSameInstance_whenCalledMultipleTimes(MaskType maskType) {
        MaskStrategy strategy1 = MaskStrategyFactory.getInstance(maskType);
        MaskStrategy strategy2 = MaskStrategyFactory.getInstance(maskType);
        assertThat(strategy1).isSameAs(strategy2);
    }

    @Test
    void getInstance_shouldReturnNull_whenMaskTypeIsNull() {
        MaskStrategy strategy = MaskStrategyFactory.getInstance(null);
        assertThat(strategy).isNull();
    }
}
