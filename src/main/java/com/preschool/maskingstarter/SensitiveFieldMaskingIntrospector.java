package com.preschool.maskingstarter;

import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.NopAnnotationIntrospector;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.annotationresolver.CachingResolver;
import com.preschool.maskingstarter.annotationresolver.CompositeResolver;
import com.preschool.maskingstarter.annotationresolver.PropertyAnnotationResolver;

// SensitiveFieldMaskingIntrospector.java
public final class SensitiveFieldMaskingIntrospector extends NopAnnotationIntrospector {
  private final PropertyAnnotationResolver resolver = new CachingResolver(new CompositeResolver());

  @Override
  public Object findSerializer(Annotated annotated) {
    SensitiveData ann = resolver.resolve(annotated, SensitiveData.class);
    return (ann != null) ? new SensitiveDataSerializer(ann) : null;
  }

  @Override
  public Object findDeserializer(Annotated annotated) {
    // Never mask on deserialization
    return null;
  }
}
