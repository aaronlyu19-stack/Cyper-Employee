package cn.caijiajia.payment.service.repository.signlog;

import cn.caijiajia.payment.common.bo.input.SignLogInput;
import cn.caijiajia.payment.common.bo.output.SignLogOutput;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;

/**
 * @author liMingLiang
 * @date 2019-01-15
 */
public interface ISignLogRepository {

    SignLogOutput getSignLogV2(SignLogInput signLogInput);

    /**
     * 订单表中统计签约记录
     * @param uid
     * @param cardNo
     * @param status
     * @param channel
     * @param merchantId
     * @param idNo
     * @param mobile
     * @return
     */
    long countSignLogPaymentTrans(String uid, String cardNo, TransResultStatus status, ThirdPartyChannel channel, String merchantId, String idNo, String mobile);
}
