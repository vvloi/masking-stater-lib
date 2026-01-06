package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.dto.Config;

public class FullMaskStrategy implements MaskStrategy {
  @Override
  public String mask(String input, Config cfg) {
    if (input == null || input.isEmpty()) return input;
    int n = cfg.fixedMaskLen() > 0 ? cfg.fixedMaskLen() : input.length();
    return String.valueOf(cfg.maskChar()).repeat(n);
  }
}
