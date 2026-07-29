package cn.caijiajia.repayfront.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;

/**
 * @author houjun
 * @date 2018/5/16 19:52
 */
public class RepayExceptionUtils {

    private RepayExceptionUtils() {
    }

    public static CjjServerException newServerExceptionWithDevMsg(IErrorRepCode errorRspCode, String msg) {
        if (errorRspCode != null) {
            return new CjjServerException(errorRspCode.getCode(), errorRspCode.getMsg(), msg);
        }
        return new CjjServerException();
    }

    public static CjjServerException newServerExceptionWithDevMsg(IErrorRepCode errorRspCode, String msg, Throwable e) {
        if (errorRspCode != null) {
            return new CjjServerException(errorRspCode.getCode(), errorRspCode.getMsg(), msg, e);
        }
        return new CjjServerException(e);
    }

    public static CjjClientException newClientExceptionWithDevMsg(IErrorRepCode errorRspCode, String msg) {
        if (errorRspCode != null) {
            return new CjjClientException(errorRspCode.getCode(), errorRspCode.getMsg(), msg);
        }
        return new CjjClientException();
    }

    public static CjjClientException newClientExceptionWithDevMsg(IErrorRepCode errorRspCode, String msg, Throwable e) {
        if (errorRspCode != null) {
            return new CjjClientException(errorRspCode.getCode(), errorRspCode.getMsg(), msg, e);
        }
        return new CjjClientException(e);
    }
}
