package cn.caijiajia.payment.service.common.decision.impl;

import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.domain.bo.common.decision.input.ChannelSupportBankNameListInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ChannelSupportBankNameListOutput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * ChannelSupportBankNameListDecisionService
 *
 * @author kancy
 * @date 2020/11/11 0:10
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class ChannelSupportBankNameListDecisionService
        extends BizFlowDecisionService<ChannelSupportBankNameListInput, ChannelSupportBankNameListOutput> {

    @Override
    protected String getBizFlowKey() {
        return BizFlowKeyCode.CHANNEL_SUPPORT_BANK_NAME_LIST.getBizKey();
    }
}
