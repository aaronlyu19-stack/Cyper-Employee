package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlySettleCheckModule;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle.ISettleRepayCheck;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * Created by huangshimin on 2024/2/20.
 * （提前结清也校验）放款日D+X日可提交提前还款
 */
@Service
public class EarlySettleIntervalDaysAfterLendDateCheck implements ISettleRepayCheck {


    public static final String CUR_DATE_NO_SUPPORT_REPAY_ERROR_MSG = "当前时间不支持";


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlySettleCheckModule fundDeductEarlySettleCheckModule) {
        StagePlan stagePlan = context.getCurRepayPlan().get(0);
        // 只有包含首期才校验
        if (fundDeductEarlySettleCheckModule.getEarlyRepayIntervalDaysAfterLendDate() != null && Objects.equals(stagePlan.getStageNo(), 1)) {
            int earlyRepayIntervalDaysAfterLendDate = fundDeductEarlySettleCheckModule.getEarlyRepayIntervalDaysAfterLendDate();
            Date bizDate = context.getStageOrder().getBizDate();

            Date supportRepayDate = DateUtils.addDay(bizDate, earlyRepayIntervalDaysAfterLendDate);
            // 拿放款日加上时间
            // 20号放款日，D+2可还款也就是22号可还。当天时间 >= 22号
            if (DateUtils.compareDate(new Date(), supportRepayDate) < 0) {
                String msg = "提前结清 请于 " + DateUtils.dateToString(supportRepayDate, DateStyle.YYYY_MM_DD) + " 后重试";
                throw new CjjClientException(ErrorResponse.CUR_DATE_NO_SUPPORT_REPAY_CODE, CUR_DATE_NO_SUPPORT_REPAY_ERROR_MSG + msg);
            }

            context.getResultMap().putIfAbsent(SettleRepaySceneType.EARLY_SETTLE_INTERVAL_DAYS_AFTER_LEND_DATE.name(), 1);
        }
    }

    @Override
    public SettleRepaySceneType scene() {
        return SettleRepaySceneType.EARLY_SETTLE_INTERVAL_DAYS_AFTER_LEND_DATE;
    }
}
