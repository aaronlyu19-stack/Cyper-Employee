package cn.caijiajia.lendengine.lendapply.service.route.reselectbank;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleOutputLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.light.LendLightOverCountReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.light.LendLightOverTimeReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.service.StopPollingDeciderHandler;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轻资产轮询校验
 *
 * @author gyk
 * @date 2024/5/16 3:08 PM
 */
@Service
public class LightAssetStopPollingDeciderService {

    @Autowired
    protected LendLightOverTimeReselectBankDecider lightOverTimeReselectBankDecider;
    @Autowired
    protected LendLightOverCountReselectBankDecider lightOverCountReselectBankDecider;
    @Autowired
    private StopPollingDeciderHandler stopPollingDeciderHandler;

    public SimpleLendApplyReselectBankDecideOutput decideStopPolling(LendApplyCommitContext context) {
        return stopPollingDeciderHandler.decideStopPolling(context, fetchPredicateServiceList());
    }


    private List<AbstractSimpleOutputLendApplyReselectBankDecider<? extends SimpleLendApplyReselectBankDecideInput>> fetchPredicateServiceList() {
        return Lists.newArrayList(
                lightOverTimeReselectBankDecider,
                lightOverCountReselectBankDecider
        );
    }
}
