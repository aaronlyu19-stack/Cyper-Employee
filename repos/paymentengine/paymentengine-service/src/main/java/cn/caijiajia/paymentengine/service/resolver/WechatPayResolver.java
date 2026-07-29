package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.paymentengine.domain.bo.pay.*;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @create 2019-03-04 15:06
 */
@Service
public class WechatPayResolver extends AbstractCommonPayResolver {

    @Override
    public PayResultBo pay(PayParams payParams) {
        return pcFunctions.getAppPayParams(payParams);
    }

    @Override
    public String genPayTradeNo(PayInput payInput) {
        AppPayParams appPayParams = JSONObject.parseObject(payInput.getPayInfo(), AppPayParams.class);
        return appPayParams.getBizSerial();
    }

    @Override
    public PayResultBo getPayResult(PayTradeBo payTradeBo) {
        return pcFunctions.getAppPayResult(payTradeBo);
    }
}
