package com.preschool.maskingstarter.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.AnnotationIntrospectorPair;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.preschool.maskingstarter.SensitiveFieldMaskingIntrospector;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class JacksonConfiguration {
  @Bean("maskingLoggerMapper")
  @ConditionalOnMissingBean(name = "maskingLoggerMapper")
  public ObjectMapper maskingLoggerMapper() {
    ObjectMapper m = new ObjectMapper();
    var custom = new SensitiveFieldMaskingIntrospector();
    var defaults = new JacksonAnnotationIntrospector();
    m.setAnnotationIntrospector(AnnotationIntrospectorPair.pair(custom, defaults));
    return m;
  }
}
