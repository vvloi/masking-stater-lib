package com.preschool.maskingstarter;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.dto.Config;
import com.preschool.maskingstarter.maskingstrategy.MaskStrategy;
import com.preschool.maskingstarter.maskingstrategy.MaskStrategyFactory;
import java.io.IOException;

public class SensitiveDataSerializer extends JsonSerializer<String> {
  private final boolean enabled;
  private final MaskStrategy strategy;
  private final Config cfg;

  public SensitiveDataSerializer(SensitiveData ann) {
    this.enabled = (ann != null);
    this.strategy = enabled ? MaskStrategyFactory.getInstance(ann.maskType()) : null;
    if (ann == null) {
      this.cfg = null;
    } else {
      char ch = ann.maskChar().isEmpty() ? '*' : ann.maskChar().charAt(0);
      this.cfg =
          Config.of(
              enabled,
              ann.maskType(),
              ann.visiblePrefixLength(),
              ann.visibleSuffixLength(),
              ch,
              ann.maskLength());
    }
  }

  @Override
  public void serialize(String value, JsonGenerator gen, SerializerProvider serializers)
      throws IOException {
    if (!enabled || value == null) {
      gen.writeString(value);
      return;
    }
    gen.writeString(strategy.mask(value, cfg));
  }
}
