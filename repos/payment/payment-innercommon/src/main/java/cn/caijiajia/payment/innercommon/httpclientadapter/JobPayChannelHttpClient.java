package cn.caijiajia.payment.innercommon.httpclientadapter;

import cn.caijiajia.payment.innercommon.httpclientadapter.jobpath.JobPayChannelPathUtils;
import cn.caijiajia.payment.innercommon.httpclientadapter.path.PayChannelPathUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

import static cn.caijiajia.payment.innercommon.util.LitePathUtils.urlJoint;

/**
 * @author liMingLiang
 * @date 2019-08-15
 */
@Component
public class JobPayChannelHttpClient {

    @Autowired
    private PaymentHttpClientAdapter paymentHttpClientAdapter;

    @Value("${payment_egress_domain}")
    private String egressDomain;

    public String cmbcPayDoPostXml(String xmlContent) {
        return doPostXmlUtf8(PayChannelPathUtils.cmbcPay(), xmlContent);
    }

    public String wechatPayDoPostXml(String xmlContent) {
        return doPostXmlUtf8(JobPayChannelPathUtils.wechatPayRecon(), xmlContent);
    }

    public String baofooReconDoPostFormUtf8(Map<String, String> params) {
        return doPostFormUtf8(JobPayChannelPathUtils.baoFooPayRecon(), params);
    }

    public String jdPayReconUrlAbsolute() {
        return urlJoint(egressDomain, JobPayChannelPathUtils.jdPayRecon());
    }

    private String doPostFormGbk(String url, Map<String, String> params) {
        return paymentHttpClientAdapter.doPostFormGbk(url, params);
    }

    private String doPostFormUtf8(String url, Map<String, String> params) {
        return paymentHttpClientAdapter.doPostFormUtf8(url, params);
    }

    private String doPostXmlGbk(String url, String xmlContent) {
        return paymentHttpClientAdapter.doPostXmlGbk(url, xmlContent);
    }

    private String doPostXmlUtf8(String url, String xmlContent) {
        return paymentHttpClientAdapter.doPostXmlUtf8(url, xmlContent);
    }
}
