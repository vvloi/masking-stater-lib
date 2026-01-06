// com/preschool/maskingstarter/annotation/sensitivedata/SensitiveData.java
package com.preschool.maskingstarter.annotation;

import com.preschool.maskingstarter.enumeration.MaskType;
import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Documented
public @interface SensitiveData {
  MaskType maskType() default MaskType.PARTIAL_RIGHT; // default keep head, mask tail

  int visiblePrefixLength() default 0; // number of head characters to keep

  int visibleSuffixLength() default 0; // number of tail characters to keep

  String maskChar() default "*"; // masking char

  int maskLength() default 0; // 0 = auto length
}
