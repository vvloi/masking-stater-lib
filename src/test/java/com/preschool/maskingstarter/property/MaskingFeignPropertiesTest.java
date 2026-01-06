package com.preschool.maskingstarter.property;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MaskingFeignPropertiesTest {

    @Test
    void defaultValues_shouldBeCorrect() {
        MaskingFeignProperties properties = new MaskingFeignProperties();

        assertThat(properties.isEncoderEnabled()).isTrue();
        assertThat(properties.isDecoderEnabled()).isTrue();
        assertThat(properties.isErrorDecoderEnabled()).isTrue();
        assertThat(properties.getMaxLogChars()).isEqualTo(1024);
    }

    @Test
    void setters_shouldUpdateValues() {
        MaskingFeignProperties properties = new MaskingFeignProperties();

        properties.setEncoderEnabled(false);
        properties.setDecoderEnabled(false);
        properties.setErrorDecoderEnabled(false);
        properties.setMaxLogChars(2048);

        assertThat(properties.isEncoderEnabled()).isFalse();
        assertThat(properties.isDecoderEnabled()).isFalse();
        assertThat(properties.isErrorDecoderEnabled()).isFalse();
        assertThat(properties.getMaxLogChars()).isEqualTo(2048);
    }

    @Test
    void maxLogChars_shouldAcceptDifferentValues() {
        MaskingFeignProperties properties = new MaskingFeignProperties();

        properties.setMaxLogChars(512);
        assertThat(properties.getMaxLogChars()).isEqualTo(512);

        properties.setMaxLogChars(4096);
        assertThat(properties.getMaxLogChars()).isEqualTo(4096);

        properties.setMaxLogChars(0);
        assertThat(properties.getMaxLogChars()).isEqualTo(0);
    }
}
