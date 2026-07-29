package cn.caijiajia.payment.service.paychannel.kuaiqianpay;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.common.channel.ThirdPartyChannelService;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.service.KuaiQianTransService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-05-22
 */
@Service
public class KuaiQianPayImpl implements ThirdPartyChannelService {

    @Autowired
    private KuaiQianTransService kuaiQianTransService;

    @Override
    public TransResult getPayResult(PaymentTrans paymentTrans) {
        return null;
    }

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(kuaiQianTransService.querySerialNo());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.KUAIQIANPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.KUAIQIANPAY;
    }

}
