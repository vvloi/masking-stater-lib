package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.Annotated;
import java.lang.annotation.Annotation;

public interface PropertyAnnotationResolver {
  <A extends Annotation> A resolve(Annotated annotated, Class<A> annType);

  default boolean isClassicGetter(String n) {
    return (n.startsWith("get") && n.length() > 3) || (n.startsWith("is") && n.length() > 2);
  }

  default boolean isObjectMethod(String n) {
    return n.equals("toString") || n.equals("hashCode") || n.equals("equals");
  }
}
