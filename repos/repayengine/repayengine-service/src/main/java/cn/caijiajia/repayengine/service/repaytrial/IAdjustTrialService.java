package cn.caijiajia.repayengine.service.repaytrial;

import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustTrialResp;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
public interface IAdjustTrialService {

    AdjustTrialResp adjustTrial(String stageOrderNo, List<StagePlanRepayComponent> loanPlanList, List<StagePlanRepayComponent> dockingPlanList);

    void loanAdjust(AdjustTrialResp adjustTrialResp);
}
