package cn.caijiajia.payment.service.common.channel;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;

/**
 * Created by roderickWang on 3/16/16.
 */
public interface ThirdPartyChannelService {

    TransResult getPayResult(PaymentTrans paymentTrans);

    void initUserTransLog(TransLog transLog, String merchId);

    boolean isSupportV2(UserPayForm form);

    /**
     * 获取逻辑扣款渠道
     *
     * @return
     */
    ThirdPartyChannel getChannel();

    /**
     * 获取真实扣款渠道
     *
     * @return
     */
    ThirdPartyChannel getRealChannel();
}
