package cn.caijiajia.payment.service.middleware.paygw.impl;

import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageResponseHead;
import cn.caijiajia.fundgwfeign.send.service.TransmissionSendService;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.common.paygw.FundGwSendReq;
import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.AllInChinaPayPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.AllInPayPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.BaiduDxmPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.BaoFooPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.ChinaPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.CmbcPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.FuiouPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.JdPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.LianLianPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.NowPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.PingAnYqbGwApi;
import cn.caijiajia.payment.service.function.util.RpcBuilder;
import cn.caijiajia.payment.service.middleware.paygw.util.PayGwFunctions;
import cn.caijiajia.payment.service.middleware.paygw.util.ReqBuilder;
import cn.caijiajia.payment.util.LogPayLoadHttp;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/3
 */
@Slf4j
@Component
public class PaymentPayGwClientImpl implements IPayGwClient {

    @Autowired
    private TransmissionSendService transmissionSendService;

    @Autowired
    private PayGwFunctions payGwFunctions;

    @Autowired
    private PayPropertyValidator validator;

    /**
     * form
     */
    @Override
    public String doPostNowPayForm(NowPayGwApi api, Map<String, String> req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReqOfForm(api, req));
    }

    @Override
    public String doPostJdPayForm(JdPayGwApi api, Map<String, String> req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReqOfForm(api, req));
    }

    @Override
    public String doPostFuiouPayForm(FuiouPayGwApi api, Map<String, String> req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReqOfForm(api, req));
    }

    @Override
    public String doPostChinaPayForm(ChinaPayGwApi api, Map<String, String> req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReqOfForm(api, req));
    }

    @Override
    public String doPostBaoFooPayForm(BaoFooPayGwApi api, Map<String, String> req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReqOfForm(api, req));
    }

    @Override
    public String doPostAllInChinaPayForm(AllInChinaPayPayGwApi api, Map<String, String> req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReqOfForm(api, req));
    }

    @Override
    public String doPostPingAnYqbForm(Map<String, String> req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReqOfForm(PingAnYqbGwApi.PING_AN_YQB_IAPS, req));
    }

    @Override
    public String doPostBaiduDxmPayFormGbk(BaiduDxmPayGwApi api, Map<String, String> req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReqOfForm(api, req));
    }

    /**
     * json
     */
    @Override
    public String doPostPingAnYqbJson(String req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReq(PingAnYqbGwApi.PING_AN_YQB_CAPS, req));
    }

    @Override
    public String doPostLianLianPayJson(LianLianPayGwApi api, String req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReq(api, req));
    }

    /**
     * xml
     */
    @Override
    public String doPostAllInPayXmlGbk(AllInPayPayGwApi api, String req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReq(api, req));
    }

    @Override
    public String doPostCmbcPayXml(CmbcPayGwApi api, String req) {
        return fundGwSend(ReqBuilder.assembleFundGwSendReq(api, req));
    }

    @Override
    public String fundGwSend(FundGwSendReq req) {
        validator.validate(req);
        GateWayMessageRequest request = RpcBuilder.safetyBuildGateWayMessageRequest(req);
        GateWayMessageResponse response = transmissionSendService.send(request);
        MessageResponseHead responseHead = response.getHead();
        if (!responseHead.isSuccess()) {
            payGwFunctions.printLog(req, request, response, responseHead);
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.RPC_FUND_GW_RESPONSE_ERROR, JSON.toJSONString(LogPayLoadHttp.of(req.getApiDesc(), request, response)));
        }
        return response.getMessageBody();
    }

}
