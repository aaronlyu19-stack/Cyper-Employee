package cn.caijiajia.lendengine.util;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;

/**
 * @author wuxiaoxing
 * @description
 * @create 2018-11-28 下午6:30
 */
public class MonitorExceptionUtil {

    public static CjjClientException newClientException(ErrorRspCode errorRspCode, String msg, Integer seq_no) {
        return new CjjClientException(errorRspCode.getCode(), LEUtils.nvl(msg, errorRspCode.getMsg()), seq_no.toString());
    }

    public static CjjClientException newClientException(int code, String message, Integer seq_no) {
        return new CjjClientException(code, message, seq_no.toString());
    }

    public static CjjClientException newClientException(int code, String message, String seq_no) {
        return new CjjClientException(code, message, seq_no);
    }

    public static CjjClientException newClientException(ErrorRspCode errorRspCode, Integer seq_no) {
        return new CjjClientException(errorRspCode.getCode(), errorRspCode.getMsg(), seq_no.toString());
    }

    public static CjjClientException newClientException(ErrorRspCode errorRspCode, Integer seq_no, Object... arguments) {
        return new CjjClientException(errorRspCode.getCode(), String.format(errorRspCode.getMsg(), arguments), seq_no.toString());
    }

    public static CjjClientException newClientExceptionWithMsg(ErrorRspCode errorRspCode, Integer seq_no, String msg) {
        return new CjjClientException(errorRspCode.getCode(), msg, seq_no.toString());
    }

}
