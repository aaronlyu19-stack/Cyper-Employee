package cn.caijiajia.payment.service.middleware.localhttp.localclient;


import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.payment.service.middleware.localhttp.IPaymentLocalHttpClient;
import cn.caijiajia.payment.service.middleware.localhttp.service.HttpClientPathGather;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.IPayChannelGwApi;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.LogPayLoadHttp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * HttpClient 门面
 *
 * @author liMingLiang
 * @date 2019-09-24
 */
@Slf4j
public class PaymentLocalHttpClientServiceTemplate implements IPaymentLocalHttpClient {

    private static final PayLog PAY_LOG = PayLog.of(log);
    private static final String STR_EGRESS_GATE_WAY = "egressgateway";

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    @Autowired
    private HttpClientPathGather pathGather;

    private String getUri(IPayChannelGwApi gwApi) {
        return pathGather.calcEgressRelativePath(gwApi);
    }

    @Override
    public String postFormGbk(IPayChannelGwApi gwApi, Map<String, String> params) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.doPostForm(STR_EGRESS_GATE_WAY, getUri(gwApi), params, null, HttpMediaTypeConstant.MEDIA_TYPE_FORM_GBK);
        PAY_LOG.info(LogPayLoadHttp.of("egressgateway doPostXmlGbk", getUri(gwApi), params, resp));
        return resp;
    }

    @Override
    public String postFormUtf8(IPayChannelGwApi gwApi, Map<String, String> params) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.doPostForm(STR_EGRESS_GATE_WAY, getUri(gwApi), params, null, HttpMediaTypeConstant.MEDIA_TYPE_FORM);
        PAY_LOG.info(LogPayLoadHttp.of("「egressgateway doPostFormUtf8」", getUri(gwApi), params, resp));
        return resp;
    }

    @Override
    public String postXmlGbk(IPayChannelGwApi gwApi, String xmlContent) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.execute(STR_EGRESS_GATE_WAY, getUri(gwApi), "POST", xmlContent, null, HttpMediaTypeConstant.MEDIA_TYPE_XML_GBK);
        PAY_LOG.info(LogPayLoadHttp.of("「egressgateway doPostXmlGbk」", getUri(gwApi), xmlContent, resp));
        return resp;
    }

    @Override
    public String postXmlUtf8(IPayChannelGwApi gwApi, String xmlContent) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.execute(STR_EGRESS_GATE_WAY, getUri(gwApi), "POST", xmlContent, null, HttpMediaTypeConstant.MEDIA_TYPE_XML);
        PAY_LOG.info(LogPayLoadHttp.of("「egressgateway doPostXmlUtf8」", getUri(gwApi), xmlContent, resp));
        return resp;
    }

    @Override
    public String postJsonUtf8(IPayChannelGwApi gwApi, String jsonContent) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.doPostJson(STR_EGRESS_GATE_WAY, getUri(gwApi), jsonContent, null, null);
        PAY_LOG.info(LogPayLoadHttp.of("「egressgateway doPostJsonUtf8」", getUri(gwApi), jsonContent, resp));
        return resp;
    }

    private void omitAttachedStatisticsParamOnce() {
        HttpClientThreadLocal.setAttachedStatisticsParam(false);
    }
}
