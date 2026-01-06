package com.preschool.maskingstarter.logger;

import feign.Response;
import feign.codec.Decoder;
import java.io.IOException;
import java.lang.reflect.Type;
import lombok.Setter;

/** Base decoder that logs response body/headers, then delegates to real decoder. */
@Setter
public abstract class AbstractLoggingDecoder implements Decoder {
  protected Decoder delegate;

  @Override
  public Object decode(Response response, Type type) throws IOException {
    Response cloned = response; // may be replaced
    try {
      cloned = onBeforeDecode(response, type); // log here, return response with same bytes
    } catch (Exception ignored) {
    }
    return delegate.decode(cloned, type); // delegate does the real decode
  }

  /** Must return a Response whose body can be consumed by delegate (rebuild if consumed). */
  protected abstract Response onBeforeDecode(Response response, Type type) throws Exception;
}
