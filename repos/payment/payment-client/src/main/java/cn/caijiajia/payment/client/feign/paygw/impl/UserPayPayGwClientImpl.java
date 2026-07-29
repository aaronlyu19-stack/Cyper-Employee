package cn.caijiajia.payment.client.feign.paygw.impl;

import cn.caijiajia.payment.client.feign.paygw.IUserPayPayGwClient;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.paygw.*;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayCloseTradeRequest;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * user pay 和 网关 交互
 *
 * @date 2021-09-17 20:45
 */
@Slf4j
@Service
public class UserPayPayGwClientImpl implements IUserPayPayGwClient {

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Override
    public PreUserPayPayGwResponse preUserPay(PreUserPayPayGwRequest preUserPayGateWayRequest) {
        Args.notNull(preUserPayGateWayRequest, "preUserPayGateWayRequest");
        Args.notBlank(preUserPayGateWayRequest.getAppId(), "preUserPayGateWayRequest.getAppId");
        Args.notBlank(preUserPayGateWayRequest.getInterfaceId(), "preUserPayGateWayRequest.getInterfaceId");
        Args.notNull(preUserPayGateWayRequest.getThirdChannelForm(), "preUserPayGateWayRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(preUserPayGateWayRequest.getAppId())
                .interfaceId(preUserPayGateWayRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(preUserPayGateWayRequest.getThirdChannelForm()))
                .build();
        PreUserPayPayGwResponse preUserPayPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, PreUserPayPayGwResponse.class);

        return preUserPayPayGwResponse;
    }

    @Override
    public UserPayPayGwResponse userPay(UserPayPayGwRequest userPayRequest) {
        Args.notNull(userPayRequest, "userPayRequest");
        Args.notBlank(userPayRequest.getAppId(), "userPayRequest.getAppId");
        Args.notBlank(userPayRequest.getInterfaceId(), "userPayRequest.getInterfaceId");
        Args.notNull(userPayRequest.getThirdChannelForm(), "userPayRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(userPayRequest.getAppId())
                .interfaceId(userPayRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(userPayRequest.getThirdChannelForm()))
                .build();
        UserPayPayGwResponse userPayPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, UserPayPayGwResponse.class);

        if (Objects.isNull(userPayPayGwResponse)) {
            userPayPayGwResponse = new UserPayPayGwResponse();
            userPayPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        }
        return userPayPayGwResponse;
    }

    @Override
    public UserPayQueryPayGwResponse userPayQuery(UserPayQueryPayGwRequest userPayQueryRequest) {
        Args.notNull(userPayQueryRequest, "userPayQueryRequest");
        Args.notNull(userPayQueryRequest.getThirdPartyChannel(), "userPayQueryRequest.thirdPartyChannel");
        Args.notNull(userPayQueryRequest.getBizTypeEnumV2(), "userPayQueryRequest.bizTypeEnumV2");
        Args.notNull(userPayQueryRequest.getThirdChannelForm(), "userPayQueryRequest.thirdChannelForm");

        return payGatewayAdaptor.sendMsg(
                userPayQueryRequest.getThirdPartyChannel().name(),
                userPayQueryRequest.getBizTypeEnumV2(),
                JSONObject.toJSONString(userPayQueryRequest.getThirdChannelForm()),
                UserPayQueryPayGwResponse.class);
    }

    @Override
    public UserPayResultQueryPayGwResponse userPayQueryV2(UserPayResultQueryPayGwRequest userPayResultQueryPayGwRequest) {
        Args.notNull(userPayResultQueryPayGwRequest, "userPayResultQueryPayGwRequest");
        Args.notBlank(userPayResultQueryPayGwRequest.getAppId(), "userPayResultQueryPayGwRequest.getAppId");
        Args.notBlank(userPayResultQueryPayGwRequest.getInterfaceId(), "userPayResultQueryPayGwRequest.getInterfaceId");
        Args.notNull(userPayResultQueryPayGwRequest.getThirdChannelForm(), "userPayResultQueryPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(userPayResultQueryPayGwRequest.getAppId())
                .interfaceId(userPayResultQueryPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(userPayResultQueryPayGwRequest.getThirdChannelForm()))
                .build();
        return payGatewayAdaptor.sendMsgV2(baseGateWayRequest, UserPayResultQueryPayGwResponse.class);
    }

    @Override
    public UserPayCloseTradeResponse userPayClose(UserPayCloseTradeRequest userPayCloseTradeRequest) {
        Args.notNull(userPayCloseTradeRequest, "userPayCloseTradeRequest");
        Args.notNull(userPayCloseTradeRequest.getThirdPartyChannel(), "thirdPartyChannel");
        Args.notNull(userPayCloseTradeRequest.getBizTypeEnumV2(), "bizTypeEnumV2");
        Args.notNull(userPayCloseTradeRequest.getThirdChannelForm(), "thirdChannelForm");

        return payGatewayAdaptor.sendMsg(
                userPayCloseTradeRequest.getThirdPartyChannel().name(),
                userPayCloseTradeRequest.getBizTypeEnumV2(),
                JSONObject.toJSONString(userPayCloseTradeRequest.getThirdChannelForm()),
                UserPayCloseTradeResponse.class);
    }

    @Override
    public UserPayLedgerAccountPayGwResponse ledgerAccount(UserPayLedgerAccountPayGwRequest userPayLedgerAccountPayGwRequest) {
        Args.notNull(userPayLedgerAccountPayGwRequest, "userPayLedgerAccountPayGwRequest");
        Args.notBlank(userPayLedgerAccountPayGwRequest.getAppId(), "appId");
        Args.notBlank(userPayLedgerAccountPayGwRequest.getInterfaceId(), "interfaceId");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(userPayLedgerAccountPayGwRequest.getAppId())
                .interfaceId(userPayLedgerAccountPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(userPayLedgerAccountPayGwRequest.getThirdChannelForm()))
                .build();

        UserPayLedgerAccountPayGwResponse userPayLedgerAccountPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, UserPayLedgerAccountPayGwResponse.class);

        if (Objects.isNull(userPayLedgerAccountPayGwResponse)) {
            return UserPayLedgerAccountPayGwResponse.buildResponseIsNull();
        }
        return userPayLedgerAccountPayGwResponse;
    }

    @Override
    public UserPayLedgerAccountResultQueryPayGwResponse ledgerAccountResultQuery(UserPayLedgerAccountResultQueryPayGwRequest userPayLedgerAccountResultQueryPayGwRequest) {
        Args.notNull(userPayLedgerAccountResultQueryPayGwRequest, "userPayLedgerAccountResultQueryPayGwRequest");
        Args.notBlank(userPayLedgerAccountResultQueryPayGwRequest.getAppId(), "appId");
        Args.notBlank(userPayLedgerAccountResultQueryPayGwRequest.getInterfaceId(), "interfaceId");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(userPayLedgerAccountResultQueryPayGwRequest.getAppId())
                .interfaceId(userPayLedgerAccountResultQueryPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(userPayLedgerAccountResultQueryPayGwRequest.getThirdChannelForm()))
                .build();

        UserPayLedgerAccountResultQueryPayGwResponse userPayLedgerAccountResultQueryPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, UserPayLedgerAccountResultQueryPayGwResponse.class);

        if (Objects.isNull(userPayLedgerAccountResultQueryPayGwResponse)) {
            return UserPayLedgerAccountResultQueryPayGwResponse.buildResponseIsNull();
        }
        return userPayLedgerAccountResultQueryPayGwResponse;
    }
}
