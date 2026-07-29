package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductOverdueRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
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
 * 逾期非逾期一笔还
 */
@Service
public class OverDueNormalRepayInOneCheck implements IOverDueRepayCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductOverdueRepayCheckModule fundDeductOverdueRepayCheckModule) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        // 1.多期
        // 2.还款的最后一期不等于订单的最后一期，
        // 3.有一期是正常的分期
        // 4.配置的是不支持逾期与非逾期一起还
        if (curRepayPlan.size() > 1
                && !curRepayPlan.get(curRepayPlan.size() - 1).getStageNo().equals(context.getStageOrder().getTotalStage())
                && context.getCurRepayPlan().stream().anyMatch(plan -> DateUtils.compareDate(new Date(), plan.getRepayDate()) <= 0)
                && BooleanUtils.isFalse(fundDeductOverdueRepayCheckModule.getSupportOverdueNormalRepayInOne())) {
            throw CommonExceptionFactory.overDueNormalRepayInOneException;
        }

        context.getResultMap().putIfAbsent(OverDueRepaySceneType.OVER_DUE_NORMAL_REPAY_IN_ONE.name(), 1);
    }

    @Override
    public OverDueRepaySceneType scene() {
        return OverDueRepaySceneType.OVER_DUE_NORMAL_REPAY_IN_ONE;
    }
}
