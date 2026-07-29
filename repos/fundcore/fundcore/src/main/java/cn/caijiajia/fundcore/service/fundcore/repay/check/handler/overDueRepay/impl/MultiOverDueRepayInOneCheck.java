package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductOverdueRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay.IOverDueRepayCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by huangshimin on 2024/2/26.
 * <p>
 * 资方是否支持：逾期多期一笔提交还款，仅回购类资方可能涉及。默认配置“不支持”。
 */
@Service
public class MultiOverDueRepayInOneCheck implements IOverDueRepayCheck {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductOverdueRepayCheckModule fundDeductOverdueRepayCheckModule) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        long overDueCount = curRepayPlan.stream().filter(stagePlanService::isOverdue).count();
        // 多期逾期
        if (overDueCount > 1 && BooleanUtils.isFalse(fundDeductOverdueRepayCheckModule.getSupportMultiOverdueRepayInOne())) {
            throw CommonExceptionFactory.multiOverdueRepayInOneException;
        }
        context.getResultMap().putIfAbsent(OverDueRepaySceneType.MULTI_OVER_DUE_REPAY_IN_ONE.name(), 1);
    }

    @Override
    public OverDueRepaySceneType scene() {
        return OverDueRepaySceneType.MULTI_OVER_DUE_REPAY_IN_ONE;
    }
}
