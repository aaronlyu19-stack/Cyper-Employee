package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlySettleCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle.ISettleRepayCheck;
import cn.caijiajia.fundcore.util.DateUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author huangshimin
 * @date 2024/2/26
 * <p>
 * 资方是否支持：提前还当期后到期日前发起提前结清
 */
@Service
public class EarlySettleAfterRepayAdvanceCheck implements ISettleRepayCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlySettleCheckModule fundDeductEarlySettleCheckModule) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        StagePlan stagePlan = curRepayPlan.get(0);
        // 跳过第一期
        if (stagePlan.getStageNo() != 1) {
            // 前一期
            StagePlan prePlan = context.getStagePlanMap().get(stagePlan.getStageNo() - 1);
            // 判断前面一期属于提前还款
            if (DateUtils.compareDate(prePlan.getHbRepaidTime(), prePlan.getRepayDate()) < 0
                    && BooleanUtils.isFalse(fundDeductEarlySettleCheckModule.getSupportEarlySettleAfterRepayAdvance())
                    // 当前时间过了提前还当期那个还款日前一天
                    && checkRepayDate(prePlan)) {
                throw CommonExceptionFactory.earlySettleAfterRepayAdvanceException;
            }

            context.getResultMap().put(SettleRepaySceneType.EARLY_SETTLE_AFTER_REPAY_ADVANCE.name(), 1);
        }
    }

    /**
     * 比如：第一期还款日1月20日，第二期还款日2月20日，客户1月30日提前还第2期，如果不支持提前还当期后结清的话，限制的是1月30日～2月19日之间的提前结清
     *
     * @param prePlan 提前还当期的那一期
     * @return
     */
    private boolean checkRepayDate(StagePlan prePlan) {
        return DateUtils.compareDate(new Date(), prePlan.getRepayDate()) < 0;
    }

    @Override
    public SettleRepaySceneType scene() {
        return SettleRepaySceneType.EARLY_SETTLE_AFTER_REPAY_ADVANCE;
    }
}
