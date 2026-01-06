package com.preschool.libraries.domaincommon.util;

import com.preschool.libraries.domaincommon.constant.CommonConstants;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.stream.Stream;
import lombok.experimental.UtilityClass;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@UtilityClass
public class PathUtils {
  public String[] buildIgnorePaths(String... ignorePaths) {
    Stream<String> stream1 =
        (ignorePaths == null || ignorePaths.length == 0)
            ? Stream.empty()
            : Arrays.stream(ignorePaths);
    Stream<String> stream2 = Arrays.stream(CommonConstants.INTERNAL_TOOLS_URL);

    return Stream.concat(stream1, stream2).toArray(String[]::new);
  }

  public boolean isIgnorePath(String path, String... ignorePaths) {
    return Arrays.stream(ignorePaths).anyMatch(path::startsWith);
  }

  public boolean isIgnorePath(String... ignorePaths) {
    HttpServletRequest request =
        ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    String path = request.getRequestURI();
    return Arrays.stream(ignorePaths).anyMatch(path::startsWith);
  }
}
