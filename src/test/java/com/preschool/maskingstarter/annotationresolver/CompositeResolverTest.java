package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.Annotated;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompositeResolverTest {

    private final CompositeResolver resolver = new CompositeResolver();

    @Mock
    private Annotated annotated;

    @Mock
    private SensitiveData sensitiveData;

    @Test
    void resolve_shouldReturnFirstNonNullResult_fromResolverChain() {
        // Since CompositeResolver has a fixed chain of resolvers,
        // we test that it returns result when any resolver in chain finds annotation
        when(annotated.getAnnotation(SensitiveData.class)).thenReturn(sensitiveData);

        SensitiveData result = resolver.resolve(annotated, SensitiveData.class);

        assertThat(result).isSameAs(sensitiveData);
    }

    @Test
    void resolve_shouldReturnNull_whenNoResolverFindsAnnotation() {
        when(annotated.getAnnotation(SensitiveData.class)).thenReturn(null);

        SensitiveData result = resolver.resolve(annotated, SensitiveData.class);

        assertThat(result).isNull();
    }

    @Test
    void resolve_shouldUseDirectAnnotationResolverFirst() {
        // DirectAnnotationResolver is first in chain and should be tried first
        when(annotated.getAnnotation(SensitiveData.class)).thenReturn(sensitiveData);

        SensitiveData result = resolver.resolve(annotated, SensitiveData.class);

        assertThat(result).isNotNull();
        verify(annotated, atLeastOnce()).getAnnotation(SensitiveData.class);
    }
}


