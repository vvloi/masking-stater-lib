package com.preschool.maskingstarter.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "masking.web")
public class MaskingWebProperties {
  private boolean adviceEnabled = false; // default OFF
}
