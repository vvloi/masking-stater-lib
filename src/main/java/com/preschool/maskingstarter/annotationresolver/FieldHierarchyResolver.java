package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

public class FieldHierarchyResolver implements PropertyAnnotationResolver {
  @Override
  public <A extends Annotation> A resolve(Annotated a, Class<A> t) {
    String name = null;
    Class<?> owner = null;

    Optional<Prop> prop = propOf(a);
    if (prop.isEmpty()) return null;

    Prop p = prop.get();

    return findOnRecordComponent(p, t).or(() -> findOnFieldHierarchy(p, t)).orElse(null);
  }

  // Compact property resolver: returns (owner, name) for field/getter/fluent/record-accessor
  private Optional<Prop> propOf(Annotated a) {
    return switch (a) {
      case AnnotatedField f -> Optional.of(new Prop(f.getDeclaringClass(), f.getName()));

      case AnnotatedMethod m -> {
        if (m.getParameterCount() != 0) yield Optional.empty();
        String n = m.getName();
        Class<?> owner = m.getDeclaringClass();

        // Classic getters: getXxx / isXxx
        if (isClassicGetter(n)) {
          yield Optional.of(new Prop(owner, decap(getterProperty(n))));
        }

        // Fluent getter or record accessor: method name == property
        if (!isObjectMethod(n) && !isClassicGetter(n)) {
          yield Optional.of(new Prop(owner, n));
        }

        yield Optional.empty();
      }

      default -> Optional.empty();
    };
  }

  /** Extracts property name from getter name ("getX" -> "x", "isX" -> "x"). */
  private static String getterProperty(String n) {
    return n.startsWith("get") ? n.substring(3) : n.substring(2);
  }

  private static String decap(String s) {
    return s.isEmpty() ? s : Character.toLowerCase(s.charAt(0)) + s.substring(1);
  }

  /** Try to read annotation from a Java record component with the given name. */
  private static <A extends Annotation> Optional<A> findOnRecordComponent(
      Prop p, Class<A> annType) {
    Class<?> owner = p.owner();
    String name = p.name();

    if (!owner.isRecord()) return Optional.empty();

    return Arrays.stream(owner.getRecordComponents())
        .filter(c -> c.getName().equals(name))
        .map(c -> c.getAnnotation(annType))
        .filter(Objects::nonNull)
        .findFirst();
  }

  /** Walk class hierarchy (fully stream-based). */
  private static <A extends Annotation> Optional<A> findOnFieldHierarchy(Prop p, Class<A> annType) {
    Class<?> owner = p.owner();
    String name = p.name();

    // create stream of superclasses, stop before Object.class
    for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
      try {
        Field f = c.getDeclaredField(name);
        return Optional.ofNullable(f.getAnnotation(annType));
      } catch (NoSuchFieldException ignored) {
        /* continue */
      }
    }
    return Optional.empty();
  }

  private static Class<?> superOf(Class<?> c) {
    return c.getSuperclass();
  }

  // Lightweight value object for (owner, name)
  private record Prop(Class<?> owner, String name) {}
}
