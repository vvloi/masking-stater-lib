package com.preschool.maskingstarter.enumeration;

public enum MaskType {
  FULL, // mask all characters
  PARTIAL_RIGHT, // keep head, mask the rest
  PARTIAL_LEFT, // mask head, keep tail
  PARTIAL_MIDDLE // keep head & tail, mask the middle
}
