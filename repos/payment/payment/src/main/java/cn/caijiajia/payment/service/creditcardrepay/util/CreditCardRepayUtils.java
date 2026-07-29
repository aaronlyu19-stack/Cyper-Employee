package cn.caijiajia.payment.service.creditcardrepay.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.util.PayExceptionUtils;

/**
 * @author liMingLiang
 * @date 2019/11/25
 */
public class CreditCardRepayUtils {

    private CreditCardRepayUtils() {
    }

    public static void checkCreditCardRepayInput(CreditCardRepayInput input) {
        if (input.getDeductAmount() == null) {
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.API_INPUT_PARAMS_NOT_FOUND, "储蓄卡实际扣款金额不能为空");
        }
    }
}
