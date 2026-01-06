package com.preschool.libraries.domaincommon.constant;

public class CommonConstants {
  public static final String SUCCESS = "SUCCESS";
  public static final String SERVICE_NAME = "Service-Name";
  public static final String X_REQUEST_ID = "X-Request-Id";
  public static final String KAFKA_TRACKING_METHOD = "Listener";
  public static final String COLLECT_METRICS = "COLLECT_METRICS";
  public static final String[] INTERNAL_TOOLS_URL = {
    "/actuator",
    "/actuator/**",
    "/v3/api-docs/**",
    "/api-docs/**",
    "/swagger-ui/**",
    "/internal/keycloak-proxies/**",
  };
}
