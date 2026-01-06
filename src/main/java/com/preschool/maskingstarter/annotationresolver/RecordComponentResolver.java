package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import java.lang.annotation.Annotation;
import java.util.Arrays;

public class RecordComponentResolver implements PropertyAnnotationResolver {
  @Override
  public <A extends Annotation> A resolve(Annotated annotated, Class<A> annType) {
    if (!isRecordComponent(annotated)) {
      return null;
    }

    AnnotatedMethod m = (AnnotatedMethod) annotated;
    return Arrays.stream(m.getDeclaringClass().getRecordComponents())
        .filter(rc -> rc.getName().equals(m.getName()))
        .findFirst()
        .map(rc -> rc.getAnnotation(annType))
        .orElse(null);
  }

  private boolean isRecordComponent(Annotated a) {
    if (!(a instanceof AnnotatedMethod m)) return false;
    if (m.getParameterCount() != 0 || !m.getDeclaringClass().isRecord()) return false;

    return !(isClassicGetter(m.getName()) || isObjectMethod(m.getName()));
  }
}
