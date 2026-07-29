package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;

/**
 * @author liMingLiang
 * @date 2019/8/23
 */
public class StatusConvertUtils {

    private StatusConvertUtils() {
    }

    public static PayStatus transLogStatusToPayStatus(TransResultStatus status) {
        switch (status) {
            case SUCCESS:
                return PayStatus.SUCCESS;
            case FAILED:
                return PayStatus.FAILED;
            case UNKNOWN:
                return PayStatus.UNKNOWN;
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.TRANS_STATUS_NOT_FOUND, status.name());
        }
    }

    public static TransResultStatus convertPayStatus2TransResultStatus(PayStatus status) {
        switch (status) {
            case SUCCESS:
                return TransResultStatus.SUCCESS;
            case FAILED:
                return TransResultStatus.FAILED;
            case UNKNOWN:
                return TransResultStatus.UNKNOWN;
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.TRANS_STATUS_NOT_FOUND, status.name() + ":" + status.getCaption());
        }
    }
}
