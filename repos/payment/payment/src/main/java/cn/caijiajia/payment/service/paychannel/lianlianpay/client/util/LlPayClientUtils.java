package cn.caijiajia.payment.service.paychannel.lianlianpay.client.util;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.constants.LlPayInnerStatus;
import cn.caijiajia.payment.util.PayExceptionUtils;

/**
 * @author liMingLiang
 * @date 2019/9/2
 */
public class LlPayClientUtils {

    private LlPayClientUtils() {
    }

    public static PayStatus convertToPayStatus(LlPayInnerStatus status) {
        switch (status) {
            case SUCCESS:
                return PayStatus.SUCCESS;
            case FAILURE:
            case CANCEL:
            case CLOSED:
                return PayStatus.FAILED;
            case APPLY:
            case CHECK:
            case PROCESSING:
            case LOCAL_NOT_FOUND:
                return PayStatus.UNKNOWN;
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.LIANLIAN_RESULT_STATUS_NOT_IDENTIFY, status.name());
        }
    }
}
