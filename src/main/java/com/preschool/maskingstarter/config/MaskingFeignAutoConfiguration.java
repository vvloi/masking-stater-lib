package com.preschool.maskingstarter.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.AnnotationIntrospectorPair;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.preschool.maskingstarter.logger.DefaultMaskingDecoder;
import com.preschool.maskingstarter.logger.DefaultMaskingEncoder;
import com.preschool.maskingstarter.property.MaskingFeignProperties;
import feign.codec.Decoder;
import feign.codec.Encoder;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.support.SpringDecoder;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = JacksonAutoConfiguration.class)
@ConditionalOnClass({feign.Feign.class, SpringEncoder.class, SpringDecoder.class})
@EnableConfigurationProperties(MaskingFeignProperties.class)
public class MaskingFeignAutoConfiguration {

  /** ObjectMapper riêng cho LOG, không ảnh hưởng mapper global của Spring. */
  @Bean
  @ConditionalOnMissingBean(name = "maskingLoggerMapper")
  public ObjectMapper maskingLoggerMapper() {
    ObjectMapper m = new ObjectMapper();
    var custom = new com.preschool.maskingstarter.SensitiveFieldMaskingIntrospector();
    var defaults = new JacksonAnnotationIntrospector();
    m.setAnnotationIntrospector(AnnotationIntrospectorPair.pair(custom, defaults));
    return m;
  }

  @Bean
  @ConditionalOnMissingBean(Encoder.class)
  @ConditionalOnProperty(
      prefix = "application.masking.feign",
      name = "encoder-enabled",
      havingValue = "true",
      matchIfMissing = true)
  public Encoder maskingEncoder(
      ObjectFactory<HttpMessageConverters> msg,
      ObjectMapper maskingLoggerMapper,
      MaskingFeignProperties props) {
    DefaultMaskingEncoder encoder =
        new DefaultMaskingEncoder(maskingLoggerMapper, props.getMaxLogChars());
    encoder.setDelegate(new SpringEncoder(msg));
    return encoder;
  }

  @Bean
  @ConditionalOnMissingBean(Decoder.class)
  @ConditionalOnProperty(
      prefix = "application.masking.feign",
      name = "decoder-enabled",
      havingValue = "true",
      matchIfMissing = true)
  public Decoder maskingDecoder(
      ObjectFactory<HttpMessageConverters> msg,
      ObjectMapper maskingLoggerMapper,
      MaskingFeignProperties props) {
    DefaultMaskingDecoder decoder =
        new DefaultMaskingDecoder(maskingLoggerMapper, props.getMaxLogChars());
    decoder.setDelegate(new SpringDecoder(msg));
    return decoder;
  }

  //    @Bean
  //    @ConditionalOnMissingBean(ErrorDecoder.class)
  //    @ConditionalOnProperty(prefix = "masking.feign", name = "error-decoder-enabled", havingValue
  // = "true", matchIfMissing = true)
  //    public ErrorDecoder maskingErrorDecoder(ObjectMapper maskingLoggerMapper,
  //                                            MaskingFeignProperties props) {
  //        return new DefaultMaskingErrorDecoder(new ErrorDecoder.Default(), maskingLoggerMapper,
  // props.getMaxLogChars());
  //    }
}
