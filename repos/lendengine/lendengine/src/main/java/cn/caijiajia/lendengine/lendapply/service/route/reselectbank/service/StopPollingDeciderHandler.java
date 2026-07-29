package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.service;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleOutputLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideOutput;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author limingliang
 */
@Service
public class StopPollingDeciderHandler {

    @Autowired
    private ReselectBankDeciderService fetchPredicateServiceList;

    /**
     * 决策是否放款轮询
     */
    public SimpleLendApplyReselectBankDecideOutput decideStopPolling(LendApplyCommitContext context, List<AbstractSimpleOutputLendApplyReselectBankDecider<? extends SimpleLendApplyReselectBankDecideInput>> deciderList) {
        for (AbstractSimpleOutputLendApplyReselectBankDecider<? extends SimpleLendApplyReselectBankDecideInput> decider : deciderList) {
            SimpleLendApplyPredicateOutput predicateOutput = fetchPredicateServiceList.simpleDecide(decider, context);
            if (predicateOutput.isValid()) {
                continue;
            }
            // 停止轮询
            return SimpleLendApplyReselectBankDecideOutput.of(true, buildStopPollingReason(predicateOutput.getBlockScenePayload()));
        }
        // 继续轮询
        return SimpleLendApplyReselectBankDecideOutput.of(false, null);
    }

    private String buildStopPollingReason(BlockScenePayload blockScenePayload) {
        StringBuilder builder = new StringBuilder();
        builder.append(blockScenePayload.getErrorMessage());
        if (StringUtils.isNotBlank(blockScenePayload.getBlockedSceneSeqNo())) {
            builder.append("「").append(blockScenePayload.getBlockedSceneSeqNo()).append("」");
        }
        return builder.toString();
    }

}
