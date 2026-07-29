package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.paymentengine.common.constant.PaymentengineConstant;
import cn.caijiajia.paymentengine.domain.bo.pay.*;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @create 2019-03-05 10:17
 */
@Service
public class AliPayResolver extends AbstractCommonPayResolver {


    @Override
    public PayResultBo pay(PayParams payParams) {
        return pcFunctions.getAppPayParams(payParams);
    }

    @Override
    public String genPayTradeNo(PayInput payInput) {
        AppPayParams appPayParams = JSONObject.parseObject(payInput.getPayInfo(), AppPayParams.class);
        if (StringUtils.isBlank(appPayParams.getOutTradeNo()))
            throw new CjjClientException(PaymentengineConstant.SUBMIT_OUTTRADENO_BLANK, PaymentengineConstant.SUBMIT_OUTTRADENO_BLANK_MSG);
        return appPayParams.getOutTradeNo();
    }

    @Override
    public PayResultBo getPayResult(PayTradeBo payTradeBo) {
        return pcFunctions.getAppPayResult(payTradeBo);
    }
}
