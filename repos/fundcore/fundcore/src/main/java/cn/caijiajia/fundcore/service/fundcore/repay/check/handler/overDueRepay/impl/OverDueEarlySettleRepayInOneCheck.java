package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductOverdueRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay.IOverDueRepayCheck;
import cn.caijiajia.fundcore.util.DateUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2024/2/26.
 * <p>
 * 资方是否支持：逾期期次和剩余未到期期次结清一笔提交还款。
 * <p>
 * 默认配置“不支持”。
 */
@Service
public class OverDueEarlySettleRepayInOneCheck implements IOverDueRepayCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductOverdueRepayCheckModule fundDeductOverdueRepayCheckModule) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        if (settleMixOverDue(curRepayPlan, context.getStageOrder()) && BooleanUtils.isFalse(fundDeductOverdueRepayCheckModule.getSupportOverdueEarlySettleRepayInOne())) {
            throw CommonExceptionFactory.SETTLE_MIX_OVER_DUE;
        }
        context.getResultMap().putIfAbsent(OverDueRepaySceneType.OVER_DUE_EARLY_SETTLE_REPAY_IN_ONE.name(), 1);

    }

    /**
     * 1.还款分期数量 > 1
     * 2.包含最后一期
     * 3.任意一期当前时间在还款日之前
     *
     * @param stagePlans
     * @param stageOrder
     * @return
     */
    private Boolean settleMixOverDue(List<StagePlan> stagePlans, StageOrder stageOrder) {
        return stagePlans.size() > 1
                && stagePlans.get(stagePlans.size() - 1).getStageNo().equals(stageOrder.getTotalStage())
                && stagePlans.stream().anyMatch(plan -> DateUtils.compareDate(new Date(), plan.getRepayDate()) <= 0);
    }

    @Override
    public OverDueRepaySceneType scene() {
        return OverDueRepaySceneType.OVER_DUE_EARLY_SETTLE_REPAY_IN_ONE;
    }
}
