package cn.caijiajia.feecalculator.common.constant;

import cn.caijiajia.mvc.exceptions.CjjServerException;

import java.util.function.Supplier;

public class ErrorCodeUtil {

  public static void sparkingError(boolean result, ErrorCode errorCode) {
    sparkingError(result, errorCode, errorCode.getValue());
  }

  public static void sparkingError(boolean result, ErrorCode errorCode, String errMsg) {
    if (!result) {
      throw new CjjServerException(errorCode.getCode(), errMsg);
    }
  }
}
