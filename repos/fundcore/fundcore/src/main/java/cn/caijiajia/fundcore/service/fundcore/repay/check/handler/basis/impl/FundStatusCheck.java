package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.basis.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.basis.IBasisCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

/**
 * @author huangshimin
 * @date 2024/3/22
 * <p>
 * 校验是否已经包含资方结清的期次
 */
@Service
public class FundStatusCheck implements IBasisCheck {

    @Autowired
    private StagePlanService stagePlanService;


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule) {
        if (context.getCurRepayPlan().stream().anyMatch(plan -> StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus()))) {
            throw CommonExceptionFactory.fundStatusIsPayoffException;
        }

        if (skipRepayCheck(repayTransBo, context)) {
            throw CommonExceptionFactory.skipPlanException;
        }
    }

    private boolean skipRepayCheck(RepayTransBo repayTransBo, RepayCheckContext context) {
        int minStage = repayTransBo.getStageNoList().stream().mapToInt(Integer::intValue).min().orElse(0);
        List<Integer> beforeStageNo = IntStream.range(1, minStage)
                .boxed()
                .collect(toList());
        // 存在小于当前还款期号的还款计划，且资方还款状态未PAY_OFF，认定为跳期还款
        return !beforeStageNo.isEmpty() && !stagePlanService.isStagePlanFundPayOff(context.getStageOrder().getStageOrderNo(), beforeStageNo);
    }

    @Override
    public BasisCheckType scene() {
        return BasisCheckType.FUND_STATUS;
    }
}
