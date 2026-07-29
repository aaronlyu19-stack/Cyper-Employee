package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.payment.common.req.corporatemerchpay.CorporateMerchPaySubmitReq;
import cn.caijiajia.paymentengine.domain.bo.pay.PayParams;
import cn.caijiajia.paymentengine.domain.bo.pay.PayResultBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @program paymentcore-parent
 * @description: 对公打款
 * @author: moruihai
 * @create: 2019/05/13 15:20
 */
@Service
@Slf4j
public class CorporatePayResolver extends AbstractCommonPayResolver {
    @Override
    public PayResultBo pay(PayParams payParams) {
        CorporateMerchPaySubmitReq corporateMerchPaySubmitReq = JSONObject.parseObject(payParams.getPayInfo(), CorporateMerchPaySubmitReq.class);
        return pcFunctions.corporateMerchPay(corporateMerchPaySubmitReq, payParams.getPayTradeNo());
    }

    @Override
    public PayResultBo getPayResult(PayTradeBo payTradeBo) {
        return pcFunctions.getCorporatePayResult(payTradeBo.getPayTradeNo());
    }
}
