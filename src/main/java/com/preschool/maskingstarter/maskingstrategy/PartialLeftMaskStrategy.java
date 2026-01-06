package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.dto.Config;

public class PartialLeftMaskStrategy implements MaskStrategy {

  @Override
  public String mask(String input, Config cfg) {
    if (input == null || input.isEmpty()) return input;
    int n = input.length();
    int tail = Math.min(cfg.keepTail(), n);
    int required = Math.max(0, n - tail);
    int m = cfg.fixedMaskLen() > 0 ? cfg.fixedMaskLen() : Math.max(1, required);
    return String.valueOf(cfg.maskChar()).repeat(m) + input.substring(n - tail);
  }
}
