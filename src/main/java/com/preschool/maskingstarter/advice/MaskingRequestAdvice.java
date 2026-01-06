package com.preschool.maskingstarter.advice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.preschool.libraries.domaincommon.util.PathUtils;
import jakarta.annotation.PostConstruct;
import java.lang.reflect.Type;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

@Slf4j
@ControllerAdvice
@Order
@RequiredArgsConstructor
public class MaskingRequestAdvice extends RequestBodyAdviceAdapter {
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
      MethodParameter param,
      Type targetType,
      Class<? extends HttpMessageConverter<?>> converterType) {
    return !PathUtils.isIgnorePath(IGNORE_URLS); // apply to all @RequestBody
  }

  @Override
  public Object afterBodyRead(
      Object body,
      HttpInputMessage inputMessage,
      MethodParameter parameter,
      Type targetType,
      Class<? extends HttpMessageConverter<?>> converterType) {
    try {
      if (isJson(inputMessage)) {
        String masked = maskingLoggerMapper.writeValueAsString(body);
        log.debug("Request [{} {}]", currentMethod(), currentUri());
        log.debug("masked-body={}", abbreviate(masked, 4096));
      }
    } catch (Exception e) {
      log.debug(
          "Request [{} {}] body-log-skipped: {}", currentMethod(), currentUri(), e.getMessage());
    }
    return body; // don't modify
  }

  private static boolean isJson(HttpInputMessage msg) {
    var ct = msg.getHeaders().getContentType();
    return ct != null
        && (ct.includes(MediaType.APPLICATION_JSON) || ct.getSubtype().endsWith("+json"));
  }

  private static String abbreviate(String s, int max) {
    return (s != null && s.length() > max) ? s.substring(0, max) + "..." : s;
  }

  private static String currentMethod() {
    var attr = RequestContextHolder.currentRequestAttributes();
    if (attr instanceof ServletRequestAttributes a) return a.getRequest().getMethod();
    return "?";
  }

  private static String currentUri() {
    var attr = RequestContextHolder.currentRequestAttributes();
    if (attr instanceof ServletRequestAttributes a) return a.getRequest().getRequestURI();
    return "?";
  }
}
