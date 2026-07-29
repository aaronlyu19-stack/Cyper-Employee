package cn.caijiajia.payment.innercommon.httpclientadapter;

import cn.caijiajia.payment.innercommon.httpclientadapter.jobpath.JobPayChannelPathUtils;
import cn.caijiajia.payment.innercommon.httpclientadapter.path.PayChannelPathUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-08-15
 */
@Component
public class PayChannelHttpClient {

    @Autowired
    private PaymentHttpClientAdapter paymentHttpClientAdapter;

    private IPayGwLiteClient payGwLiteClient;

    public void bindIPayGwLiteClient(IPayGwLiteClient payGwLiteClient) {
        this.payGwLiteClient = payGwLiteClient;
    }

    public String chinaPayDoPostForm(Map<String, String> params) {
        return payGwLiteClient.doPostChinaPayForm(PayChannelPathUtils.chinaCardValidate(), params);
    }

    public String allInPayDoPostXmlGbk(String payGwApi, String xmlContent) {
        if (payGwLiteClient == null) {
            return doPostXmlGbk(JobPayChannelPathUtils.allInPayUserPayRecon(), xmlContent);
        }
        return payGwLiteClient.doPostAllInPayXmlGbk(payGwApi, xmlContent);
    }

    public String jdPayDoPostForm(String payGwApi, Map<String, String> params) {
        return payGwLiteClient.doPostJdPayForm(payGwApi, params);
    }

    public String fuiouPayDoGetFormUtf8(String payGwApi, Map<String, String> params) {
        return payGwLiteClient.doPostFuiouPayForm(payGwApi, params);
    }

    public String doPostFormGbk(String url, Map<String, String> params) {
        return paymentHttpClientAdapter.doPostFormGbk(url, params);
    }

    public String doPostFormUtf8(String url, Map<String, String> params) {
        return paymentHttpClientAdapter.doPostFormUtf8(url, params);
    }

    public String doPostXmlGbk(String url, String xmlContent) {
        return paymentHttpClientAdapter.doPostXmlGbk(url, xmlContent);
    }

    public String doPostXmlUtf8(String url, String xmlContent) {
        return paymentHttpClientAdapter.doPostXmlUtf8(url, xmlContent);
    }
}
