package cn.caijiajia.payment.service.middleware.paygw.service;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.innercommon.httpclientadapter.IPayGwLiteClient;
import cn.caijiajia.payment.innercommon.httpclientadapter.PayChannelHttpClient;
import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.AllInPayPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.ChinaPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.FuiouPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.JdPayGwApi;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.google.common.base.Enums;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/16
 */
@Component
public class PayChannelLiteAdapter implements IPayGwLiteClient, InitializingBean {

    @Autowired
    private IPayGwClient payGwClient;

    @Autowired
    private PayChannelHttpClient payChannelHttpClient;

    @Override
    public String doPostAllInPayXmlGbk(String payGwApi, String req) {
        return payGwClient.doPostAllInPayXmlGbk(convert(AllInPayPayGwApi.class, payGwApi), req);
    }

    @Override
    public String doPostFuiouPayForm(String payGwApi, Map<String, String> req) {
        return payGwClient.doPostFuiouPayForm(convert(FuiouPayGwApi.class, payGwApi), req);
    }

    @Override
    public String doPostJdPayForm(String payGwApi, Map<String, String> req) {
        return payGwClient.doPostJdPayForm(convert(JdPayGwApi.class, payGwApi), req);
    }

    @Override
    public String doPostChinaPayForm(String payGwApi, Map<String, String> req) {
        return payGwClient.doPostChinaPayForm(convert(ChinaPayGwApi.class, payGwApi), req);
    }

    private <T extends Enum<T>> T convert(Class<T> clz, String payGwApi) {
        return Enums.getIfPresent(clz, payGwApi)
                .toJavaUtil()
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.PAY_GW_API_CAST_ERROR, payGwApi));
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        payChannelHttpClient.bindIPayGwLiteClient(this);
    }
}