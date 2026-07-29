package cn.caijiajia.payment.service.middleware.paygw.util;

import cn.caijiajia.payment.domain.bo.common.paygw.FundGwSendReq;
import cn.caijiajia.payment.common.constant.PayGwAppId;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.IPayChannelGwApi;
import com.alibaba.fastjson.JSON;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/9
 */
public class ReqBuilder {

    private ReqBuilder() {
    }

    public static FundGwSendReq assembleFundGwSendReqOfForm(IPayChannelGwApi api, Map<String, String> req) {
        return assembleFundGwSendReq(api, JSON.toJSONString(req));
    }

    public static FundGwSendReq assembleFundGwSendReq(IPayChannelGwApi api, String req) {
        return FundGwSendReq.builder()
            .remoteApp(api.getPayGwAppId().getAppId())
            .remoteApi(api.getPayGwApi())
            .messageBody(req)
            .apiDesc(buildApiDesc(api))
            .build();
    }

    private static String buildApiDesc(IPayChannelGwApi api) {
        PayGwAppId payGwAppId = api.getPayGwAppId();
        String payGwApi = api.getPayGwApi();
        String apiDesc = api.getApiDesc();
        return payGwApi + " : " + payGwAppId.getAppName() + "-" + apiDesc;
    }
}
