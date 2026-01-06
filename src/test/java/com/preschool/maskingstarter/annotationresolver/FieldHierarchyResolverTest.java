package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FieldHierarchyResolverTest {

    private final FieldHierarchyResolver resolver = new FieldHierarchyResolver();

    // Test classes with annotations
    static class Parent {
        @SensitiveData(maskType = MaskType.FULL)
        private String parentField;
    }

    static class Child extends Parent {
        @SensitiveData(maskType = MaskType.PARTIAL_RIGHT, visiblePrefixLength = 3)
        private String childField;

        private String normalField;

        public String getChildField() {
            return childField;
        }

        public String getNormalField() {
            return normalField;
        }

        public String childField() {
            return childField;
        }
    }

    // Record for testing
    record TestRecord(
        @SensitiveData(maskType = MaskType.FULL) String sensitive,
        String normal
    ) {}

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldReturnAnnotation_whenFieldHasAnnotationDirectly() throws Exception {
        Field field = Child.class.getDeclaredField("childField");
        AnnotatedField annotatedField = mock(AnnotatedField.class);
        when(annotatedField.getDeclaringClass()).thenReturn((Class) Child.class);
        when(annotatedField.getName()).thenReturn("childField");
        when(annotatedField.getMember()).thenReturn(field);

        SensitiveData result = resolver.resolve(annotatedField, SensitiveData.class);

        assertThat(result).isNotNull();
        assertThat(result.maskType()).isEqualTo(MaskType.PARTIAL_RIGHT);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldReturnAnnotation_whenFieldIsInheritedFromParent() throws Exception {
        AnnotatedField annotatedField = mock(AnnotatedField.class);
        when(annotatedField.getDeclaringClass()).thenReturn((Class) Child.class);
        when(annotatedField.getName()).thenReturn("parentField");

        SensitiveData result = resolver.resolve(annotatedField, SensitiveData.class);

        assertThat(result).isNotNull();
        assertThat(result.maskType()).isEqualTo(MaskType.FULL);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldReturnNull_whenFieldHasNoAnnotation() throws Exception {
        AnnotatedField annotatedField = mock(AnnotatedField.class);
        when(annotatedField.getDeclaringClass()).thenReturn((Class) Child.class);
        when(annotatedField.getName()).thenReturn("normalField");

        SensitiveData result = resolver.resolve(annotatedField, SensitiveData.class);

        assertThat(result).isNull();
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldHandleClassicGetter() throws Exception {
        Method method = Child.class.getMethod("getChildField");
        AnnotatedMethod annotatedMethod = mock(AnnotatedMethod.class);
        when(annotatedMethod.getDeclaringClass()).thenReturn((Class) Child.class);
        when(annotatedMethod.getName()).thenReturn("getChildField");
        when(annotatedMethod.getParameterCount()).thenReturn(0);
        when(annotatedMethod.getMember()).thenReturn(method);

        SensitiveData result = resolver.resolve(annotatedMethod, SensitiveData.class);

        assertThat(result).isNotNull();
        assertThat(result.maskType()).isEqualTo(MaskType.PARTIAL_RIGHT);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldHandleFluentGetter() throws Exception {
        Method method = Child.class.getMethod("childField");
        AnnotatedMethod annotatedMethod = mock(AnnotatedMethod.class);
        when(annotatedMethod.getDeclaringClass()).thenReturn((Class) Child.class);
        when(annotatedMethod.getName()).thenReturn("childField");
        when(annotatedMethod.getParameterCount()).thenReturn(0);
        when(annotatedMethod.getMember()).thenReturn(method);

        SensitiveData result = resolver.resolve(annotatedMethod, SensitiveData.class);

        assertThat(result).isNotNull();
        assertThat(result.maskType()).isEqualTo(MaskType.PARTIAL_RIGHT);
    }

    @Test
    void resolve_shouldReturnNull_whenMethodHasParameters() throws Exception {
        AnnotatedMethod annotatedMethod = mock(AnnotatedMethod.class);
        when(annotatedMethod.getParameterCount()).thenReturn(1);

        SensitiveData result = resolver.resolve(annotatedMethod, SensitiveData.class);

        assertThat(result).isNull();
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldHandleRecordComponent() throws Exception {
        Method method = TestRecord.class.getMethod("sensitive");
        AnnotatedMethod annotatedMethod = mock(AnnotatedMethod.class);
        when(annotatedMethod.getDeclaringClass()).thenReturn((Class) TestRecord.class);
        when(annotatedMethod.getName()).thenReturn("sensitive");
        when(annotatedMethod.getParameterCount()).thenReturn(0);
        when(annotatedMethod.getMember()).thenReturn(method);

        SensitiveData result = resolver.resolve(annotatedMethod, SensitiveData.class);

        assertThat(result).isNotNull();
        assertThat(result.maskType()).isEqualTo(MaskType.FULL);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldReturnNull_whenFieldDoesNotExist() throws Exception {
        AnnotatedField annotatedField = mock(AnnotatedField.class);
        when(annotatedField.getDeclaringClass()).thenReturn((Class) Child.class);
        when(annotatedField.getName()).thenReturn("nonExistentField");

        SensitiveData result = resolver.resolve(annotatedField, SensitiveData.class);

        assertThat(result).isNull();
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldIgnoreObjectMethods() throws Exception {
        AnnotatedMethod annotatedMethod = mock(AnnotatedMethod.class);
        when(annotatedMethod.getDeclaringClass()).thenReturn((Class) Child.class);
        when(annotatedMethod.getName()).thenReturn("toString");
        when(annotatedMethod.getParameterCount()).thenReturn(0);

        SensitiveData result = resolver.resolve(annotatedMethod, SensitiveData.class);

        assertThat(result).isNull();
    }
}


