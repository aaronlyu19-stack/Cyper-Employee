package cn.caijiajia.repayengineapi.utils;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.ErrorCode;

/**
 * 异常处理
 * @description: 异常处理
 * @author: wuqingwu
 * @create: 2024/09/20 11:00
 */
public class REExceptionUtil {


    public static CjjServerException newServerException(ErrorCode errorCode) {
        if (errorCode != null) {
            return new CjjServerException(errorCode.getCode(), errorCode.getMsg());
        }
        return new CjjServerException();
    }

    public static CjjServerException newServerException(ErrorCode errorCode, Throwable e) {

        if (errorCode != null) {
            return new CjjServerException(errorCode.getCode(), errorCode.getMsg(), e);
        }
        return new CjjServerException();
    }

    public static CjjServerException newServerException(ErrorCode errorCode, Object... arguments) {
        if (errorCode != null) {
            return new CjjServerException(errorCode.getCode(),
                    String.format(errorCode.getMsg(), arguments));
        }
        return new CjjServerException();
    }

    public static CjjServerException newServerExceptionWithDevMsg(ErrorCode errorCode, String msg) {
        if (errorCode != null) {
            return new CjjServerException(errorCode.getCode(), errorCode.getMsg(), msg);
        }
        return new CjjServerException();
    }

    public static CjjServerException newServerExceptionWithDevMsg(ErrorCode errorCode, String msg, Throwable cause) {
        if (errorCode != null) {
            return new CjjServerException(errorCode.getCode(), errorCode.getMsg(), msg, cause);
        }
        return new CjjServerException();
    }

    public static CjjClientException newClientException(ErrorCode errorCode) {
        if (errorCode != null) {
            return new CjjClientException(errorCode.getCode(), errorCode.getMsg());
        }
        return new CjjClientException();
    }


    public static CjjClientException newClientExceptionWithDevMsg(ErrorCode errorCode, String msg) {
        if (errorCode != null) {
            return new CjjClientException(errorCode.getCode(), errorCode.getMsg(), msg);
        }
        return new CjjClientException();
    }


    public static CjjClientException newClientException(ErrorCode errorCode, Object... arguments) {
        if (errorCode != null) {
            return new CjjClientException(errorCode.getCode(), String.format(errorCode.getMsg(), arguments));
        }
        return new CjjClientException();
    }

    public static CjjClientException newClientExceptionWithDevMsg(ErrorCode errorCode, String msg, Throwable cause) {
        if (errorCode != null) {
            return new CjjClientException(errorCode.getCode(), errorCode.getMsg(), msg, cause);
        }
        return new CjjClientException();
    }

    public static CjjServerException innerError(String errorMsg) {
        return new CjjServerException(ErrorCode.INNER_ERROR.getCode(), errorMsg);
    }

}
