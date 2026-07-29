package cn.caijiajia.payment.service.middleware.localhttp;

import cn.caijiajia.payment.service.common.paygw.paychannelapi.IPayChannelGwApi;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.LogPayLoadHttp;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/24
 */
public interface IPaymentLocalHttpClient {

    String postFormGbk(IPayChannelGwApi gwApi, Map<String, String> params);

    String postFormUtf8(IPayChannelGwApi gwApi, Map<String, String> params);

    String postXmlGbk(IPayChannelGwApi gwApi, String xmlContent);

    String postXmlUtf8(IPayChannelGwApi gwApi, String xmlContent);

    String postJsonUtf8(IPayChannelGwApi gwApi, String jsonContent);

    default String doPostFormGbk(IPayChannelGwApi gwApi, Map<String, String> params, PayLog payLog) {
        logForDebug(payLog, LogPayLoadHttp.of("生产禁止使用 doPostFormGbk", gwApi.name() + "「" + gwApi.getPayGwAppId().getAppName() + gwApi.getApiDesc() + "」", params, null));
        return postFormGbk(gwApi, params);
    }

    default String doPostFormUtf8(IPayChannelGwApi gwApi, Map<String, String> params, PayLog payLog) {
        logForDebug(payLog, LogPayLoadHttp.of("生产禁止使用 doPostFormUtf8", gwApi.name() + "「" + gwApi.getPayGwAppId().getAppName() + gwApi.getApiDesc() + "」", params, null));
        return postFormUtf8(gwApi, params);
    }

    default String doPostXmlGbk(IPayChannelGwApi gwApi, String xmlContent, PayLog payLog) {
        logForDebug(payLog, LogPayLoadHttp.of("生产禁止使用 doPostXmlGbk", gwApi.name() + "「" + gwApi.getPayGwAppId().getAppName() + gwApi.getApiDesc() + "」", xmlContent, null));
        return postXmlGbk(gwApi, xmlContent);
    }

    default String doPostXmlUtf8(IPayChannelGwApi gwApi, String xmlContent, PayLog payLog) {
        logForDebug(payLog, LogPayLoadHttp.of("生产禁止使用 doPostXmlUtf8", gwApi.name() + "「" + gwApi.getPayGwAppId().getAppName() + gwApi.getApiDesc() + "」", xmlContent, null));
        return postXmlUtf8(gwApi, xmlContent);
    }

    default String doPostJsonUtf8(IPayChannelGwApi gwApi, String jsonContent, PayLog payLog) {
        logForDebug(payLog, LogPayLoadHttp.of("生产禁止使用 doPostJsonUtf8", gwApi.name() + "「" + gwApi.getPayGwAppId().getAppName() + gwApi.getApiDesc() + "」", jsonContent, null));
        return postJsonUtf8(gwApi, jsonContent);
    }

    default void logForDebug(PayLog payLog, Object errorMsg) {
        payLog.debugOnly(errorMsg);
    }
}
