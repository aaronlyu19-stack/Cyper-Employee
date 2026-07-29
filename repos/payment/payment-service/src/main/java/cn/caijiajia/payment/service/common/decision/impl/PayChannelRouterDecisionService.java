package cn.caijiajia.payment.service.common.decision.impl;

import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.domain.bo.common.decision.input.PayChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.PayChannelRouterOutput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * PayChannelRouterDecisionService
 *
 * @author kancy
 * @date 2020/11/11 0:17
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class PayChannelRouterDecisionService
        extends ChannelRouterDecisionService<PayChannelRouterInput, PayChannelRouterOutput> {

    @Override
    protected String getBizFlowKey() {
        return BizFlowKeyCode.PAY_CHANNEL_ROUTER.getBizKey();
    }
}
