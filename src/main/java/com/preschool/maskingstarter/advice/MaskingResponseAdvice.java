package com.preschool.maskingstarter.advice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.preschool.libraries.domaincommon.util.PathUtils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@Slf4j
@ControllerAdvice
@Order
@RequiredArgsConstructor
public class MaskingResponseAdvice implements ResponseBodyAdvice<Object> {
  @Value("${application.masking.ignore-url:}")
  private String[] ignoreMaskingUrl;

  private final ObjectMapper maskingLoggerMapper;

  private static String[] IGNORE_URLS;

  @PostConstruct
  public void init() {
    IGNORE_URLS = PathUtils.buildIgnorePaths(ignoreMaskingUrl);
  }

  @Override
  public boolean supports(
      MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
    return !PathUtils.isIgnorePath(IGNORE_URLS); // all responses
  }

  @Override
  public Object beforeBodyWrite(
      Object body,
      MethodParameter returnType,
      MediaType selectedContentType,
      Class<? extends HttpMessageConverter<?>> selectedConverterType,
      ServerHttpRequest request,
      ServerHttpResponse response) {
    if (body == null) return null;
    try {
      if (isJson(selectedContentType)) {
        String masked = maskingLoggerMapper.writeValueAsString(body);
        log.debug("Response [{} {}]", request.getMethod(), request.getURI().getPath());
        log.debug("masked-body={}", abbreviate(masked, 4096));
      }
    } catch (Exception e) {
      log.debug(
          "Response [{} {}] body-log-skipped: {}",
          request.getMethod(),
          request.getURI().getPath(),
          e.getMessage());
    }
    return body; // don't modify actual response
  }

  private static boolean isJson(MediaType ct) {
    return ct != null
        && (ct.includes(MediaType.APPLICATION_JSON) || ct.getSubtype().endsWith("+json"));
  }

  private static String abbreviate(String s, int max) {
    return (s != null && s.length() > max) ? s.substring(0, max) + "..." : s;
  }
}
