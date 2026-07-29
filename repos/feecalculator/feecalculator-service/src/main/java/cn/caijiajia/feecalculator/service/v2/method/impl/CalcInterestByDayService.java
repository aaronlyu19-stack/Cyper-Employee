package cn.caijiajia.feecalculator.service.v2.method.impl;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.bo.AccountConfig;
import cn.caijiajia.feecalculator.common.v2.bo.CalcTrialPlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanDetail;
import cn.caijiajia.feecalculator.service.v2.method.RepayMethodService;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 一次性还本付息(只支持一期产品)
 *
 * @author yinjiaqi
 * @Date 2020/5/12 18:20
 */
@Service
public class CalcInterestByDayService implements RepayMethodService {

    @Override
    public List<TrialPlanDetail> trialPlans(CalcTrialPlanBo calcTrialPlanBo) {
        CjjClientPreconditions.checkNotNull(calcTrialPlanBo.getAccountConfig(), ErrorCode.ERR_LEND_TRIAL_ACCOUNT_CONFIG.getValue());
        CjjClientPreconditions.checkNotNull(calcTrialPlanBo.getAccountConfig().getOutAccountDay(), ErrorCode.ERR_LEND_TRIAL_ACCOUNT_CONFIG.getValue());
        CjjClientPreconditions.checkNotNull(calcTrialPlanBo.getAccountConfig().getRepayDay(), ErrorCode.ERR_LEND_TRIAL_ACCOUNT_CONFIG.getValue());
        CjjClientPreconditions.checkArgument(calcTrialPlanBo.getStage() == BigDecimal.ONE.intValue(),ErrorCode.ERR_STAGE_CONFIG.getValue());

        TrialPlanDetail trialPlanDetail = calcPlanDetail(calcTrialPlanBo);
        return Lists.newArrayList(trialPlanDetail);
    }

    TrialPlanDetail calcPlanDetail(CalcTrialPlanBo calcTrialPlanBo) {
        Date repaymentDate = calcRepaymentDate(calcTrialPlanBo.getLendDate(), calcTrialPlanBo.getAccountConfig());

        int calcInterestDays = DateUtil.getDaysBetween(calcTrialPlanBo.getLendDate(),repaymentDate);

        int interest = FunctionTools.calcDaysAmount(calcTrialPlanBo.getPrincipal(), calcTrialPlanBo.getAnnualFeeRate(), calcInterestDays);
        TrialPlanDetail trialPlanDetail = new TrialPlanDetail();
        trialPlanDetail.setPrincipal(calcTrialPlanBo.getPrincipal());
        trialPlanDetail.setInterest(interest);
        trialPlanDetail.setStageNo(calcTrialPlanBo.getStage());
        trialPlanDetail.setRepaymentDate(repaymentDate);
        return trialPlanDetail;
    }

    private Date calcRepaymentDate(Date lendDate, AccountConfig accountConfig) {
        DateTime now = new DateTime(lendDate);
        int nowDays = now.getDayOfMonth();
        DateTime repayMonth;

        DateTime endDay;

        if (nowDays < accountConfig.getOutAccountDay()) {
            endDay = now.withDayOfMonth(accountConfig.getOutAccountDay());
        } else {
            endDay = now.withDayOfMonth(accountConfig.getOutAccountDay()).plusMonths(1);
        }

        if(accountConfig.getRepayDay() < accountConfig.getOutAccountDay()) {
            repayMonth = endDay.plusMonths(1);
        }else {
            repayMonth = endDay;
        }


        return repayMonth.withDayOfMonth(accountConfig.getRepayDay()).withTimeAtStartOfDay().toDate();
    }

}
