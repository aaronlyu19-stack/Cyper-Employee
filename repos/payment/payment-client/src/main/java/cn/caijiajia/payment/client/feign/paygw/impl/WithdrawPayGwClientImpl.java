package cn.caijiajia.payment.client.feign.paygw.impl;

import cn.caijiajia.payment.client.feign.paygw.IWithdrawPayGwClient;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.paygw.BaseGateWayRequest;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawApplyPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawApplyPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawQueryPayGwResponse;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 提现
 */
@Slf4j
@Service
public class WithdrawPayGwClientImpl implements IWithdrawPayGwClient {

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Override
    public WithdrawApplyPayGwResponse withdrawApply(WithdrawApplyPayGwRequest withdrawApplyPayGwRequest) {
        Args.notNull(withdrawApplyPayGwRequest, "withdrawApplyPayGwRequest");
        Args.notBlank(withdrawApplyPayGwRequest.getAppId(), "withdrawApplyPayGwRequest.getAppId");
        Args.notBlank(withdrawApplyPayGwRequest.getInterfaceId(), "withdrawApplyPayGwRequest.getInterfaceId");
        Args.notNull(withdrawApplyPayGwRequest.getThirdChannelForm(), "withdrawApplyPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(withdrawApplyPayGwRequest.getAppId())
                .interfaceId(withdrawApplyPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(withdrawApplyPayGwRequest.getThirdChannelForm()))
                .build();

        WithdrawApplyPayGwResponse withdrawApplyPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, WithdrawApplyPayGwResponse.class);

        if (Objects.isNull(withdrawApplyPayGwResponse)) {
            withdrawApplyPayGwResponse = new WithdrawApplyPayGwResponse();
            withdrawApplyPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        }
        return withdrawApplyPayGwResponse;
    }

    @Override
    public WithdrawQueryPayGwResponse withdrawQuery(WithdrawQueryPayGwRequest withdrawQueryPayGwRequest) {
        Args.notNull(withdrawQueryPayGwRequest, "withdrawQueryPayGwRequest");
        Args.notBlank(withdrawQueryPayGwRequest.getAppId(), "withdrawQueryPayGwRequest.getAppId");
        Args.notBlank(withdrawQueryPayGwRequest.getInterfaceId(), "withdrawQueryPayGwRequest.getInterfaceId");
        Args.notNull(withdrawQueryPayGwRequest.getThirdChannelForm(), "withdrawQueryPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(withdrawQueryPayGwRequest.getAppId())
                .interfaceId(withdrawQueryPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(withdrawQueryPayGwRequest.getThirdChannelForm()))
                .build();

        WithdrawQueryPayGwResponse withdrawQueryPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, WithdrawQueryPayGwResponse.class);

        if (Objects.isNull(withdrawQueryPayGwResponse)) {
            withdrawQueryPayGwResponse = new WithdrawQueryPayGwResponse();
            withdrawQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        }
        return withdrawQueryPayGwResponse;
    }
}
