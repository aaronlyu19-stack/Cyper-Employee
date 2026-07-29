package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlyRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance.IRepayAdvanceCheck;
import cn.caijiajia.fundcore.util.DateUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Created by huangshimin on 2024/2/20.
 * <p>
 * 资方是否支持：提前还下期（跨期），一般默认配置“不支持”
 */
@Service
public class SkipRepayAdvanceCheck implements IRepayAdvanceCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlyRepayCheckModule fundDeductEarlyRepayCheckModule) {
        StagePlan curPlan = context.getCurRepayPlan().get(0);
        if (curPlan.getStageNo() != 1) {
            StagePlan prePlan = context.getStagePlanMap().get(curPlan.getStageNo() - 1);
            // 是否支持提前跨期单期还
            if (BooleanUtils.isFalse(fundDeductEarlyRepayCheckModule.getSinglePeriodIntertemporalEarlyRepay())
                    && DateUtils.compareDate(new Date(), prePlan.getRepayDate()) <= 0) {
                throw CommonExceptionFactory.skipPlanException;
            }
            context.getResultMap().put(RepayAdvanceSceneType.SKIP_REPAY_ADVANCE.name(), 1);
        }
    }

    @Override
    public RepayAdvanceSceneType scene() {
        return RepayAdvanceSceneType.SKIP_REPAY_ADVANCE;
    }
}
