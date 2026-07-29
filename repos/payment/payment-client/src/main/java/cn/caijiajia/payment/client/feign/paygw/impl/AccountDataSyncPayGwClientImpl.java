package cn.caijiajia.payment.client.feign.paygw.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import java.util.Objects;
import org.apache.http.util.Args;

import cn.caijiajia.payment.client.feign.paygw.IAccountDataSyncPayGwClient;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.paygw.BaseGateWayRequest;
import cn.caijiajia.payment.client.wrapper.paygw.ElectronicBillDownloadRequest;
import cn.caijiajia.payment.client.wrapper.paygw.ElectronicBillDownloadResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountElectronicBillInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountElectronicBillInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountTransInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountTransInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.RefreshElectronicBillUrlPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.RefreshElectronicBillUrlPayGwResponse;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;

@Service
public class AccountDataSyncPayGwClientImpl implements IAccountDataSyncPayGwClient {

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Override
    public QueryAccountTransInfoPayGwResponse queryAccountTransInfo(QueryAccountTransInfoPayGwRequest queryAccountTransInfoPayGwRequest) {
        Args.notNull(queryAccountTransInfoPayGwRequest, "queryAccountTransInfoPayGwRequest");
        Args.notBlank(queryAccountTransInfoPayGwRequest.getAppId(), "queryAccountTransInfoPayGwRequest.getAppId");
        Args.notBlank(queryAccountTransInfoPayGwRequest.getInterfaceId(), "queryAccountTransInfoPayGwRequest.getInterfaceId");
        Args.notNull(queryAccountTransInfoPayGwRequest.getThirdChannelForm(), "queryAccountTransInfoPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(queryAccountTransInfoPayGwRequest.getAppId())
                .interfaceId(queryAccountTransInfoPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(queryAccountTransInfoPayGwRequest.getThirdChannelForm()))
                .build();
        QueryAccountTransInfoPayGwResponse queryAccountTransInfoPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, QueryAccountTransInfoPayGwResponse.class);

        if (Objects.isNull(queryAccountTransInfoPayGwResponse)) {
            queryAccountTransInfoPayGwResponse = new QueryAccountTransInfoPayGwResponse();
            queryAccountTransInfoPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        }
        return queryAccountTransInfoPayGwResponse;
    }

    @Override
    public QueryAccountElectronicBillInfoPayGwResponse queryElectronicBillInfo(QueryAccountElectronicBillInfoPayGwRequest queryAccountElectronicBillInfoPayGwRequest) {
        Args.notNull(queryAccountElectronicBillInfoPayGwRequest, "queryAccountElectronicBillInfoPayGwRequest");
        Args.notBlank(queryAccountElectronicBillInfoPayGwRequest.getAppId(), "queryAccountElectronicBillInfoPayGwRequest.getAppId");
        Args.notBlank(queryAccountElectronicBillInfoPayGwRequest.getInterfaceId(), "queryAccountElectronicBillInfoPayGwRequest.getInterfaceId");
        Args.notNull(queryAccountElectronicBillInfoPayGwRequest.getThirdChannelForm(), "queryAccountElectronicBillInfoPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(queryAccountElectronicBillInfoPayGwRequest.getAppId())
                .interfaceId(queryAccountElectronicBillInfoPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(queryAccountElectronicBillInfoPayGwRequest.getThirdChannelForm()))
                .build();
        QueryAccountElectronicBillInfoPayGwResponse queryAccountElectronicBillInfoPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, QueryAccountElectronicBillInfoPayGwResponse.class);

        if (Objects.isNull(queryAccountElectronicBillInfoPayGwResponse)) {
            queryAccountElectronicBillInfoPayGwResponse = new QueryAccountElectronicBillInfoPayGwResponse();
            queryAccountElectronicBillInfoPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        }
        return queryAccountElectronicBillInfoPayGwResponse;
    }

    @Override
    public ElectronicBillDownloadResponse downloadElectronicBill(ElectronicBillDownloadRequest req) {
        Args.notBlank(req.getAppId(), "ElectronicBillDownloadRequest.getAppId");
        Args.notBlank(req.getInterfaceId(), "ElectronicBillDownloadRequest.getInterfaceId");
        Args.notNull(req.getGwParam(), "ElectronicBillDownloadRequest.getGwParam");

        BaseGateWayRequest gwReq = BaseGateWayRequest.builder()
                .appId(req.getAppId())
                .interfaceId(req.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(req.getGwParam()))
                .build();
        return payGatewayAdaptor.sendMsgV2(gwReq, ElectronicBillDownloadResponse.class);
    }

    @Override
    public RefreshElectronicBillUrlPayGwResponse refreshElectronicBillUrl(RefreshElectronicBillUrlPayGwRequest req) {
        BaseGateWayRequest gwReq = BaseGateWayRequest.builder()
                .appId(req.getAppId())
                .interfaceId(req.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(req))
                .build();
        return payGatewayAdaptor.sendMsgV2(gwReq, RefreshElectronicBillUrlPayGwResponse.class);
    }

    @Override
    public QueryAccountBalanceInfoPayGwResponse queryBalanceInfo(QueryAccountBalanceInfoPayGwRequest queryAccountBalanceInfoPayGwRequest) {
        Args.notNull(queryAccountBalanceInfoPayGwRequest, "queryAccountBalanceInfoPayGwRequest");
        Args.notBlank(queryAccountBalanceInfoPayGwRequest.getAppId(), "queryAccountBalanceInfoPayGwRequest.getAppId");
        Args.notBlank(queryAccountBalanceInfoPayGwRequest.getInterfaceId(), "queryAccountBalanceInfoPayGwRequest.getInterfaceId");
        Args.notNull(queryAccountBalanceInfoPayGwRequest.getThirdChannelForm(), "queryAccountBalanceInfoPayGwRequest.getThirdChannelForm");

        BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                .appId(queryAccountBalanceInfoPayGwRequest.getAppId())
                .interfaceId(queryAccountBalanceInfoPayGwRequest.getInterfaceId())
                .reqJsonStr(JSONObject.toJSONString(queryAccountBalanceInfoPayGwRequest.getThirdChannelForm()))
                .build();
        QueryAccountBalanceInfoPayGwResponse queryAccountBalanceInfoPayGwResponse = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, QueryAccountBalanceInfoPayGwResponse.class);

        if (Objects.isNull(queryAccountBalanceInfoPayGwResponse)) {
            queryAccountBalanceInfoPayGwResponse = new QueryAccountBalanceInfoPayGwResponse();
            queryAccountBalanceInfoPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        }
        return queryAccountBalanceInfoPayGwResponse;
    }
}
