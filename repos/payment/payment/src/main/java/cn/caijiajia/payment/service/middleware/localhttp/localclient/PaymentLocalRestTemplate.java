package cn.caijiajia.payment.service.middleware.localhttp.localclient;

import cn.caijiajia.payment.service.middleware.localhttp.IPaymentLocalHttpClient;
import cn.caijiajia.payment.service.middleware.localhttp.service.HttpClientPathGather;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.IPayChannelGwApi;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.LogPayLoadHttp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/24
 */
@Slf4j
public class PaymentLocalRestTemplate implements IPaymentLocalHttpClient {

    private static final PayLog PAY_LOG = PayLog.of(log);
    private static final RestTemplate REST_TEMPLATE = new RestTemplate();

    @Autowired
    private HttpClientPathGather pathGather;

    @Override
    public String postFormGbk(IPayChannelGwApi gwApi, Map<String, String> params) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String postFormUtf8(IPayChannelGwApi gwApi, Map<String, String> params) {
        String url = pathGather.calcSpecifiedPath(gwApi);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        params.forEach(map::add);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
        ResponseEntity<String> resp = REST_TEMPLATE.postForEntity(url, request, String.class);
        PAY_LOG.info(LogPayLoadHttp.of("「restTempLate」doPostFormUtf8", url, JSON.toJSONString(map), resp.toString()));
        return resp.getBody();
    }

    @Override
    public String postXmlGbk(IPayChannelGwApi gwApi, String xmlContent) {
        String url = pathGather.calcSpecifiedPath(gwApi);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/xml; charset=gbk"));
        HttpEntity<String> request = new HttpEntity<>(xmlContent, headers);
        ResponseEntity<String> resp = REST_TEMPLATE.postForEntity(url, request, String.class);
        PAY_LOG.info(LogPayLoadHttp.of("「restTempLate」doPostXmlGbk", url, xmlContent, resp.toString()));
        return resp.getBody();
    }

    @Override
    public String postXmlUtf8(IPayChannelGwApi gwApi, String xmlContent) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String postJsonUtf8(IPayChannelGwApi gwApi, String jsonContent) {
        throw new UnsupportedOperationException();
    }
}
