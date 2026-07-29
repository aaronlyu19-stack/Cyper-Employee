package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlyRepayCheckModule;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance.IRepayAdvanceCheck;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 *
 * @author huangshimin
 * @date 2024/2/20
 * 提前还当期发起时间限制（若配置为5，只能在“应还日”当天,及向前5天内还款）
 * <p>
 * 如果资方支持提前还当期，距离还款日提前几天可以发起。一般资方没具体要求时默认配置 距离还款日向前提前10天发起。
 */
@Service
public class RepayAdvanceLimitDaysCheck implements IRepayAdvanceCheck {

    public static final String CUR_DATE_NO_SUPPORT_REPAY_ERROR_MSG = "当前时间不支持";


    @Override
    public RepayAdvanceSceneType scene() {
        return RepayAdvanceSceneType.REPAY_ADVANCE_LIMIT_DAYS;
    }

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlyRepayCheckModule fundDeductEarlyRepayCheckModule) {
        if (fundDeductEarlyRepayCheckModule.getRepayAdvanceLimitDays() != null) {
            Date repayDate = context.getCurRepayPlan().get(0).getRepayDate();

            int repayAdvanceLimitDays = fundDeductEarlyRepayCheckModule.getRepayAdvanceLimitDays();

            // 拿还款日减去时间
            // 20号还款日，提前10天可还款也就是10号可还。当天时间 > 10号
            Date supportRepayDate = DateUtils.addDay(repayDate, -repayAdvanceLimitDays);
            if (DateUtils.compareDate(new Date(), supportRepayDate) < 0) {
                String msg = "提前还当期 请于 " + DateUtils.dateToString(supportRepayDate, DateStyle.YYYY_MM_DD) + " 重试";
                throw new CjjClientException(ErrorResponse.CUR_DATE_NO_SUPPORT_REPAY_CODE, CUR_DATE_NO_SUPPORT_REPAY_ERROR_MSG + msg);
            }

            context.getResultMap().putIfAbsent(RepayAdvanceSceneType.REPAY_ADVANCE_LIMIT_DAYS.name(), 1);

        }


    }
}