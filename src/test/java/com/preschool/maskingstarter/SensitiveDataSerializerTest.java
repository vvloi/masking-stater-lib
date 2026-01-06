package com.preschool.maskingstarter;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SensitiveDataSerializerTest {

    @Mock
    private JsonGenerator jsonGenerator;

    @Mock
    private SerializerProvider serializerProvider;

    @Mock
    private SensitiveData annotation;

    @Test
    void serialize_shouldWriteNullValue_whenValueIsNull() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.FULL);
        when(annotation.maskChar()).thenReturn("*");
        when(annotation.maskLength()).thenReturn(0);
        when(annotation.visiblePrefixLength()).thenReturn(0);
        when(annotation.visibleSuffixLength()).thenReturn(0);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize(null, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString((String) null);
    }

    @Test
    void serialize_shouldWriteOriginalValue_whenAnnotationIsNull() throws IOException {
        SensitiveDataSerializer serializer = new SensitiveDataSerializer(null);
        serializer.serialize("password", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("password");
    }

    @Test
    void serialize_shouldMaskWithFullStrategy_whenMaskTypeIsFull() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.FULL);
        when(annotation.maskChar()).thenReturn("*");
        when(annotation.maskLength()).thenReturn(0);
        when(annotation.visiblePrefixLength()).thenReturn(0);
        when(annotation.visibleSuffixLength()).thenReturn(0);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize("password", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("********");
    }

    @Test
    void serialize_shouldMaskWithPartialRightStrategy() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.PARTIAL_RIGHT);
        when(annotation.maskChar()).thenReturn("*");
        when(annotation.maskLength()).thenReturn(0);
        when(annotation.visiblePrefixLength()).thenReturn(3);
        when(annotation.visibleSuffixLength()).thenReturn(0);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize("password", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("pas*****");
    }

    @Test
    void serialize_shouldMaskWithPartialLeftStrategy() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.PARTIAL_LEFT);
        when(annotation.maskChar()).thenReturn("*");
        when(annotation.maskLength()).thenReturn(0);
        when(annotation.visiblePrefixLength()).thenReturn(0);
        when(annotation.visibleSuffixLength()).thenReturn(4);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize("password", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("****word");
    }

    @Test
    void serialize_shouldMaskWithPartialMiddleStrategy() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.PARTIAL_MIDDLE);
        when(annotation.maskChar()).thenReturn("*");
        when(annotation.maskLength()).thenReturn(0);
        when(annotation.visiblePrefixLength()).thenReturn(2);
        when(annotation.visibleSuffixLength()).thenReturn(2);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize("password", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("pa****rd");
    }

    @Test
    void serialize_shouldUseCustomMaskChar() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.FULL);
        when(annotation.maskChar()).thenReturn("#");
        when(annotation.maskLength()).thenReturn(0);
        when(annotation.visiblePrefixLength()).thenReturn(0);
        when(annotation.visibleSuffixLength()).thenReturn(0);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize("secret", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("######");
    }

    @Test
    void serialize_shouldUseFixedMaskLength() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.FULL);
        when(annotation.maskChar()).thenReturn("*");
        when(annotation.maskLength()).thenReturn(5);
        when(annotation.visiblePrefixLength()).thenReturn(0);
        when(annotation.visibleSuffixLength()).thenReturn(0);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize("verylongpassword", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("*****");
    }

    @Test
    void serialize_shouldHandleEmptyMaskChar_byUsingDefaultAsterisk() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.FULL);
        when(annotation.maskChar()).thenReturn("");
        when(annotation.maskLength()).thenReturn(0);
        when(annotation.visiblePrefixLength()).thenReturn(0);
        when(annotation.visibleSuffixLength()).thenReturn(0);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize("test", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("****");
    }

    @Test
    void serialize_shouldHandleEmptyString() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.FULL);
        when(annotation.maskChar()).thenReturn("*");
        when(annotation.maskLength()).thenReturn(0);
        when(annotation.visiblePrefixLength()).thenReturn(0);
        when(annotation.visibleSuffixLength()).thenReturn(0);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize("", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("");
    }

    @Test
    void serialize_shouldHandleMultiCharacterMaskString_byUsingFirstCharOnly() throws IOException {
        when(annotation.maskType()).thenReturn(MaskType.FULL);
        when(annotation.maskChar()).thenReturn("XYZ");
        when(annotation.maskLength()).thenReturn(0);
        when(annotation.visiblePrefixLength()).thenReturn(0);
        when(annotation.visibleSuffixLength()).thenReturn(0);

        SensitiveDataSerializer serializer = new SensitiveDataSerializer(annotation);
        serializer.serialize("test", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("XXXX");
    }
}
