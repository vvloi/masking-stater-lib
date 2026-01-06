package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.dto.Config;

public interface MaskStrategy {
  String mask(String input, Config config);
}
