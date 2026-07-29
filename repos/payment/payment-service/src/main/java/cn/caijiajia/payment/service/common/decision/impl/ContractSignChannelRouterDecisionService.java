package cn.caijiajia.payment.service.common.decision.impl;

import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.domain.bo.common.decision.input.ContractSignChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ContractSignChannelRouterOutput;
import cn.caijiajia.payment.domain.bo.common.proxy.DynamicViewTrackingCommonInput;
import cn.caijiajia.payment.service.common.proxy.DynamicViewTrackingProxy;
import com.google.common.collect.Maps;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * ContractSignChannelRouterDecisionService
 *
 * @author kancy
 * @date 2020/11/11 0:17
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class ContractSignChannelRouterDecisionService
        extends ChannelRouterDecisionService<ContractSignChannelRouterInput, ContractSignChannelRouterOutput> {

    @Autowired
    private DynamicViewTrackingProxy dynamicViewTrackingProxy;

    @Override
    protected String getBizFlowKey() {
        return BizFlowKeyCode.CONTRACT_SIGN_CHANNEL_ROUTER.getBizKey();
    }

    @Override
    protected void invokeTacticsEvent(ContractSignChannelRouterInput contractSignChannelRouterInput, String bizKeyBizSerial) {
        try {
            String loanLifeToken = contractSignChannelRouterInput.getLoanLifeToken();
            if (StringUtils.isBlank(loanLifeToken)) {
                return;
            }

            Map<String, String> bizData = Maps.newHashMap();
            bizData.put(DynamicViewTrackingProxy.FLOW_TRACE_CONTEXT_BIZ_DATA_KEY_BIZ_FLOW_BIZ_SERIAL, bizKeyBizSerial);

            DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput = DynamicViewTrackingCommonInput.builder()
                    .uid(contractSignChannelRouterInput.getUid())
                    .tranceId(loanLifeToken)
                    .bizData(bizData)
                    .build();
            dynamicViewTrackingProxy.signContractPreValidationCard(dynamicViewTrackingCommonInput);
        } catch (Exception e) {
            log.error("invokeTacticsEvent error", e);
        }
    }
}
