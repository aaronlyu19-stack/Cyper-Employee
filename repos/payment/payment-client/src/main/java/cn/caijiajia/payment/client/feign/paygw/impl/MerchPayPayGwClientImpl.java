package cn.caijiajia.payment.client.feign.paygw.impl;

import cn.caijiajia.payment.client.feign.paygw.IMerchPayPayGwClient;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.paygw.*;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * merchpay 和 paygw 交互
 *
 * @date 2021-10-31 16:16
 */
@Slf4j
@Service
public class MerchPayPayGwClientImpl implements IMerchPayPayGwClient {

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Override
    public MerchPayPayGwResponse merchPay(MerchPayPayGwRequest merchPayPayGwRequest) {
        Args.notNull(merchPayPayGwRequest, "merchPayPayGwRequest");
        Args.notNull(merchPayPayGwRequest.getThirdPartyChannel(), "merchPayPayGwRequest.thirdPartyChannel");
        Args.notNull(merchPayPayGwRequest.getBizTypeEnumV2(), "merchPayPayGwRequest.bizTypeEnumV2");
        Args.notNull(merchPayPayGwRequest.getThirdChannelForm(), "merchPayPayGwRequest.thirdChannelForm");

        return payGatewayAdaptor.sendMsg(
                merchPayPayGwRequest.getThirdPartyChannel().name(),
                merchPayPayGwRequest.getBizTypeEnumV2(),
                JSONObject.toJSONString(merchPayPayGwRequest.getThirdChannelForm()),
                MerchPayPayGwResponse.class);
    }

    @Override
    public MerchPayQueryPayGwResponse merchPayQuery(MerchPayQueryPayGwRequest merchPayQueryPayGwRequest) {
        Args.notNull(merchPayQueryPayGwRequest, "merchPayQueryPayGwRequest");
        Args.notNull(merchPayQueryPayGwRequest.getThirdPartyChannel(), "merchPayQueryPayGwRequest.thirdPartyChannel");
        Args.notNull(merchPayQueryPayGwRequest.getBizTypeEnumV2(), "merchPayQueryPayGwRequest.bizTypeEnumV2");
        Args.notNull(merchPayQueryPayGwRequest.getThirdChannelForm(), "merchPayQueryPayGwRequest.thirdChannelForm");

        return payGatewayAdaptor.sendMsg(
                merchPayQueryPayGwRequest.getThirdPartyChannel().name(),
                merchPayQueryPayGwRequest.getBizTypeEnumV2(),
                JSONObject.toJSONString(merchPayQueryPayGwRequest.getThirdChannelForm()),
                MerchPayQueryPayGwResponse.class);
    }

    @Override
    public MerchPayPayGwResponse merchPayV2(MerchPayPayGwRequestV2 merchPayPayGwRequestV2) {
        Args.notNull(merchPayPayGwRequestV2, "merchPayPayGwRequest");
        Args.notBlank(merchPayPayGwRequestV2.getAppId(), "merchPayPayGwRequest.getAppId");
        Args.notBlank(merchPayPayGwRequestV2.getInterfaceId(), "merchPayPayGwRequest.getInterfaceId");
        Args.notNull(merchPayPayGwRequestV2.getThirdChannelForm(), "merchPayPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(merchPayPayGwRequestV2.getAppId())
                .interfaceId(merchPayPayGwRequestV2.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(merchPayPayGwRequestV2.getThirdChannelForm()))
                .build();
        MerchPayPayGwResponse merchPayPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, MerchPayPayGwResponse.class);

        if (Objects.isNull(merchPayPayGwResponse)) {
            merchPayPayGwResponse = new MerchPayPayGwResponse();
            merchPayPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        }
        return merchPayPayGwResponse;
    }

    @Override
    public MerchPayQueryPayGwResponse merchPayQueryV2(MerchPayQueryPayGwRequest merchPayQueryPayGwRequest) {
        Args.notNull(merchPayQueryPayGwRequest, "merchPayQueryPayGwRequest");
        Args.notBlank(merchPayQueryPayGwRequest.getAppId(), "merchPayQueryPayGwRequest.getAppId");
        Args.notBlank(merchPayQueryPayGwRequest.getInterfaceId(), "merchPayQueryPayGwRequest.getInterfaceId");
        Args.notNull(merchPayQueryPayGwRequest.getThirdChannelForm(), "merchPayQueryPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(merchPayQueryPayGwRequest.getAppId())
                .interfaceId(merchPayQueryPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(merchPayQueryPayGwRequest.getThirdChannelForm()))
                .build();
        MerchPayQueryPayGwResponse merchPayQueryPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, MerchPayQueryPayGwResponse.class);

        if (Objects.isNull(merchPayQueryPayGwResponse)) {
            merchPayQueryPayGwResponse = new MerchPayQueryPayGwResponse();
            merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        }
        return merchPayQueryPayGwResponse;
    }

    @Override
    public MerchPayQueryAccountBalanceGwResponse queryAccountBalance(MerchPayQueryAccountBalanceGwRequest merchPayQueryAccountBalanceGwRequest) {
        Args.notNull(merchPayQueryAccountBalanceGwRequest, "merchPayQueryAccountBalanceGwRequest");
        Args.notBlank(merchPayQueryAccountBalanceGwRequest.getAppId(), "merchPayQueryAccountBalanceGwRequest.getAppId");
        Args.notBlank(merchPayQueryAccountBalanceGwRequest.getInterfaceId(), "merchPayQueryAccountBalanceGwRequest.getInterfaceId");
        Args.notNull(merchPayQueryAccountBalanceGwRequest.getThirdChannelForm(), "merchPayQueryAccountBalanceGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(merchPayQueryAccountBalanceGwRequest.getAppId())
                .interfaceId(merchPayQueryAccountBalanceGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(merchPayQueryAccountBalanceGwRequest.getThirdChannelForm()))
                .build();
        MerchPayQueryAccountBalanceGwResponse merchPayQueryAccountBalanceGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, MerchPayQueryAccountBalanceGwResponse.class);

        if (Objects.isNull(merchPayQueryAccountBalanceGwResponse)) {
            merchPayQueryAccountBalanceGwResponse = new MerchPayQueryAccountBalanceGwResponse();
            merchPayQueryAccountBalanceGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        }
        return merchPayQueryAccountBalanceGwResponse;
    }

    @Override
    public OpenAccountGwResponse openAccount(OpenAccountGwRequest openAccountGwRequest) {
        Args.notNull(openAccountGwRequest, "openAccountGwRequest");
        Args.notBlank(openAccountGwRequest.getAppId(), "openAccountGwRequest.getAppId");
        Args.notBlank(openAccountGwRequest.getInterfaceId(), "openAccountGwRequest.getInterfaceId");
        Args.notNull(openAccountGwRequest.getThirdChannelForm(), "openAccountGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(openAccountGwRequest.getAppId())
                .interfaceId(openAccountGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(openAccountGwRequest.getThirdChannelForm()))
                .build();

        OpenAccountGwResponse openAccountGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, OpenAccountGwResponse.class);

        if (Objects.isNull(openAccountGwResponse)) {
            openAccountGwResponse = new OpenAccountGwResponse();
            openAccountGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        }
        return openAccountGwResponse;
    }

    @Override
    public GetContractInfoGwResponse getContractInfo(GetContractInfoGwRequest getContractInfoGwRequest) {
        Args.notNull(getContractInfoGwRequest, "getContractInfoGwRequest");
        Args.notBlank(getContractInfoGwRequest.getAppId(), "getContractInfoGwRequest.getAppId");
        Args.notBlank(getContractInfoGwRequest.getInterfaceId(), "getContractInfoGwRequest.getInterfaceId");
        Args.notNull(getContractInfoGwRequest.getThirdChannelForm(), "getContractInfoGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(getContractInfoGwRequest.getAppId())
                .interfaceId(getContractInfoGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(getContractInfoGwRequest.getThirdChannelForm()))
                .build();

        GetContractInfoGwResponse getContractInfoGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, GetContractInfoGwResponse.class);

        if (Objects.isNull(getContractInfoGwResponse)) {
            getContractInfoGwResponse = new GetContractInfoGwResponse();
            getContractInfoGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        }
        return getContractInfoGwResponse;
    }

}
