package cn.caijiajia.payment.service.common.egress.service;


import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.payment.util.LogPayLoadHttp;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.Map;

/**
 * HttpClient 门面
 *
 * @author liMingLiang
 * @date 2019-10-28
 */
@Slf4j
@Service
public class PaymentDynamicAliasHttpClientService {

    private static final PayLog PAY_LOG = PayLog.of(log);
    private static final String STR_EGRESS_GATE_WAY = "egressgateway";

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    public String postXmlUtf8(String egressPath, String xmlContent) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.execute(STR_EGRESS_GATE_WAY, egressPath, "POST", xmlContent, null, HttpMediaTypeConstant.MEDIA_TYPE_XML);
        PAY_LOG.info(LogPayLoadHttp.of("egressgateway doPostXmlUtf8", egressPath, xmlContent, resp));
        return resp;
    }

    public String postXmlUtf8(String egressPath, String xmlContent, String userName, String passWord) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.execute(STR_EGRESS_GATE_WAY, egressPath, "POST", xmlContent, baseAuthHeader(userName, passWord), HttpMediaTypeConstant.MEDIA_TYPE_XML);
        PAY_LOG.info(LogPayLoadHttp.of("egressgateway doPostXmlUtf8 Basic auth", egressPath, xmlContent, resp));
        return resp;
    }

    /**
     * 计算通用认证「Authorization」的header
     */
    private Map<String, String> baseAuthHeader(String userName, String passWord) {
        return Maps.newHashMap("Authorization", basicAuth(userName, passWord));
    }

    /**
     * 计算通用认证「Authorization」的header
     */
    private String basicAuth(String userName, String passWord) {
        String authString = userName + ":" + passWord;
        return "Basic " + Base64.getEncoder().encodeToString(authString.getBytes());
    }

    private void omitAttachedStatisticsParamOnce() {
        HttpClientThreadLocal.setAttachedStatisticsParam(false);
    }
}
