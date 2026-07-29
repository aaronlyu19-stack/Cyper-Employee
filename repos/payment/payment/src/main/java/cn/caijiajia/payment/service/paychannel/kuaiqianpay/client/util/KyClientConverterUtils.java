package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.util;

import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base.KqXmlContent;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base.MasMessage;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.config.bo.CommonConfig;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import lombok.extern.slf4j.Slf4j;

import java.util.Base64;
import java.util.function.BiFunction;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
@Slf4j
public class KyClientConverterUtils {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private KyClientConverterUtils() {
    }

    public static <T, R extends KqXmlContent> MasMessage createFinalRequest(T req, CommonConfig config, BiFunction<T, CommonConfig, R> function) {
        R innerReq = function.apply(req, config);
        PAY_LOG.info(LogPayLoad.of("快钱支付「" + innerReq.obtainKqBizType().getApiDesc() + "」原始请求", req));
        MasMessage masMessage = new MasMessage();
        masMessage.setContent(innerReq);
        return masMessage;
    }

    /**
     * 计算通用认证「Authorization」的header
     */
    public static String calcAuthHeader(CommonConfig commonConfig) {
        String authString = commonConfig.getMerchantId() + ":" + commonConfig.getKeyStorePassWord();
        return "Basic " + Base64.getEncoder().encodeToString(authString.getBytes());
    }
}
