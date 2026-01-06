package com.preschool.maskingstarter.maskingstrategy;

import com.preschool.maskingstarter.enumeration.MaskType;
import java.util.HashMap;
import java.util.Map;

public class MaskStrategyFactory {
  private static final Map<MaskType, MaskStrategy> STRATEGIES;

  static {
    STRATEGIES = new HashMap<>();
    STRATEGIES.put(MaskType.FULL, new FullMaskStrategy());
    STRATEGIES.put(MaskType.PARTIAL_RIGHT, new PartialRightMaskStrategy());
    STRATEGIES.put(MaskType.PARTIAL_LEFT, new PartialLeftMaskStrategy());
    STRATEGIES.put(MaskType.PARTIAL_MIDDLE, new PartialMiddleMaskStrategy());
  }

  public static MaskStrategy getInstance(MaskType type) {
    return STRATEGIES.get(type);
  }
}
