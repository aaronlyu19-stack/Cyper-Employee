package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;

/**
 * @author limingliang
 */
public class MonitorV2ExceptionUtils {

    private MonitorV2ExceptionUtils() {
    }

    public static void throwException(ErrorRspCode errorRspCode) {
        throw MonitorExceptionUtil.newClientException(errorRspCode, BlockedSenceConstants.LOAN_STEP_END_DEFAULT);
    }

    public static void throwException(ErrorRspCode errorRspCode, Object... arguments) {
        throw MonitorExceptionUtil.newClientException(errorRspCode, String.format(errorRspCode.getMsg(), arguments), BlockedSenceConstants.LOAN_STEP_END_DEFAULT);
    }

    public static void throwException(ErrorRspCode errorRspCode, String msg, Integer seqNo) {
        throw MonitorExceptionUtil.newClientException(errorRspCode, msg, seqNo);
    }

    public static void throwException(int code, String message, Integer seqNo) {
        throw MonitorExceptionUtil.newClientException(code, message, seqNo);
    }

    public static void throwException(int code, String message, String seqNo) {
        throw MonitorExceptionUtil.newClientException(code, message, seqNo);
    }

    public static void throwException(ErrorRspCode errorRspCode, Integer seqNo) {
        throw MonitorExceptionUtil.newClientException(errorRspCode, seqNo);
    }

    public static void throwException(ErrorRspCode errorRspCode, Integer seqNo, Object... arguments) {
        throw MonitorExceptionUtil.newClientException(errorRspCode, seqNo, arguments);
    }

    public static void throwExceptionWithMsg(ErrorRspCode errorRspCode, Integer seqNo, String msg) {
        throw MonitorExceptionUtil.newClientExceptionWithMsg(errorRspCode, seqNo, msg);
    }
}
