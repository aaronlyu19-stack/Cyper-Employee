package cn.caijiajia.payment.service.common.decision.impl;

import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.domain.bo.common.decision.input.ValidationCardChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ValidationCardChannelRouterOutput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * ValidationCardRouterDecisionService
 *
 * @author kancy
 * @date 2020/11/11 0:17
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class ValidationCardRouterDecisionService
        extends ChannelRouterDecisionService<ValidationCardChannelRouterInput, ValidationCardChannelRouterOutput> {

    @Override
    protected String getBizFlowKey() {
        return BizFlowKeyCode.BANK_CARD_AUTHENTICATION_CHANNEL_ROUTER.getBizKey();
    }
}
