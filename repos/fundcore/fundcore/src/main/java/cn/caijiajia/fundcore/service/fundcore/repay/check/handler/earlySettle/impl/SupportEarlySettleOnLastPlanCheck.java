package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlySettleCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle.ISettleRepayCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Created by huangshimin on 2024/2/26.
 * <p>
 * 最后一期提前结清
 */
@Service
public class SupportEarlySettleOnLastPlanCheck implements ISettleRepayCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlySettleCheckModule fundDeductEarlySettleCheckModule) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        StagePlan stagePlan = curRepayPlan.get(0);
        // 只还一期，并且是最后一期
        if (curRepayPlan.size() == 1 && Objects.equals(stagePlan.getStageNo(), stagePlan.getTotalStage()) &&
                BooleanUtils.isFalse(fundDeductEarlySettleCheckModule.getSupportEarlySettleOnLastPlan())) {
            throw CommonExceptionFactory.earlySettleOnLastPlan;
        }

        context.getResultMap().put(SettleRepaySceneType.EARLY_SETTLE_ON_LAST_PLAN.name(), 1);
    }

    @Override
    public SettleRepaySceneType scene() {
        return SettleRepaySceneType.EARLY_SETTLE_ON_LAST_PLAN;
    }
}
