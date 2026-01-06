package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.Annotated;
import java.lang.annotation.Annotation;

public class DirectAnnotationResolver implements PropertyAnnotationResolver {
  @Override
  public <A extends Annotation> A resolve(Annotated annotated, Class<A> annType) {
    return annotated.getAnnotation(annType);
  }
}
