package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.payment.common.req.MerchPayReq;
import cn.caijiajia.paymentengine.domain.bo.pay.PayParams;
import cn.caijiajia.paymentengine.domain.bo.pay.PayResultBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @create 2019-02-11 09:44
 */
@Service
@Slf4j
public class MerchPayResolver extends AbstractCommonPayResolver {

    @Override
    public PayResultBo pay(PayParams payParams) {
        MerchPayReq merchPayReq = JSONObject.parseObject(payParams.getPayInfo(), MerchPayReq.class);
        return pcFunctions.merchPay(merchPayReq, payParams.getPayTradeNo());
    }

    @Override
    public PayResultBo getPayResult(PayTradeBo payTradeBo) {
        MerchPayReq merchPayReq = JSONObject.parseObject(payTradeBo.getPayInfo(), MerchPayReq.class);
        return pcFunctions.getPayResult(merchPayReq.getBizCode(), payTradeBo.getPayTradeNo());
    }
}
