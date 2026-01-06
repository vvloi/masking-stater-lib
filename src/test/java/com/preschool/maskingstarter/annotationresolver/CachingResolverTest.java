package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.enumeration.MaskType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CachingResolverTest {

    @Mock
    private PropertyAnnotationResolver delegate;

    @Mock
    private SensitiveData sensitiveData;

    private CachingResolver cachingResolver;

    @BeforeEach
    void setUp() {
        cachingResolver = new CachingResolver(delegate);
    }

    // Test class
    static class TestClass {
        @SensitiveData(maskType = MaskType.FULL)
        private String testField;
    }

    @Test
    @SuppressWarnings("unchecked")
    void resolve_shouldDelegateToUnderlyingResolver() throws Exception {
        Field field = TestClass.class.getDeclaredField("testField");
        AnnotatedField annotatedField = mock(AnnotatedField.class);
        when(annotatedField.getDeclaringClass()).thenReturn((Class) TestClass.class);
        when(annotatedField.getName()).thenReturn("testField");
        when(annotatedField.getMember()).thenReturn(field);

        when(delegate.resolve(annotatedField, SensitiveData.class)).thenReturn(sensitiveData);

        SensitiveData result = cachingResolver.resolve(annotatedField, SensitiveData.class);

        assertThat(result).isSameAs(sensitiveData);
        verify(delegate).resolve(annotatedField, SensitiveData.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void resolve_shouldCacheResult_whenCalledMultipleTimes() throws Exception {
        Field field = TestClass.class.getDeclaredField("testField");
        AnnotatedField annotatedField = mock(AnnotatedField.class);
        when(annotatedField.getDeclaringClass()).thenReturn((Class) TestClass.class);
        when(annotatedField.getName()).thenReturn("testField");
        when(annotatedField.getMember()).thenReturn(field);

        when(delegate.resolve(annotatedField, SensitiveData.class)).thenReturn(sensitiveData);

        // First call
        SensitiveData result1 = cachingResolver.resolve(annotatedField, SensitiveData.class);
        // Second call
        SensitiveData result2 = cachingResolver.resolve(annotatedField, SensitiveData.class);
        // Third call
        SensitiveData result3 = cachingResolver.resolve(annotatedField, SensitiveData.class);

        assertThat(result1).isSameAs(sensitiveData);
        assertThat(result2).isSameAs(sensitiveData);
        assertThat(result3).isSameAs(sensitiveData);

        // Delegate should be called only once due to caching
        verify(delegate, times(1)).resolve(annotatedField, SensitiveData.class);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldCacheNullResults() throws Exception {
        Field field = TestClass.class.getDeclaredField("testField");
        AnnotatedField annotatedField = mock(AnnotatedField.class);
        when(annotatedField.getDeclaringClass()).thenReturn((Class) TestClass.class);
        when(annotatedField.getName()).thenReturn("testField");
        when(annotatedField.getMember()).thenReturn(field);

        when(delegate.resolve(annotatedField, SensitiveData.class)).thenReturn(null);

        // First call
        SensitiveData result1 = cachingResolver.resolve(annotatedField, SensitiveData.class);
        // Second call
        SensitiveData result2 = cachingResolver.resolve(annotatedField, SensitiveData.class);

        assertThat(result1).isNull();
        assertThat(result2).isNull();

        // Delegate should be called only once, even for null results
        verify(delegate, times(1)).resolve(annotatedField, SensitiveData.class);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void resolve_shouldUseSeparateCacheEntries_forDifferentAnnotationTypes() throws Exception {
        Field field = TestClass.class.getDeclaredField("testField");
        AnnotatedField annotatedField = mock(AnnotatedField.class);
        when(annotatedField.getDeclaringClass()).thenReturn((Class) TestClass.class);
        when(annotatedField.getName()).thenReturn("testField");
        when(annotatedField.getMember()).thenReturn(field);

        when(delegate.resolve(annotatedField, SensitiveData.class)).thenReturn(sensitiveData);
        when(delegate.resolve(annotatedField, Deprecated.class)).thenReturn(null);

        // Call with different annotation types
        SensitiveData result1 = cachingResolver.resolve(annotatedField, SensitiveData.class);
        Deprecated result2 = cachingResolver.resolve(annotatedField, Deprecated.class);

        assertThat(result1).isSameAs(sensitiveData);
        assertThat(result2).isNull();

        // Each annotation type should be cached separately
        verify(delegate).resolve(annotatedField, SensitiveData.class);
        verify(delegate).resolve(annotatedField, Deprecated.class);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void key_shouldImplementEquals_correctly() throws Exception {
        Field field = TestClass.class.getDeclaredField("testField");
        AnnotatedField annotatedField1 = mock(AnnotatedField.class);
        AnnotatedField annotatedField2 = mock(AnnotatedField.class);
        
        when(annotatedField1.getDeclaringClass()).thenReturn((Class) TestClass.class);
        when(annotatedField1.getName()).thenReturn("testField");
        when(annotatedField1.getMember()).thenReturn(field);
        
        when(annotatedField2.getDeclaringClass()).thenReturn((Class) TestClass.class);
        when(annotatedField2.getName()).thenReturn("testField");
        when(annotatedField2.getMember()).thenReturn(field);

        when(delegate.resolve(any(), eq(SensitiveData.class))).thenReturn(sensitiveData);

        // Both calls should hit the same cache entry
        cachingResolver.resolve(annotatedField1, SensitiveData.class);
        cachingResolver.resolve(annotatedField2, SensitiveData.class);

        // Should only call delegate once due to cache hit
        verify(delegate, times(1)).resolve(any(), eq(SensitiveData.class));
    }

    @Test
    void key_shouldImplementHashCode_correctly() throws Exception {
        Field field = TestClass.class.getDeclaredField("testField");
        
        CachingResolver.Key key1 = CachingResolver.Key.of(
            mockAnnotatedField(TestClass.class, "testField", field), 
            SensitiveData.class
        );
        CachingResolver.Key key2 = CachingResolver.Key.of(
            mockAnnotatedField(TestClass.class, "testField", field), 
            SensitiveData.class
        );

        assertThat(key1.hashCode()).isEqualTo(key2.hashCode());
        assertThat(key1).isEqualTo(key2);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private AnnotatedField mockAnnotatedField(Class<?> declaringClass, String name, Field field) {
        AnnotatedField annotatedField = mock(AnnotatedField.class);
        when(annotatedField.getDeclaringClass()).thenReturn((Class) declaringClass);
        when(annotatedField.getName()).thenReturn(name);
        when(annotatedField.getMember()).thenReturn(field);
        return annotatedField;
    }
}


