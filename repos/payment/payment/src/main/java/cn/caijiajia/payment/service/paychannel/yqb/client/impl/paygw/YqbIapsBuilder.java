package cn.caijiajia.payment.service.paychannel.yqb.client.impl.paygw;

import cn.caijiajia.payment.service.paychannel.yqb.bo.YqbBaseConfig;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util.IapsEncryptUtils;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util.RespDealUtils;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/23
 */
@Slf4j
public class YqbIapsBuilder {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private YqbIapsBuilder() {
    }

    public static Map<String, String> buildFormForIaps(Object req) {
        PAY_LOG.info("平安壹钱包IAPS请求明文：" + JSON.toJSONString(req));
        Map<String, String> formMap = IapsEncryptUtils.createFormMap(req, true);
        PAY_LOG.info("平安壹钱包IAPS请求密文：" + JSON.toJSONString(formMap));
        return formMap;
    }

    public static String buildResp(String respStr, YqbBaseConfig yqbBaseConfig) {
        PAY_LOG.info("平安壹钱包IAPS响应密文：" + respStr);
        Map<String, String> returnMap = RespDealUtils.checkAndDealResp(respStr, yqbBaseConfig);
        String resp = JSON.toJSONString(returnMap);
        PAY_LOG.info("平安壹钱包IAPS响应明文：" + resp);
        return resp;
    }
}
