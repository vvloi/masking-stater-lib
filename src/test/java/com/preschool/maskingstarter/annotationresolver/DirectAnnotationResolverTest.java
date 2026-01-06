package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.Annotated;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DirectAnnotationResolverTest {

    private final DirectAnnotationResolver resolver = new DirectAnnotationResolver();

    @Mock
    private Annotated annotated;

    @Mock
    private SensitiveData sensitiveData;

    @Test
    void resolve_shouldReturnAnnotation_whenAnnotationExists() {
        when(annotated.getAnnotation(SensitiveData.class)).thenReturn(sensitiveData);

        SensitiveData result = resolver.resolve(annotated, SensitiveData.class);

        assertThat(result).isSameAs(sensitiveData);
    }

    @Test
    void resolve_shouldReturnNull_whenAnnotationDoesNotExist() {
        when(annotated.getAnnotation(SensitiveData.class)).thenReturn(null);

        SensitiveData result = resolver.resolve(annotated, SensitiveData.class);

        assertThat(result).isNull();
    }

    @Test
    void resolve_shouldDelegateToAnnotatedGetAnnotation() {
        when(annotated.getAnnotation(Deprecated.class)).thenReturn(null);

        Deprecated result = resolver.resolve(annotated, Deprecated.class);

        assertThat(result).isNull();
    }
}


