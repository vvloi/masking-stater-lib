package com.preschool.maskingstarter.logger;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class DefaultMaskingDecoder extends AbstractLoggingDecoder {
  private final ObjectMapper maskingMapper;
  private final int maxBytes;

  @Override
  protected Response onBeforeDecode(Response response, Type type) throws Exception {
    if (response.body() == null) return response;

    String ct =
        response.headers().getOrDefault("Content-Type", java.util.List.of("")).stream()
            .findFirst()
            .orElse("");
    if (!ct.toLowerCase().contains("json")) return response;

    byte[] bytes = response.body().asInputStream().readAllBytes();

    log.debug("feign.response status=[{}]", response.status());
    try {
      if (ct.toLowerCase().contains("json")) {
        JavaType jt = maskingMapper.getTypeFactory().constructType(type);
        Object obj = maskingMapper.readValue(bytes, jt);
        String masked = maskingMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        if (masked.length() > maxBytes) masked = masked.substring(0, maxBytes) + "...";
        log.debug("masked-body={}", masked);
      }
    } catch (Exception e) {
      String s = new String(bytes, StandardCharsets.UTF_8);
      if (s.length() > maxBytes) s = s.substring(0, maxBytes) + "...";
      log.debug("raw-body={}", s);
      log.error(e.getMessage(), e);
    }

    // Rebuild response with the same bytes for delegate
    return response.toBuilder().body(bytes).build();
  }
}
