package cn.caijiajia.payment.innercommon.httpclientadapter;


import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.payment.innercommon.util.LitePayLog;
import cn.caijiajia.payment.innercommon.util.bo.LiteLogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * HttpClient 门面
 *
 * @author liMingLiang
 * @date 2019-08-07
 */
@Slf4j
@Component
public class PaymentHttpClientAdapter {

    private static final LitePayLog PAY_LOG = LitePayLog.of(log);

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    public void setTimeoutOnce(int timeout) {
        HttpClientThreadLocal.setConnectTimeout(timeout);
        HttpClientThreadLocal.setReadTimeout(timeout);
    }

    public void setResponseCharsetOnce(String charset) {
        HttpClientThreadLocal.setResponseCharset(charset);
    }

    String doPostFormGbk(String url, Map<String, String> params) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.doPostForm("egressgateway", url, params, null, HttpMediaTypeConstant.MEDIA_TYPE_FORM_GBK);
        PAY_LOG.info(LiteLogPayLoad.of("「egressgateway doPostXmlUtf8」" + resp, params));
        return resp;
    }

    String doPostFormUtf8(String url, Map<String, String> params) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.doPostForm("egressgateway", url, params, null, HttpMediaTypeConstant.MEDIA_TYPE_FORM);
        PAY_LOG.info(LiteLogPayLoad.of("「egressgateway doPostFormUtf8」" + resp, params));
        return resp;
    }

    String doPostXmlGbk(String url, String xmlContent) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.execute("egressgateway", url, "POST", xmlContent, null, HttpMediaTypeConstant.MEDIA_TYPE_XML_GBK);
        PAY_LOG.info(LiteLogPayLoad.of("「egressgateway doPostXmlGbk」" + resp, xmlContent));
        return resp;
    }

    String doPostXmlUtf8(String url, String xmlContent) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.execute("egressgateway", url, "POST", xmlContent, null, HttpMediaTypeConstant.MEDIA_TYPE_XML);
        PAY_LOG.info(LiteLogPayLoad.of("「egressgateway doPostXmlUtf8」" + resp, xmlContent));
        return resp;
    }

    String doGetFormUtf8(String url, Map<String, String> params) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.doGet("egressgateway", url, params, null, HttpMediaTypeConstant.MEDIA_TYPE_FORM);
        PAY_LOG.info(LiteLogPayLoad.of("「egressgateway doGetFormUtf8」" + resp, params));
        return resp;
    }

    private void omitAttachedStatisticsParamOnce() {
        HttpClientThreadLocal.setAttachedStatisticsParam(false);
    }
}
