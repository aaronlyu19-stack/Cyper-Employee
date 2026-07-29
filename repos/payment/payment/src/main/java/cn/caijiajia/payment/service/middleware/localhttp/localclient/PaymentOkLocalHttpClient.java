package cn.caijiajia.payment.service.middleware.localhttp.localclient;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.middleware.localhttp.IPaymentLocalHttpClient;
import cn.caijiajia.payment.service.middleware.localhttp.service.HttpClientPathGather;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.IPayChannelGwApi;
import cn.caijiajia.payment.util.PayExceptionUtils;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.Charset;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/9
 */
public class PaymentOkLocalHttpClient implements IPaymentLocalHttpClient {

    private static final Charset CHARSET_GBK = Charset.forName("GBK");
    private static final MediaType MEDIA_TYPE_JSON = MediaType.get(org.springframework.http.MediaType.APPLICATION_JSON_UTF8_VALUE);
    private static final OkHttpClient CLIENT = new OkHttpClient();

    @Autowired
    private HttpClientPathGather pathGather;

    @Override
    public String postXmlGbk(IPayChannelGwApi gwApi, String xmlStr) {
        RequestBody body = RequestBody.create(MediaType.parse("application/xml; charset=gbk"), xmlStr);
        return doPost(pathGather.calcSpecifiedPath(gwApi), body);
    }

    @Override
    public String postXmlUtf8(IPayChannelGwApi gwApi, String xmlStr) {
        RequestBody body = RequestBody.create(MediaType.parse("application/xml; charset=utf-8"), xmlStr);
        return doPost(pathGather.calcSpecifiedPath(gwApi), body);
    }

    @Override
    public String postJsonUtf8(IPayChannelGwApi gwApi, String jsonContent) {
        RequestBody body = RequestBody.create(MEDIA_TYPE_JSON, jsonContent);
        return doPost(pathGather.calcSpecifiedPath(gwApi), body);
    }

    @Override
    public String postFormGbk(IPayChannelGwApi gwApi, Map<String, String> params) {
        return doPost(pathGather.calcSpecifiedPath(gwApi), buildFormBody(params, CHARSET_GBK));
    }

    @Override
    public String postFormUtf8(IPayChannelGwApi gwApi, Map<String, String> params) {
        return doPost(pathGather.calcSpecifiedPath(gwApi), buildFormBody(params, null));
    }

    private FormBody buildFormBody(Map<String, String> form, Charset charset) {
        FormBody.Builder builder = new FormBody.Builder(charset);
        form.forEach(builder::add);
        return builder.build();
    }

    private String doPost(String url, RequestBody body) {
        Request requestOk = new Request.Builder()
            .url(url)
            .post(body)
            .build();

        Response response;
        try {
            response = CLIENT.newCall(requestOk).execute();
            ResponseBody responseBody = response.body();
            return responseBody.string();
        } catch (Exception e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.OK_HTTP_REQUEST_ERROR, url);
        }
    }
}
