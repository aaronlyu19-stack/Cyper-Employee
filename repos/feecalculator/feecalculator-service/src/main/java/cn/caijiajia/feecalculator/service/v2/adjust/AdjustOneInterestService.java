package cn.caijiajia.feecalculator.service.v2.adjust;

import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.CalcTrialPlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanDetail;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.feecalculator.service.v2.method.impl.EqualPrincipalAndInterestService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.lendrule.RepayDaySetOfMonthEndConfig;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.common.enums.Indicator;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author yinjiaqi
 * @Date 2020/5/18 17:13
 */
@Service
@Slf4j
public class AdjustOneInterestService {

    @Autowired
    private EqualPrincipalAndInterestService equalPrincipalAndInterestService;

    public List<TrialStagePlan> calcTrialPlansAndAdjust(LoanTrialBo loanTrialBo, List<TrialStagePlan> trialStagePlans) {
        //月末放款调整第一期保费
        dealFirstPlanWarranty(loanTrialBo, trialStagePlans);
        // 减一日息
        List<TrialStagePlan> downOneDayPlans = adjustOneDayPlans(loanTrialBo, trialStagePlans);
        // 备用金减免
        return freePlans(loanTrialBo, downOneDayPlans);
    }

    private List<TrialStagePlan> adjustOneDayPlans(LoanTrialBo loanTrialBo, List<TrialStagePlan> trialStagePlans) {
        List<TrialStagePlan> downOneDayPlans = Lists.newArrayList();
        for (TrialStagePlan trialStagePlan : trialStagePlans){
            TrialStagePlan newTrialStagePlan = new TrialStagePlan();
            BeanCopyUtil.copy(trialStagePlan, newTrialStagePlan);
            if (BigDecimal.ONE.intValue() == trialStagePlan.getStageNo()) {
                buildFirstPlan(loanTrialBo, newTrialStagePlan);
            }
            downOneDayPlans.add(newTrialStagePlan);
        }
        return downOneDayPlans;
    }

    private List<TrialStagePlan> freePlans(LoanTrialBo loanTrialBo, List<TrialStagePlan> downOneDayPlans) {
        // 备用金减息标记
        boolean repayFeeFlag = isRepayFeeFlag(loanTrialBo);
        if (repayFeeFlag) {
            return downOneDayPlans.stream().map(trialStagePlan -> {
                TrialStagePlan plan = new TrialStagePlan();
                BeanCopyUtil.copy(trialStagePlan, plan);
                plan.setInterest(BigDecimal.ZERO.intValue());
                plan.setWarrantyFee(BigDecimal.ZERO.intValue());
                Integer freeInterest = IntegerUtil.subtract(plan.getInterest(), trialStagePlan.getInterest());
                Integer freeWarrantyFee = IntegerUtil.subtract(plan.getWarrantyFee(), trialStagePlan.getWarrantyFee());
                plan.setAdjustInterest(IntegerUtil.add(trialStagePlan.getAdjustInterest(),freeInterest));
                plan.setAdjustWarrantyFee(IntegerUtil.add(trialStagePlan.getAdjustWarrantyFee(),freeWarrantyFee));
                return plan;
            }).collect(Collectors.toList());
        } else {
            return downOneDayPlans;
        }
    }

    private boolean isRepayFeeFlag(LoanTrialBo loanTrialBo) {
        ProductSub productSub = loanTrialBo.getProductSub();
        return productSub != null && Indicator.Y == productSub.repayFreeIntInd;
    }

    private void buildFirstPlan(LoanTrialBo loanTrialBo, TrialStagePlan firstPlan) {
        // 减一日息调减成分
        List<ComponentsEnum> componentsEnums = getComponentsEnums(loanTrialBo.getAccountingProcess(), loanTrialBo.getCalcAnnualFeeRate());
        if (CollectionUtils.isEmpty(componentsEnums)) {
            return;
        }
        // 计算一日息金额
        int adjustTotalAmount = FunctionTools.calcDaysAmount(loanTrialBo.getPrincipal(), loanTrialBo.getCalcAnnualFeeRate(), 1);
        for (ComponentsEnum component : componentsEnums){
            if(adjustTotalAmount == 0){
                break;
            }
            int componentAmount = ObjectUtils.defaultIfNull(getComponentAmount(firstPlan, component), 0);
            //当前分期调整金额
            int adjustAmount = Math.min(componentAmount, adjustTotalAmount);

            if(adjustAmount == 0){
                continue;
            }
            switch (component) {
                case FEE:
                    Integer reduceInterest = Integer.min(adjustAmount, IntegerUtil.nullToZeroInt(firstPlan.getInterest()));
                    firstPlan.setAdjustInterest(reduceInterest);
                    firstPlan.setInterest(IntegerUtil.subtract(reduceInterest, firstPlan.getInterest()));
                    break;
                case WARRANTY_FEE:
                    Integer reduceWarrantyFee = Integer.min(adjustAmount, IntegerUtil.nullToZeroInt(firstPlan.getWarrantyFee()));
                    firstPlan.setAdjustWarrantyFee(reduceWarrantyFee);
                    firstPlan.setWarrantyFee(IntegerUtil.subtract(reduceWarrantyFee, firstPlan.getWarrantyFee()));
                    break;
                default:
                    log.error("调整类型异常：{}", component);
            }
            adjustTotalAmount -= adjustAmount;
        }
    }

    private Integer getComponentAmount(TrialStagePlan trialStagePlan, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case FEE:
                return trialStagePlan.getInterest();
            case WARRANTY_FEE:
                return trialStagePlan.getWarrantyFee();
            default:
                throw new CjjClientException();
        }
    }

    //获取调整的成分，返回空则不调
    private List<ComponentsEnum> getComponentsEnums(AccountingProcess accountingProcess, BigDecimal annualFeeRate) {

        List<ComponentsEnum> components = Lists.newArrayList();
        AccountingProcess.CustomerInterestConfig reduceConfig = getReduceConfig(accountingProcess, annualFeeRate);

        if(reduceConfig == null || !ObjectUtils.defaultIfNull(reduceConfig.getFirstStageAdjust(), false)){
            return components;
        }

        List<String> adjustIngredientPart = reduceConfig.getAdjustIngredientPart();

        if(adjustIngredientPart.contains(ComponentsEnum.WARRANTY_FEE.toString())){
            components.add(ComponentsEnum.WARRANTY_FEE);
        }

        if(adjustIngredientPart.contains(ComponentsEnum.FEE.toString())){
            components.add(ComponentsEnum.FEE);
        }
        return components;
    }

    public AccountingProcess.CustomerInterestConfig getReduceConfig(AccountingProcess accountingProcess, BigDecimal annualFeeRate){

        if(accountingProcess == null || CollectionUtils.isEmpty(accountingProcess.getCustomerInterestConfigs())){
            //没有取到规则，不调减
            return null;
        }

        List<AccountingProcess.CustomerInterestConfig> customerInterestConfigs = accountingProcess.getCustomerInterestConfigs();

        List<AccountingProcess.CustomerInterestConfig> defaultConfigs = customerInterestConfigs.stream()
                .filter(customerInterestConfig -> customerInterestConfig.getInterestRateRangeMin() == null && customerInterestConfig.getInterestRateRangeMax() == null)
                .collect(Collectors.toList());

        List<AccountingProcess.CustomerInterestConfig> rateConfigs = customerInterestConfigs.stream()
                .filter(customerInterestConfig -> customerInterestConfig.getInterestRateRangeMin() != null
                        && customerInterestConfig.getInterestRateRangeMax() != null
                        && annualFeeRate.compareTo(FunctionTools.divide100(customerInterestConfig.getInterestRateRangeMin())) >= 1
                        && annualFeeRate.compareTo(FunctionTools.divide100(customerInterestConfig.getInterestRateRangeMax())) < 1 )
                .collect(Collectors.toList());

        if(CollectionUtils.isNotEmpty(rateConfigs)){
            return rateConfigs.get(0);
        }

        if(CollectionUtils.isNotEmpty(defaultConfigs)){
            return defaultConfigs.get(0);
        }
        return null;
    }

    /**
     * 月末放款调整第一期保费
     */
    private void dealFirstPlanWarranty(LoanTrialBo loanTrialBo, List<TrialStagePlan> stagePlanList) {
        if(!CalcPlanService.needDealMonthEnd(loanTrialBo)) {
            return;
        }
        //原始分期计划第一期
        TrialStagePlan originalFirstPlan = stagePlanList.stream()
                .filter(stagePlan -> stagePlan.getStageNo() == 1)
                .collect(Collectors.toList())
                .get(0);
        //重新计算订单年化
        BigDecimal annualFeeRate = loanTrialBo.getCalcAnnualFeeRate();

        CalcTrialPlanBo trialPlanBo = CalcTrialPlanBo.builder()
                .principal(loanTrialBo.getPrincipal())
                .stage(loanTrialBo.getTotalStage())
                .annualFeeRate(annualFeeRate)
                .lendDate(loanTrialBo.getLendDate())
                .build();

        List<TrialPlanDetail> planDetailList = equalPrincipalAndInterestService.trialPlans(trialPlanBo);

        RepayDaySetOfMonthEndConfig monthEndConfig = loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd();

        int calcInterestDays = DateUtil.getDaysBetween(new DateTime(loanTrialBo.getLendDate()).withTimeAtStartOfDay().toDate()
                , new DateTime(originalFirstPlan.getRepaymentDate()).withTimeAtStartOfDay().withDayOfMonth(monthEndConfig.getRepayDay()).toDate());

        //按日计息利息
        int firstPlanInterest = FunctionTools.calcDaysAmount(loanTrialBo.getPrincipal()
                , annualFeeRate, calcInterestDays);

        //新分期计划第一期
        TrialPlanDetail newFirstPlan = planDetailList.stream()
                .filter(planDetail -> planDetail.getStageNo() == 1)
                .collect(Collectors.toList())
                .get(0);

        newFirstPlan.setInterest(firstPlanInterest);

        int warrantyFee = newFirstPlan.getPrincipal() + newFirstPlan.getInterest()
                - originalFirstPlan.getPrincipal() - originalFirstPlan.getInterest();
        Coupon coupon = loanTrialBo.getCoupon();
        if (coupon != null && CouponTypeEnum.INTEREST == coupon.getCouponTypeEnum()) {
            //使用了利息直减券，需要把优惠券减免金额减掉
            warrantyFee = Math.max(warrantyFee - originalFirstPlan.getCouponWarrantyFee(), 0);
        }

        int warrantyFeeReduce = originalFirstPlan.getWarrantyFee() - warrantyFee;

        originalFirstPlan.setWarrantyFee(warrantyFee);
        originalFirstPlan.setOriginalWarrantyFee(originalFirstPlan.getOriginalWarrantyFee() - warrantyFeeReduce);
    }

}
