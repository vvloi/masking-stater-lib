package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.dto.Config;

public class PartialRightMaskStrategy implements MaskStrategy {
  @Override
  public String mask(String input, Config cfg) {
    if (input == null || input.isEmpty()) return input;
    int n = input.length();
    int head = Math.min(cfg.keepHead(), n);
    int required = Math.max(0, n - head);
    int m = cfg.fixedMaskLen() > 0 ? cfg.fixedMaskLen() : Math.max(1, required);
    return input.substring(0, head) + String.valueOf(cfg.maskChar()).repeat(m);
  }
}
