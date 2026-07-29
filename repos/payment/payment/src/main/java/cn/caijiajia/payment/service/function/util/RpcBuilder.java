package cn.caijiajia.payment.service.function.util;

import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.bo.MessageRequestHead;
import cn.caijiajia.payment.domain.bo.common.paygw.FundGwSendReq;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019-05-21
 */
@Slf4j
public class RpcBuilder {

    private static final String FUND_GW_SYSTEM_ID = "payment";
    private static final String FUND_GW_GATEWAY_ID = "paygw";

    private RpcBuilder() {
    }

    public static GateWayMessageRequest safetyBuildGateWayMessageRequest(FundGwSendReq req) {
        String requestMsgId = req.getRequestMsgId();
        if (StringUtils.isBlank(requestMsgId)) {
            requestMsgId = IDUtils.genUUID();
        }
        MessageRequestHead head = MessageRequestHead.builder()
                .msgDirect(0)
                .sendSystem(FUND_GW_SYSTEM_ID)
                .receiveSystem(FUND_GW_GATEWAY_ID)
                .requestMsgId(requestMsgId)
                .build();

        return GateWayMessageRequest.builder()
                .head(head)
                .appId(req.getRemoteApp())
                .interfaceId(req.getRemoteApi())
                .messageBody(req.getMessageBody())
                .build();
    }
}
