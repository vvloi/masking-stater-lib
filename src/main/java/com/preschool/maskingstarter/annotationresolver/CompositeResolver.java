package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.Annotated;
import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Objects;

public class CompositeResolver implements PropertyAnnotationResolver {
  private final List<PropertyAnnotationResolver> chain =
      List.of(
          new DirectAnnotationResolver(),
          new RecordComponentResolver(),
          new FieldHierarchyResolver());

  @Override
  public <A extends Annotation> A resolve(Annotated annotated, Class<A> annType) {
    return chain.stream()
        .map(c -> c.resolve(annotated, annType))
        .filter(Objects::nonNull)
        .findFirst()
        .orElse(null);
  }
}
