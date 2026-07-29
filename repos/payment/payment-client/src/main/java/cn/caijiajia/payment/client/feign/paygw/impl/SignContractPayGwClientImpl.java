package cn.caijiajia.payment.client.feign.paygw.impl;

import cn.caijiajia.payment.client.feign.paygw.ISignContractPayGwClient;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.paygw.BaseGateWayRequest;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractResultQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractResultQueryPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractFindPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractFindPayGwResponse;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SignContractPayGwClientImpl implements ISignContractPayGwClient {

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Override
    public SignContractResultQueryPayGwResponse resultQuery(SignContractResultQueryPayGwRequest signContractResultQueryPayGwRequest) {
        Args.notNull(signContractResultQueryPayGwRequest, "signContractResultQueryPayGwRequest");
        Args.notBlank(signContractResultQueryPayGwRequest.getAppId(), "signContractResultQueryPayGwRequest.getAppId");
        Args.notBlank(signContractResultQueryPayGwRequest.getInterfaceId(), "signContractResultQueryPayGwRequest.getInterfaceId");
        Args.notNull(signContractResultQueryPayGwRequest.getThirdChannelForm(), "signContractResultQueryPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(signContractResultQueryPayGwRequest.getAppId())
                .interfaceId(signContractResultQueryPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(signContractResultQueryPayGwRequest.getThirdChannelForm()))
                .build();
        return payGatewayAdaptor.sendMsgV2(baseGateWayRequest, SignContractResultQueryPayGwResponse.class);
    }

    @Override
    public SignContractFindPayGwResponse find(SignContractFindPayGwRequest signContractSyncPayGwRequest) {
        Args.notNull(signContractSyncPayGwRequest, "signContractSyncPayGwRequest");
        Args.notBlank(signContractSyncPayGwRequest.getAppId(), "signContractSyncPayGwRequest.getAppId");
        Args.notBlank(signContractSyncPayGwRequest.getInterfaceId(), "signContractSyncPayGwRequest.getInterfaceId");
        Args.notNull(signContractSyncPayGwRequest.getThirdChannelForm(), "signContractSyncPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(signContractSyncPayGwRequest.getAppId())
                .interfaceId(signContractSyncPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(signContractSyncPayGwRequest.getThirdChannelForm()))
                .build();
        return payGatewayAdaptor.sendMsgV2(baseGateWayRequest, SignContractFindPayGwResponse.class);
    }
}
