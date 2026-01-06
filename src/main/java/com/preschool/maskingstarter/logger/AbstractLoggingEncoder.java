package com.preschool.maskingstarter.logger;

import feign.RequestTemplate;
import feign.codec.Encoder;
import java.lang.reflect.Type;
import lombok.Setter;

/** Base encoder that logs request body, then delegates to real encoder. */
@Setter
public abstract class AbstractLoggingEncoder implements Encoder {
  protected Encoder delegate;

  @Override
  public void encode(Object object, Type bodyType, RequestTemplate template) {
    try {
      onBeforeEncode(object, bodyType, template); // log here
    } catch (Exception ignored) {
    }
    delegate.encode(object, bodyType, template); // never mutate payload
  }

  /** Implement log-only (never mutate template/body). */
  protected abstract void onBeforeEncode(Object body, Type bodyType, RequestTemplate template)
      throws Exception;
}
