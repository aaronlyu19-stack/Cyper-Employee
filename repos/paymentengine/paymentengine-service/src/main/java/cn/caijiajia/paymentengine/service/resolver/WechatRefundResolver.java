package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import cn.caijiajia.paymentengine.domain.bo.pay.*;
import cn.caijiajia.paymentengine.feign.PaymentFeignDelegate;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @create 2019-03-04 16:30
 */
@Service
public class WechatRefundResolver extends AbstractCommonPayResolver {

    @Autowired
    private PaymentFeignDelegate paymentDelegator;

    @Override
    public PayResultBo pay(PayParams payParams) {
        JSONObject jsonObject = JSON.parseObject(payParams.getPayInfo());
        Map<String, Object> requestParams = jsonObject;
        requestParams.put("bizSerial", payParams.getPayTradeNo());
        WeChatTransResult transResult = paymentDelegator.weChatPayRefund(requestParams);
        PayResultCode payResultCode = pcFunctions.convertResultCode(transResult);
        JSONObject payDigest = null;
        if (PayResultCode.isFinalStatus(payResultCode)) {
            payDigest = JSONObject.parseObject(JSONObject.toJSONString(transResult));
        }
        return pcFunctions.buildPayResultBo(
                Objects.isNull(transResult) ? null : transResult.getMessage(),
                Objects.isNull(transResult) ? null : transResult.getTransSerial(),
                payParams.getPayTradeNo(),
                payDigest,
                payResultCode,
                null);
    }

    @Override
    public String genPayTradeNo(PayInput payInput) {
        JSONObject jsonObject = JSON.parseObject(payInput.getPayInfo());
        return jsonObject.getString("bizSerial");
    }

    @Override
    public PayResultBo getPayResult(PayTradeBo payTradeBo) {
        return pcFunctions.getPayResult(null, payTradeBo.getPayTradeNo());
    }
}
