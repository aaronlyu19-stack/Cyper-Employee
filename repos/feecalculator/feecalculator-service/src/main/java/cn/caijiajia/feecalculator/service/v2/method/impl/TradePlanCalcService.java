package cn.caijiajia.feecalculator.service.v2.method.impl;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.bo.CalcTrialPlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanDetail;
import cn.caijiajia.feecalculator.service.v2.method.RepayMethodService;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.sunline.cls.param.enums.AdjustmentRules;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 交易分期计算
 *
 * @author yinjiaqi
 * @Date 2020/6/1 14:17
 */
@Service
public class TradePlanCalcService implements RepayMethodService {

    @Autowired
    private EqualPrincipalAndInterestService equalPrincipalAndInterestService;
    @Autowired
    private CalcInterestByDayService calcInterestByDayService;

    @Override
    public List<TrialPlanDetail> trialPlans(CalcTrialPlanBo calcTrialPlanBo) {
        CjjClientPreconditions.checkArgument(calcTrialPlanBo.getStage() != BigDecimal.ONE.intValue(),ErrorCode.ERR_STAGE_CONFIG.getValue());

        List<TrialPlanDetail> trialPlanDetails = equalPrincipalAndInterestService.trialPlans(calcTrialPlanBo);

        CalcTrialPlanBo trialPlanBo = new CalcTrialPlanBo();
        BeanCopyUtil.copy(calcTrialPlanBo, trialPlanBo);
        // 算出首期还款计划
        TrialPlanDetail trialPlanDetail = calcInterestByDayService.calcPlanDetail(calcTrialPlanBo);
        List<TrialPlanDetail> realPlans = Lists.newArrayList();
        // 首期调整
        if (AdjustmentRules.A.name().equals(calcTrialPlanBo.getAdjustmentRules())) {
            for (TrialPlanDetail planDetail : trialPlanDetails) {
                TrialPlanDetail plan = new TrialPlanDetail();
                BeanCopyUtil.copy(planDetail, plan);
                if (planDetail.getStageNo() == BigDecimal.ONE.intValue()) {
                    plan.setInterest(trialPlanDetail.getInterest());
                    plan.setRepaymentDate(trialPlanDetail.getRepaymentDate());
                } else {
                    plan.setRepaymentDate(new DateTime(trialPlanDetail.getRepaymentDate()).plusMonths(plan.getStageNo() - BigDecimal.ONE.intValue()).toDate());
                }
                realPlans.add(plan);
            }
        } else {
            CjjClientPreconditions.fail();
        }
        return realPlans;

    }

}
