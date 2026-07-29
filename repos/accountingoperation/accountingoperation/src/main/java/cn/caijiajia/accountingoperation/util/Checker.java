package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * @author yuyizhao
 */
public class Checker {

    public static void checkArgument(boolean flag, String message) {
        if (!flag) {
            throw new CjjClientException(12001, message);
        }
    }

    public static void checkAndThrowException(boolean flag, String message) {
        if (flag) {
            throw new CjjClientException(12001, message);
        }
    }

    public static void throwClientException(String message) {
        throw new CjjClientException(12001, message);
    }

    public static CjjClientException createClientException(Exception ex, String message) {
        return new CjjClientException(12001, message, ex);
    }

  public static void checkBizFlow(boolean flag, String message) {
    if (!flag) {
      throw new BizFlowRetryException(message);
    }
  }

  public static BizFlowRetryException bizFlowRetryException(String message) {
      return new BizFlowRetryException(message);
  }



}
