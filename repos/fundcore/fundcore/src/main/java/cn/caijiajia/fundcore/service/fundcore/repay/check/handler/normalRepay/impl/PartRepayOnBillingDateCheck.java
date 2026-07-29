package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.normalRepay.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductNormalRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayPlanMode;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.normalRepay.INormalRepayCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Created by huangshimin on 2024/2/23.
 * <p>
 * 资方是否支持：还款日当天部分金额还款（单期部分）
 */
@Service
public class PartRepayOnBillingDateCheck implements INormalRepayCheck {

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductNormalRepayCheckModule fundDeductNormalRepayCheckModule) {
        // 轻资产跳过部分还款校验
        if (Objects.equals("lightAsset", context.getAssetsAttribute())) {
            return;
        }

        int dueRepayTotal = context.getCurRepayPlan().stream().mapToInt(StagePlan::getTotalAmount).sum();
        if (repayTransBo.getRepayReq().getRepayTotal() < dueRepayTotal) {
            if (BooleanUtils.isFalse(fundDeductNormalRepayCheckModule.getSupportPartRepayOnBillingDate())) {
                throw CommonExceptionFactory.duePartRepayException;
            }

            context.getResultMap().putIfAbsent(NormalRepaySceneType.PART_REPAY_ON_BILLING_DATE.name(), 1);
        }
    }

    @Override
    public NormalRepaySceneType scene() {
        return NormalRepaySceneType.PART_REPAY_ON_BILLING_DATE;
    }
}
