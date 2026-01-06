package com.preschool.maskingstarter.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "masking.feign")
public class MaskingFeignProperties {
  /** Enable logging encoder bean if no custom Encoder present. */
  private boolean encoderEnabled = true;

  /** Enable logging decoder bean if no custom Decoder present. */
  private boolean decoderEnabled = true;

  /** Enable logging error-decoder bean if no custom ErrorDecoder present. */
  private boolean errorDecoderEnabled = true;

  /** Max characters printed in logs. */
  private int maxLogChars = 1024;
}
