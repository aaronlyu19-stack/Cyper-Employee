package cn.caijiajia.payment.client.feign.paygw.impl;

import cn.caijiajia.payment.client.feign.paygw.ICardBinGateWayClient;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.paygw.CardBinGateWayReq;
import cn.caijiajia.payment.client.wrapper.paygw.CardBinGateWayResp;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 验卡类业务 和 paygw 的交互
 *
 * @date 2021-09-24
 */
@Slf4j
@Service
public class CardBinGateWayClientImpl implements ICardBinGateWayClient {


    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Override
    public CardBinGateWayResp queryCardBin(CardBinGateWayReq cardBinGateWayReq) {
        Args.notNull(cardBinGateWayReq, "cardBinQueryGateWayRequest");
        Args.notNull(cardBinGateWayReq.getThirdPartyChannel(), "cardBinQueryGateWayRequest.thirdPartyChannel");
        Args.notNull(cardBinGateWayReq.getBizTypeEnumV2(), "cardBinQueryGateWayRequest.bizTypeEnumV2");
        Args.notNull(cardBinGateWayReq.getThirdChannelForm(), "cardBinQueryGateWayRequest.thirdChannelForm");
        return payGatewayAdaptor.sendMsg(
                cardBinGateWayReq.getThirdPartyChannel().name(),
                cardBinGateWayReq.getBizTypeEnumV2(),
                JSONObject.toJSONString(cardBinGateWayReq.getThirdChannelForm()),
                CardBinGateWayResp.class);
    }
}
