package com.preschool.maskingstarter.logger;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.RequestTemplate;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class DefaultMaskingEncoder extends AbstractLoggingEncoder {
  private final ObjectMapper maskingMapper;
  private final int maxBytes;

  @Override
  protected void onBeforeEncode(Object body, Type bodyType, RequestTemplate template)
      throws Exception {
    if (body == null) return;
    // Only JSON-ish content
    String ct =
        template.headers().getOrDefault("Content-Type", java.util.List.of("")).stream()
            .findFirst()
            .orElse("");
    if (!ct.toLowerCase().contains("json")) return;
    log.debug("feign.request {} {}", template.method(), template.url());
    try {
      JavaType jt = maskingMapper.getTypeFactory().constructType(bodyType);
      String masked =
          maskingMapper
              .writerWithDefaultPrettyPrinter()
              .writeValueAsString(maskingMapper.convertValue(body, jt));
      if (masked.length() > maxBytes) masked = masked.substring(0, maxBytes) + "...";
      log.debug("masked-body=[{}]", masked);
    } catch (Exception e) {
      // fallback: best-effort from template body if any
      byte[] raw = template.requestBody() != null ? template.requestBody().asBytes() : new byte[0];
      String s = new String(raw, StandardCharsets.UTF_8);
      if (s.length() > maxBytes) s = s.substring(0, maxBytes) + "...";
      log.debug("raw-body= [{}]", s);
    }
  }
}
