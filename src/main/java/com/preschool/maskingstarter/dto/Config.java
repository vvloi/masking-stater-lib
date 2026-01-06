package com.preschool.maskingstarter.dto;

import com.preschool.maskingstarter.enumeration.MaskType;

public record Config(
    boolean enabled, MaskType type, int keepHead, int keepTail, char maskChar, int fixedMaskLen) {
  public static Config of(
      boolean enabled, MaskType type, int keepHead, int keepTail, char maskChar, int fixedMaskLen) {
    return new Config(
        enabled,
        type,
        Math.max(0, keepHead),
        Math.max(0, keepTail),
        maskChar,
        Math.max(0, fixedMaskLen));
  }
}
