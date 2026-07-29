package cn.caijiajia.payment.service.common.paychannel.nowpay.service;

import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.service.common.paychannel.nowpay.util.Md5Facade;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/6
 */
@Component
public class NowPayProperties {

    @Getter
    @Value("${nowpay.appid}")
    private String appId;

    @Getter
    @Value("${nowpay.secretKey}")
    private String secretKey;

    @Getter
    @Value("${url.nowpay.callback}")
    private String notifyUrl;

    @Getter
    @Value("${url.nowpay.callback.v2}")
    private String notifyUrlV2;


    @Autowired
    private PaymentConfigFunctions configFunctions;

    public String calcParamsEncoded(Map<String, String> params) {
        return Md5Facade.assembleToForm(params).toString();
    }

    public String calcNotifyUrl() {
        if (configFunctions.isSwitchOn(FunSwitchCode.NOWPAY_URL_ENCODE)) {
            return getNotifyUrlV2();
        }
        return getNotifyUrl();
    }
}
