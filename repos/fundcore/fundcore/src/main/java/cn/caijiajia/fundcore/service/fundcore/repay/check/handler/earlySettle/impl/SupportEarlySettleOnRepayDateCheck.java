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
import java.util.Map;

/**
 * Created by huangshimin on 2024/2/26.
 * <p>
 * 资方是否支持：还款日当天提前结清一笔扣款
 * 当期还款日等于当前时间 或 上一期还款日等于当前时间 就算还款日结清
 */
@Service
public class SupportEarlySettleOnRepayDateCheck implements ISettleRepayCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlySettleCheckModule fundDeductEarlySettleCheckModule) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        Map<Integer, StagePlan> stagePlanMap = context.getStagePlanMap();
        Integer preStageNo = curRepayPlan.get(0).getStageNo() == 1 ? 1 : curRepayPlan.get(0).getStageNo() - 1;
        StagePlan stagePlan = stagePlanMap.get(preStageNo);
        Date now = new Date();
        boolean isOnRepayDate = DateUtils.compareDate(now, stagePlan.getRepayDate()) == 0 || DateUtils.compareDate(now, curRepayPlan.get(0).getRepayDate()) == 0;
        if (isOnRepayDate
                && BooleanUtils.isFalse(fundDeductEarlySettleCheckModule.getSupportEarlySettleOnRepayDate())) {
            throw CommonExceptionFactory.dueSettleException;
        }
        context.getResultMap().put(SettleRepaySceneType.EARLY_SETTLE_ON_REPAY_DATE.name(), 1);
    }

    @Override
    public SettleRepaySceneType scene() {
        return SettleRepaySceneType.EARLY_SETTLE_ON_REPAY_DATE;
    }
}
