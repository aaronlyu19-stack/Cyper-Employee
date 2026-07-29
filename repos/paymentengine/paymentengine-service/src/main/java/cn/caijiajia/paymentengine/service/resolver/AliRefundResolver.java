package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.payment.common.req.AppPayRefundReq;
import cn.caijiajia.payment.common.req.AppPayRefundResultReq;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.paymentengine.domain.bo.pay.PayParams;
import cn.caijiajia.paymentengine.domain.bo.pay.PayResultBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.feign.PaymentFeignDelegate;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @create 2019-03-05 10:26
 */
@Service
public class AliRefundResolver extends AbstractCommonPayResolver {

    @Autowired
    private PaymentFeignDelegate thirdAppPayRpc;

    @Override
    public PayResultBo pay(PayParams payParams) {
        AppPayRefundReq appPayRefundReq = JSONObject.parseObject(payParams.getPayInfo(), AppPayRefundReq.class);
        appPayRefundReq.setBizSerial(payParams.getPayTradeNo());
        PaymentResultResp paymentResultResp = thirdAppPayRpc.appPayRefund(appPayRefundReq);
        return pcFunctions.dealPaymentResultResp(paymentResultResp, payParams.getPayTradeNo());
    }

    @Override
    public PayResultBo getPayResult(PayTradeBo payTradeBo) {
        AppPayRefundReq appPayRefundReq = JSONObject.parseObject(payTradeBo.getPayInfo(), AppPayRefundReq.class);
        AppPayRefundResultReq appPayRefundResultReq = AppPayRefundResultReq.builder().bizSerial(appPayRefundReq.getOriginBizSerial()).build();
        Map<String, String> parameters = Maps.newHashMap();
        parameters.put("bizSerial", appPayRefundResultReq.getBizSerial());
        PaymentResultResp paymentResultResp = thirdAppPayRpc.getAppPayRefundResult(parameters);
        return pcFunctions.dealPaymentResultResp(paymentResultResp, payTradeBo.getPayTradeNo());
    }
}
