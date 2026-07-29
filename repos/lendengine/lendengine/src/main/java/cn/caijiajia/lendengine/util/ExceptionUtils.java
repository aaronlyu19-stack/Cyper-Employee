package cn.caijiajia.lendengine.util;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;

/**
 * @Auther: houjun
 * @Date: 2018/5/16 19:52
 * @Description:
 */
public class ExceptionUtils {

    private ExceptionUtils() {
    }

    public static CjjServerException newServerException(ErrorRspCode errorRspCode) {
        if (errorRspCode != null)
            return new CjjServerException(errorRspCode.getCode(), errorRspCode.getMsg());
        return new CjjServerException();
    }

    public static CjjServerException newServerExceptionWithMsg(ErrorRspCode errorRspCode, String msg) {
        if (errorRspCode != null)
            return new CjjServerException(errorRspCode.getCode(), LEUtils.nvl(msg, errorRspCode.getMsg()));
        return new CjjServerException();
    }

    public static CjjServerException newServerException(ErrorRspCode errorRspCode, Object... arguments) {
        if (errorRspCode != null)
            return new CjjServerException(errorRspCode.getCode(), String.format(errorRspCode.getMsg(), arguments));
        return new CjjServerException();
    }

    public static CjjServerException newServerException(ErrorRspCode errorRspCode, Throwable e) {
        if (errorRspCode != null)
            return new CjjServerException(errorRspCode.getCode(), errorRspCode.getMsg(), e);
        return new CjjServerException();
    }

    public static CjjServerException innerError(String errorMsg) {
        return new CjjServerException(ErrorRspCode.INNER_ERROR.getCode(), errorMsg);
    }


    public static CjjClientException newClientException(ErrorRspCode errorRspCode) {
        if (errorRspCode != null)
            return new CjjClientException(errorRspCode.getCode(), errorRspCode.getMsg());
        return new CjjClientException();
    }

    public static CjjClientException newClientExceptionWithMsg(ErrorRspCode errorRspCode, String msg) {
        if (errorRspCode != null)
            return new CjjClientException(errorRspCode.getCode(), LEUtils.nvl(msg, errorRspCode.getMsg()));
        return new CjjClientException();
    }

    public static CjjClientException newClientException(ErrorRspCode errorRspCode, Object... arguments) {
        if (errorRspCode != null)
            return new CjjClientException(errorRspCode.getCode(), String.format(errorRspCode.getMsg(), arguments));
        return new CjjClientException();
    }

}
