package cn.caijiajia.payment.service.common.decision.impl;

import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.domain.bo.common.decision.input.ReSignContractRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ReSignContractRouterOutput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 协议签约重新签约标策略
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class ReSignContractDecisionService
        extends ChannelRouterDecisionService<ReSignContractRouterInput, ReSignContractRouterOutput> {

    @Override
    protected String getBizFlowKey() {
        return BizFlowKeyCode.RE_SIGN_CONTRACT_DECISION.getBizKey();
    }

}
