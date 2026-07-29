package cn.caijiajia.payment.client.feign.paygw.impl;

import cn.caijiajia.payment.client.feign.paygw.IBindCardPayGwClient;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardParamsRequest;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardParamsResponse;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardSignResultRequest;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardSignResultResponse;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardSupportBanksRequest;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardSupportBanksResponse;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0.0
 * @date 2021/11/4
 */
@Service
public class BindCardPayGwClientImpl implements IBindCardPayGwClient {

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Override
    public BindCardSupportBanksResponse getBindCardBankList(BindCardSupportBanksRequest bankListRequest) {
        Args.notNull(bankListRequest, "BindCardSupportBankListRequest");
        Args.notNull(bankListRequest.getThirdPartyChannel(), "BindCardSupportBankListRequest.thirdPartyChannel");
        Args.notNull(bankListRequest.getBizTypeEnumV2(), "BindCardSupportBankListRequest.bizTypeEnumV2");
        Args.notNull(bankListRequest.getThirdChannelForm(), "BindCardSupportBankListRequest.thirdChannelForm");
        return payGatewayAdaptor.sendMsg(
                bankListRequest.getThirdPartyChannel().name(),
                bankListRequest.getBizTypeEnumV2(),
                JSONObject.toJSONString(bankListRequest.getThirdChannelForm()),
                BindCardSupportBanksResponse.class);
    }

    @Override
    public BindCardParamsResponse getAppSignParams(BindCardParamsRequest bindCardParamsRequest) {
        Args.notNull(bindCardParamsRequest, "bindCardParamsRequest");
        Args.notNull(bindCardParamsRequest.getThirdPartyChannel(), "bindCardParamsRequest.thirdPartyChannel");
        Args.notNull(bindCardParamsRequest.getBizTypeEnumV2(), "bindCardParamsRequest.bizTypeEnumV2");
        Args.notNull(bindCardParamsRequest.getThirdChannelForm(), "bindCardParamsRequest.thirdChannelForm");
        return payGatewayAdaptor.sendMsg(
                bindCardParamsRequest.getThirdPartyChannel().name(),
                bindCardParamsRequest.getBizTypeEnumV2(),
                JSONObject.toJSONString(bindCardParamsRequest.getThirdChannelForm()),
                BindCardParamsResponse.class);
    }

    @Override
    public BindCardSignResultResponse getBindCardSignResult(BindCardSignResultRequest bindCardSignResultRequest) {
        Args.notNull(bindCardSignResultRequest, "bindCardSignResultRequest");
        Args.notNull(bindCardSignResultRequest.getThirdPartyChannel(), "bindCardSignResultRequest.thirdPartyChannel");
        Args.notNull(bindCardSignResultRequest.getBizTypeEnumV2(), "bindCardSignResultRequest.bizTypeEnumV2");
        Args.notNull(bindCardSignResultRequest.getThirdChannelForm(), "bindCardSignResultRequest.thirdChannelForm");
        return payGatewayAdaptor.sendMsg(
                bindCardSignResultRequest.getThirdPartyChannel().name(),
                bindCardSignResultRequest.getBizTypeEnumV2(),
                JSONObject.toJSONString(bindCardSignResultRequest.getThirdChannelForm()),
                BindCardSignResultResponse.class);
    }
}
