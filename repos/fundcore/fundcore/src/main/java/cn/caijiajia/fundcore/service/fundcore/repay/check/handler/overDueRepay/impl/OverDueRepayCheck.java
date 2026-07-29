package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductOverdueRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay.IOverDueRepayCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by huangshimin on 2024/2/26.
 * <p>
 * 逾期还款（单期）
 */
@Service
public class OverDueRepayCheck implements IOverDueRepayCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductOverdueRepayCheckModule fundDeductOverdueRepayCheckModule) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        if (curRepayPlan.size() == 1 && BooleanUtils.isFalse(fundDeductOverdueRepayCheckModule.getSupportOverdueRepay())) {
            throw CommonExceptionFactory.overdueRepayException;
        }

        context.getResultMap().putIfAbsent(OverDueRepaySceneType.OVER_DUE_REPAY.name(), 1);
        // 兼容老逻辑的预期枚举
        context.getResultMap().putIfAbsent(RepayCheckEnum.OVERDUE.name(), 1);
    }

    @Override
    public OverDueRepaySceneType scene() {
        return OverDueRepaySceneType.OVER_DUE_REPAY;
    }
}
