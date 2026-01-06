// CachingResolver.java
package com.preschool.maskingstarter.annotationresolver;

import com.fasterxml.jackson.databind.introspect.*;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Member;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class CachingResolver implements PropertyAnnotationResolver {
  private final PropertyAnnotationResolver delegate;
  private final ConcurrentMap<Key, Optional<Annotation>> cache = new ConcurrentHashMap<>();

  public CachingResolver(PropertyAnnotationResolver delegate) {
    this.delegate = delegate;
  }

  @SuppressWarnings("unchecked")
  @Override
  public <A extends Annotation> A resolve(Annotated a, Class<A> annType) {
    Key k = Key.of(a, annType);
    Optional<Annotation> boxed =
        cache.computeIfAbsent(k, __ -> Optional.ofNullable(delegate.resolve(a, annType)));
    return (A) boxed.orElse(null);
  }

  /** Cache key capturing owner + slot name + annotation type. */
  static final class Key {
    final Class<?> owner;
    final String slot; // e.g., "F:fieldName", "M:methodName", "P:index", or fallback
    final Class<? extends Annotation> type;

    Key(Class<?> owner, String slot, Class<? extends Annotation> type) {
      this.owner = owner;
      this.slot = slot;
      this.type = type;
    }

    static Key of(Annotated a, Class<? extends Annotation> annType) {
      Class<?> owner = null;
      String slot;

      if (a instanceof AnnotatedField f) {
        owner = f.getDeclaringClass();
        slot = "F:" + f.getName();
      } else if (a instanceof AnnotatedMethod m) {
        owner = m.getDeclaringClass();
        slot = "M:" + m.getName();
      } else if (a instanceof AnnotatedParameter p) {
        owner = p.getDeclaringClass(); // ok cho Jackson 2.x
        slot = "P:" + p.getIndex();
      } else {
        // Fallback: derive from underlying AnnotatedElement / Member
        AnnotatedElement ae = a.getAnnotated(); // may be Field/Method/Constructor or something else
        if (ae instanceof Member mem && mem.getDeclaringClass() != null) {
          owner = mem.getDeclaringClass();
          slot = "X:" + mem.getName();
        } else {
          // last resort: use class of annotated element as owner and its toString as slot
          owner = ae != null ? ae.getClass() : Object.class;
          slot = "X:" + String.valueOf(ae);
        }
      }
      return new Key(owner, slot, annType);
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) return true;
      if (!(o instanceof Key k)) return false;
      return owner.equals(k.owner) && slot.equals(k.slot) && type.equals(k.type);
    }

    @Override
    public int hashCode() {
      int r = owner.hashCode();
      r = 31 * r + slot.hashCode();
      r = 31 * r + type.hashCode();
      return r;
    }
  }
}
