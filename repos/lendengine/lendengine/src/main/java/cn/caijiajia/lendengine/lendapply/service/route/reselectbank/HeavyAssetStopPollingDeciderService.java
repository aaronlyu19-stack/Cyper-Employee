package cn.caijiajia.lendengine.lendapply.service.route.reselectbank;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.*;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleOutputLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.service.StopPollingDeciderHandler;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author limingliang
 */
@Service
public class HeavyAssetStopPollingDeciderService {

    @Autowired
    protected LendOverTimeReselectBankDecider lendOverTimeReselectBankDecider;
    @Autowired
    protected BlockedCodeReselectBankDecider blockedCodeReselectBankDecider;
    @Autowired
    protected StageOrderStatusReselectBankDecider stageOrderStatusReselectBankDecider;
    @Autowired
    private StopPollingDeciderHandler stopPollingDeciderHandler;
    @Autowired
    private ExtendDisablePollingReselectBankDecider extendDisablePollingReselectBankDecider;

    @Autowired
    private LendWhiteListBlockDecider lendWhiteListBlockDecider;

    public SimpleLendApplyReselectBankDecideOutput decideStopPolling(LendApplyCommitContext context) {
        return stopPollingDeciderHandler.decideStopPolling(context, fetchPredicateServiceList());
    }

    public SimpleLendApplyReselectBankDecideOutput decideStopPollingRebuildOrder(LendApplyCommitContext context) {
        return stopPollingDeciderHandler.decideStopPolling(context, fetchPredicateServiceListRebuildOrder());
    }

    private List<AbstractSimpleOutputLendApplyReselectBankDecider<? extends SimpleLendApplyReselectBankDecideInput>> fetchPredicateServiceList() {
        return Lists.newArrayList(
                lendOverTimeReselectBankDecider,
                blockedCodeReselectBankDecider,
                stageOrderStatusReselectBankDecider,
                extendDisablePollingReselectBankDecider,
                lendWhiteListBlockDecider
        );
    }

    private List<AbstractSimpleOutputLendApplyReselectBankDecider<? extends SimpleLendApplyReselectBankDecideInput>> fetchPredicateServiceListRebuildOrder() {
        return Lists.newArrayList(
                lendOverTimeReselectBankDecider,
                blockedCodeReselectBankDecider,
                extendDisablePollingReselectBankDecider,
                lendWhiteListBlockDecider
        );
    }
}
