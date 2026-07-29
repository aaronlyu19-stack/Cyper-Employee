package cn.caijiajia.payment.service.paychannel.baidupay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayQueryBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayQueryResultBo;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.payment.util.PayUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Author: YantaoSha
 * @Description:
 * @Date: Created in 下午5:54 2018/3/22
 */
@Slf4j
@Component
public class BaiduFullCardPayImpl extends BaseChannelService {

    @Autowired
    private BaiduPayCommonService baiduPayCommonService;

    @Autowired
    private BaiduPayTransService baiduPayTransService;

    @Autowired
    private IMerchPayService merchPayService;

    @Autowired
    private PaymentTransService paymentTransService;

    /**
     * 代付结果查询
     *
     * @param paymentTrans
     * @return
     */
    @Override
    public TransResult getPayResult(PaymentTrans paymentTrans) {
        TransResult result = new TransResult();
        String message = "";
        String tradeMsg = null;
        TransResultStatus transState = TransResultStatus.UNKNOWN;
        Integer code = null;
        String transResultCode = "";
        try {
            MerchPayQueryBo merchPayQueryBo = new MerchPayQueryBo();
            merchPayQueryBo.setBizSerial(paymentTrans.getBizSerial());
            merchPayQueryBo.setThirdPartyChannel(getChannel());
            MerchPayQueryResultBo merchPayQueryResultBo = merchPayService.merchPayQuery(merchPayQueryBo);

            if (merchPayQueryResultBo != null) {
                if (PayUtils.isFinalStatus(merchPayQueryResultBo.getTransResultStatusEnum())) {
                    transState = merchPayQueryResultBo.getTransResultStatusEnum();
                }
                try {
                    code = Integer.valueOf(merchPayQueryResultBo.getThirdPartyCode());
                } catch (Exception e) {
                    log.warn("BaiduFullCardPayImpl getPayResult code={} convert error", merchPayQueryResultBo.getThirdPartyCode(), e);
                }
                message = merchPayQueryResultBo.getThirdPartyMessage();
                tradeMsg = merchPayQueryResultBo.getThirdPartyMessage();
                transResultCode = merchPayQueryResultBo.getThirdPartyCode();
            }

        } catch (Exception e) {
            log.error("百度获取代付交易结果异常, merchSerial={}", paymentTrans.getThirdPartyMerchSerial(), e);
        }

        if (StringUtils.isEmpty(paymentTrans.getResult())
                || !paymentTrans.getResult().equals(transState.toString())) {
            paymentTransService.updatePaymentTrans(paymentTrans.getOrderNo(), tradeMsg, transState, code);
        }

        result.setTransSerial(String.valueOf(paymentTrans.getOrderNo()));
        result.setCode(code);
        result.setMessage(message);
        result.setResult(transState);
        result.setTransResultCode(transResultCode);
        return result;
    }

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(baiduPayTransService.querySerialNo());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.BAIDUFULLCARDPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.BAIDUFULLCARDPAY;
    }
}
