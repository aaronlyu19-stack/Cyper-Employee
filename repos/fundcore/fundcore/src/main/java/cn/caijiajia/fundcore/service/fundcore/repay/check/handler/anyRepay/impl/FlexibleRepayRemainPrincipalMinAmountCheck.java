package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.anyRepay.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductFlexibleRepayCheckModule;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.anyRepay.IAnyRepayCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Created by huangshimin on 2024/2/26.
 *
 * 针对开放灵活还款的资金包配置，资方是否要求灵活还款后剩余的本金要大于等于多少。无要求时默认填10元。
 *
 * 剩余本金 = 总本金 - 已还本金 - 本次还款本金金额
 */
@Service
public class FlexibleRepayRemainPrincipalMinAmountCheck implements IAnyRepayCheck {

    @Autowired
    private RepayPlanService repayPlanService;

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductFlexibleRepayCheckModule fundDeductFlexibleRepayCheckModule) {
        // 配置的剩余本金
        BigDecimal flexibleRepayResidualPrincipalMinAmount = fundDeductFlexibleRepayCheckModule.getFlexibleRepayResidualPrincipalMinAmount();
        // 本次还款本金
        int repayPrincipal = repayTransBo.getRepayReq().getLoanIncomeStagePlanBos().stream().filter(bo -> bo.getPrincipal() != null).mapToInt(RepayReq.LoanIncomeStagePlanBo::getPrincipal).sum();
        StageOrder stageOrder = context.getStageOrder();
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());
        // 已还本金
        int actualPrincipal = repayPlanItemBos.stream().filter(bo -> bo.getActualRepaidPrincipal() != null).mapToInt(RepayPlanItemBo::getActualRepaidPrincipal).sum();
        // 计算出的剩余未还本金
        int remainPrincipal = stageOrder.getAmount() - actualPrincipal - repayPrincipal;
        if (new BigDecimal(remainPrincipal).compareTo(flexibleRepayResidualPrincipalMinAmount) < 0) {
            throw CommonExceptionFactory.flexibleRepayResidualPrincipalMinAmountException;
        }
    }

    @Override
    public AnyRepaySceneType scene() {
        return AnyRepaySceneType.FLEXIBLE_REPAY_REMAIN_PRINCIPAL_MIN_AMOUNT;
    }
}
