package com.preschool.maskingstarter.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.preschool.maskingstarter.advice.MaskingRequestAdvice;
import com.preschool.maskingstarter.advice.MaskingResponseAdvice;
import com.preschool.maskingstarter.property.MaskingWebProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@AutoConfiguration(after = JacksonConfiguration.class)
@EnableConfigurationProperties(MaskingWebProperties.class)
@ConditionalOnClass({RequestBodyAdvice.class, ResponseBodyAdvice.class})
@ConditionalOnProperty(
    prefix = "masking.web",
    name = "advice-enabled",
    havingValue = "true",
    matchIfMissing = true)
public class MaskingWebAutoConfiguration {

  @Bean
  public MaskingRequestAdvice maskingRequestAdvice(
      @Qualifier("maskingLoggerMapper") ObjectMapper mapper) {
    return new MaskingRequestAdvice(mapper);
  }

  @Bean
  public MaskingResponseAdvice maskingResponseAdvice(
      @Qualifier("maskingLoggerMapper") ObjectMapper mapper) {
    return new MaskingResponseAdvice(mapper);
  }
}
