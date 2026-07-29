package cn.caijiajia.loancore.component.gateway.standingbook;

import cn.caijiajia.loancore.component.bo.common.StandingBookEgressGatewayBO;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.gateway.EgressGatewayFeignClient;
import cn.caijiajia.standingbook.common.req.PushSelfStageOrderReq;
import cn.caijiajia.standingbook.common.req.tradecode.TradeCodeReqWrap;
import feign.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class StandingBookGateway {
    @Autowired
    private ConfigsProxy configs;

    @Autowired
    private EgressGatewayFeignClient egressGatewayFeignClient;

    public boolean sendLoanCode(TradeCodeReqWrap tradeCodeReqWrap) {
        StandingBookEgressGatewayBO gatewayBO = configs.getStandingBookEgressGatewayBO();
        Response response = egressGatewayFeignClient.doPost(gatewayBO.getEgressAlias(), gatewayBO.getSendLoanCodePath(), tradeCodeReqWrap);
        if (response == null) {
            return false;
        }
        return response.status() == 200;
    }

    /**
     * 发送事件
     * @param pushSelfStageOrderReq pushSelfStageOrderReq
     * @return  boolean
     */
    public boolean sendLoanEvent(PushSelfStageOrderReq pushSelfStageOrderReq) {
        StandingBookEgressGatewayBO gatewayBO = configs.getStandingBookEgressGatewayBO();
        Response response = egressGatewayFeignClient.doPost(gatewayBO.getEgressAlias(), gatewayBO.getSendLoanEventPath(), pushSelfStageOrderReq);
        if (response == null) {
            return false;
        }
        return response.status() == 200;
    }


}
