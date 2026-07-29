package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlyRepayCheckModule;
import cn.caijiajia.fundconfig.common.workshop.constant.ChargingRuleEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance.IRepayAdvanceCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Created by huangshimin on 2024/2/20.
 *
 * 资方是否支持：提前部分还款，含提前当期部分还、提前多期部分还、提前任意金额还
 */
@Service
public class EarlyPartRepayCheck implements IRepayAdvanceCheck {


    @Override
    public RepayAdvanceSceneType scene() {
        return RepayAdvanceSceneType.EARLY_PART_REPAY;
    }

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlyRepayCheckModule fundDeductEarlyRepayCheckModule) {

        // 轻资产跳过部分还款校验
        if (Objects.equals("lightAsset", context.getAssetsAttribute())) {
            return;
        }

        int dueRepayTotal = context.getCurRepayPlan().stream().mapToInt(StagePlan::getTotalAmount).sum();
        // 只有收整期的资金包，才校验金额是不是部分还款
        if (repayTransBo.getRepayReq().getRepayTotal() < dueRepayTotal &&
                ChargingRuleEnum.WHOLE_PERIOD_INTEREST.name().equals(fundDeductEarlyRepayCheckModule.getRepayAdvanceChargingRule())) {
            if (BooleanUtils.isFalse(fundDeductEarlyRepayCheckModule.getSupportEarlyPartRepay())) {
                throw CommonExceptionFactory.earlyPartRepayException;
            }
            context.getResultMap().putIfAbsent(RepayCheckEnum.EARLY_PART_REPAY.toString(), 1);
        }
    }
}