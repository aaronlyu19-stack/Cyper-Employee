package cn.caijiajia.feecalculator.service.v2.loantrial;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.feecalculator.common.bo.config.LendBizFlowGrayConfig;
import cn.caijiajia.feecalculator.common.bo.config.LendConfigs;
import cn.caijiajia.feecalculator.common.bo.config.LogMonitorConfigBo;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.constant.LendGrayEnum;
import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.*;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.CommonService;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v2.coupon.LendCouponService;
import cn.caijiajia.feecalculator.service.v2.loantrial.bizflow.LoanTrialBizFlowService;
import cn.caijiajia.feecalculator.service.v2.loantrial.bizflow.LoanTrialBizFlowSparklingService;
import cn.caijiajia.feecalculator.service.v2.method.impl.EqualPrincipalAndInterestService;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author yinjiaqi
 * @Date 2020/5/9 14:13
 */
@Service
@Slf4j
public class LoanTrialService {

    @Autowired
    private LoanTrialBizFlowService loanTrialBizFlowService;
    @Autowired
    private Configs configs;
    @Autowired
    private LoanTrialBizFlowSparklingService loanTrialBizFlowSparklingService;
    @Autowired
    private AsyncLendTrialService asyncLendTrialService;
    @Autowired
    private LogMonitorService logMonitorService;

    @FlowNode(nodeId = Constants.HEAVY_LOAN_TRIAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public LoanTrialResp loanTrial(@FlowNodeBizData(type = ContextBizDataType.PROXY) LoanTrialBo loanTrialBo) {
        // 动态视图场景埋点
        String bizSerial = UUID.randomUUID().toString();
        CommonService.flowAddData(bizSerial, loanTrialBo.getFlowScene());

        BizflowResp<LoanTrialContext> bizflowResp = null;
        LoanTrialResp loanTrialResp;

        LendBizFlowGrayConfig grayConfig = configs.getLendBizFlowGrayConfig();

        LendGrayEnum lendGrayEnum = getGray(grayConfig, loanTrialBo.getUid(), loanTrialBo.getBank());

        switch (lendGrayEnum) {
            case SINGLE_CODE:
                bizflowResp = loanTrialBizFlowService.runBizFlow(loanTrialBo);
                break;
            case SINGLE_SPARKLING:
                bizflowResp = loanTrialBizFlowSparklingService.runBizFlow(bizSerial, loanTrialBo);
                break;
            case DOUBLE:
                bizflowResp = loanTrialBizFlowService.runBizFlow(loanTrialBo);
                asyncLendTrialService.asyncLendTrialSparkling(grayConfig, bizSerial,loanTrialBo, bizflowResp.getRequestParam().getLoanTrialResp());
                break;
            case DEMOTION_CODE:
                boolean codeCover = codeCover(loanTrialBo);
                if (codeCover) {
                    bizflowResp = loanTrialBizFlowService.runBizFlow(loanTrialBo);
                } else {
                    throw new CjjClientException(ErrorCode.SPARKING_DEMOTION_ERR.getCode(), grayConfig.getMsg());
                }
                break;
            default:
                CjjClientPreconditions.fail();
        }
        checkResult(bizflowResp, configs.getLogMonitorConfig());
        loanTrialResp = bizflowResp.getRequestParam().getLoanTrialResp();
        loanTrialResp.setBizSerial(bizflowResp.getBizSerial());
        return loanTrialResp;
    }

    /**
     * sparkling调用降级判断
     * @param loanTrialBo
     * @return
     *  true    代码处理
     *  false   请求拒绝，直接抛异常（有优惠券且券支持返现时）
     */
    private boolean codeCover(LoanTrialBo loanTrialBo){
        if (loanTrialBo.getCoupon() == null) {
            return true;
        }
        CouponUseConditions couponUseConditions = LendCouponService.transferUserConditions(loanTrialBo.getCoupon().getUseConditions());
        return !BooleanUtils.isTrue(couponUseConditions.getRebate());
    }

    public void checkResult(BizflowResp<LoanTrialContext> bizflowResp, LogMonitorConfigBo logMonitorConfig) {
        CjjClientPreconditions.checkArgument(BizFlowStatus.SUCCESS.equals(bizflowResp.getResult()),
                String.format("业务流决策异常中断：bizKey=%s,bizSerial=%s,message=%s,lendInput=%s", bizflowResp.getBizKey(),
                        bizflowResp.getBizSerial(), bizflowResp.getMessage(),bizflowResp.getFacts().get("INPUT")));
        List<TrialStagePlan> resultPlans = bizflowResp.getRequestParam().getLoanTrialResp().getTrialStagePlans();

        LoanTrialBo loanTrialBo = bizflowResp.getRequestParam().getLoanTrialBo();

        // 校验利率是否超36%上限
        checkOverRateLimit(loanTrialBo, bizflowResp.getRequestParam().getLoanTrialResp(),logMonitorConfig);
        // 校验异常数据
        checkRespData(loanTrialBo, resultPlans);
    }

    private void checkOverRateLimit(LoanTrialBo loanTrialBo, LoanTrialResp loanTrialResp, LogMonitorConfigBo logMonitorConfig) {
        if (loanTrialResp.getLoanConfigs() == null || loanTrialResp.getLoanConfigs().getLendConfigs() == null) {
            return;
        }
        LendConfigs lendConfigs = loanTrialResp.getLoanConfigs().getLendConfigs();
        // 账单制按日计息，不校验利率
        if (CalcPlanService.isBill(loanTrialBo.getProductGroup()) || lendConfigs.getRealAnnualFeeRate() == null) {
            return;
        }
        if (lendConfigs.getRealFundRate() != null && loanTrialResp.getCapitalIRR() != null) {
            BigDecimal limitRate = getLimitRate(logMonitorConfig,LogMonitorKeyEnum.LEND_TRIAL_FUND_RATE_DIFF);
            // 资方回灌计划反算年化
            BigDecimal diffFundRate = lendConfigs.getRealFundRate().subtract(loanTrialResp.getCapitalIRR()).abs();
            if (diffFundRate.compareTo(limitRate) > 0) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_FUND_RATE_DIFF,
                        String.format("资方回灌计划真实年化「realFundRate：%s」,配置资金成本「capitalIRR：%s」，差异：「diffRate：%s」",
                                lendConfigs.getRealFundRate(), loanTrialResp.getCapitalIRR(), diffFundRate
                        ), loanTrialBo);
            }
        }
        if (lendConfigs.getRealAnnualFeeRate() != null && loanTrialResp.getActualAnnualFeeRate() != null) {
            // 订单还款计划反算年化与正算订单年化差异值
            BigDecimal diffOrderRate = lendConfigs.getRealAnnualFeeRate().subtract(loanTrialResp.getActualAnnualFeeRate()).abs();
            BigDecimal limitRate = getLimitRate(logMonitorConfig,LogMonitorKeyEnum.LEND_TRIAL_ORDER_RATE_DIFF);
            if (diffOrderRate.compareTo(limitRate) > 0) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_ORDER_RATE_DIFF,
                        String.format("订单还款计划年化（反算）「realAnnualFeeRate：%s」,订单年化(正算)「billAnnualFeeRate：%s」，差异：「diffRate：%s」",
                                lendConfigs.getRealAnnualFeeRate(), loanTrialResp.getActualAnnualFeeRate(), diffOrderRate
                        ), loanTrialBo);
            }
        }

        if (FunctionTools.overUpperLimit(lendConfigs.getRealAnnualFeeRate())) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_OVER_UPPER_LIMIT,
                    String.format("借款分期反算年化超36,「 realAnnualFeeRateL:%s 」,参数：principal:%s,rate:%s,stageTotal:%s",
                            lendConfigs.getRealAnnualFeeRate(), loanTrialBo.getPrincipal(), loanTrialBo.getAnnualFeeRate(), loanTrialBo.getTotalStage()
                    ), loanTrialBo);
        }
    }

    private static BigDecimal getLimitRate(LogMonitorConfigBo logMonitorConfig,LogMonitorKeyEnum logMonitorKeyEnum) {
        BigDecimal limit = null;
        if (logMonitorConfig != null) {
            limit = ObjectUtils.defaultIfNull(logMonitorConfig.getDiffLimit().get(logMonitorKeyEnum.getKey()), BigDecimal.ZERO);
        }
        return limit;
    }

    private void checkRespData(LoanTrialBo loanTrialBo, List<TrialStagePlan> result) {
        // 分期本金之和 ！= 申请本金
        int planPrincipalSum = result.stream().mapToInt(TrialStagePlan::getPrincipal).sum();
        if (planPrincipalSum != loanTrialBo.getPrincipal()) {
            // 满减券不校验本金
            if (loanTrialBo.getCoupon() == null || loanTrialBo.getCoupon().getCouponTypeEnum() != CouponTypeEnum.TRADE_FULL_MINUS) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_PLAN_PRINCIPAL_ERROR,
                        String.format("分期本金异常，分期总本金：%s", planPrincipalSum), loanTrialBo);
            }
        }
        
        result.forEach(stagePlan -> {
            // 原始 = 应还 + 调整 + 优惠
            boolean principalCheck = stagePlan.getOriginalPrincipal().equals(
                    IntegerUtil.plusAll(stagePlan.getPrincipal(), stagePlan.getAdjustPrincipal(), stagePlan.getCouponPrincipal()));
            boolean interestCheck = stagePlan.getOriginalInterest().equals(
                    IntegerUtil.plusAll(stagePlan.getInterest(), stagePlan.getAdjustInterest(), stagePlan.getCouponInterest()));
            boolean warrantyFeeCheck = stagePlan.getOriginalWarrantyFee().equals(
                    IntegerUtil.plusAll(stagePlan.getWarrantyFee(), stagePlan.getAdjustWarrantyFee(), stagePlan.getCouponWarrantyFee()));
            if (!principalCheck || !interestCheck || !warrantyFeeCheck) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_DATA_BALANCE_ERROR, loanTrialBo);
            }
        });

        // 分期金额负数、还款日异常校验
        result.forEach(stagePlan -> {
            Field[] fields = stagePlan.getClass().getDeclaredFields();
            Arrays.stream(fields).forEach(e -> {
                if (e.getType().equals(Integer.class)) {
                    Field s = ReflectionUtils.findField(stagePlan.getClass(), e.getName());
                    assert s != null;
                    ReflectionUtils.makeAccessible(s);
                    int sInteger = IntegerUtil.nullToZeroInt((Integer) ReflectionUtils.getField(s, stagePlan));
                    if (sInteger < 0) {
                        logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_NEGATIVE_VALUE,
                                String.format("%s 计算结果为负，val: %s", e.getName(), sInteger), loanTrialBo);
                    }
                } else if (e.getType().equals(BigDecimal.class)) {
                    Field t = ReflectionUtils.findField(stagePlan.getClass(), e.getName());
                    assert t != null;
                    ReflectionUtils.makeAccessible(t);
                    BigDecimal tBigDecimal = (BigDecimal) ReflectionUtils.getField(t, stagePlan);
                    if (BigDecimal.ZERO.compareTo(tBigDecimal) > 0) {
                        logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_NEGATIVE_VALUE,
                                String.format("%s 计算结果为负，val: %s", e.getName(), tBigDecimal), loanTrialBo);
                    }
                } else if (e.getType().equals(Date.class)) {
                    Field t = ReflectionUtils.findField(stagePlan.getClass(), e.getName());
                    assert t != null;
                    ReflectionUtils.makeAccessible(t);
                    Date tDate = (Date) ReflectionUtils.getField(t, stagePlan);
                    assert tDate != null;
                    if (!tDate.after(loanTrialBo.getLendDate())) {
                        logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_REPAYMENT_DATE_ERROR,
                                String.format("%s Sparkling日期计算异常，val: %s", e.getName(), tDate), loanTrialBo);
                    }
                }
            });
        });
    }

    /**
     * 代码/sparkling单双写灰度
     *
     * lendGray：
     * 单写代码                                 "SINGLE_CODE"
     * 双写灰度————全量代码、灰度sparkling         "DOUBLE_GRAY"
     * 全量双写————全量代码、全量sparkling         "DOUBLE"
     * 单写灰度————灰度外代码、灰度内sparkling      "SINGLE_GRAY"
     * 单写sparkling                            "SINGLE_SPARKLING"
     *
     * @param grayConfig
     * @param uid
     * @param bank
     * @return
     */
    private static LendGrayEnum getGray(LendBizFlowGrayConfig grayConfig, String uid, String bank) {
        if (grayConfig == null || grayConfig.getLendGray() == null) {
            return LendGrayEnum.SINGLE_CODE;
        }

        boolean flag = grayFlag(uid, bank, grayConfig);

        if (LendGrayEnum.SINGLE_GRAY == grayConfig.getLendGray()) {
            if (flag) {
                return LendGrayEnum.SINGLE_SPARKLING;
            } else {
                return LendGrayEnum.SINGLE_CODE;
            }
        } else if (LendGrayEnum.DOUBLE_GRAY == grayConfig.getLendGray()) {
            if (flag) {
                return LendGrayEnum.DOUBLE;
            } else {
                return LendGrayEnum.SINGLE_CODE;
            }
        } else {
            return grayConfig.getLendGray();
        }
    }

    public static boolean grayFlag(String uid, String bank, LendBizFlowGrayConfig lendBizFlowGrayConfig) {
        Map<String, List<String>> bankGray = lendBizFlowGrayConfig.getGrayLogic();
        if (bankGray == null) {
            return false;
        }
        if (MapUtils.isEmpty(bankGray)) {
            return true;
        }
        List<String> uidGray = bankGray.get(bank);
        if (uidGray != null) {
            if (CollectionUtils.isEmpty(uidGray)) {
                return true;
            }
            for (String uidPrefix : uidGray) {
                if (uid.startsWith(uidPrefix)) {
                    return true;
                }
            }
        }
        return false;
    }

    public LoanTrialResp buildLoanTrialResp(LoanTrialBo loanTrialBo, List<TrialStagePlan> trialStagePlansAndAdjust) {
        LoanTrialResp loanTrialResp = new LoanTrialResp();
        BeanCopyUtil.copy(loanTrialBo, loanTrialResp);
        loanTrialResp.setIrrByDay(calcIrrByDay(loanTrialBo, trialStagePlansAndAdjust));
        loanTrialResp.setTotalAmount(trialStagePlansAndAdjust.stream().mapToInt(TrialStagePlan::getTotalAmount).sum());
        loanTrialResp.setPrincipal(trialStagePlansAndAdjust.stream().mapToInt(TrialStagePlan::getPrincipal).sum());
        loanTrialResp.setApplyPrincipal(loanTrialBo.getPrincipal());
        loanTrialResp.setReducePrincipal(IntegerUtil.subtract(loanTrialResp.getPrincipal(), loanTrialResp.getApplyPrincipal()));
        loanTrialResp.setTotalInterest(trialStagePlansAndAdjust.stream().mapToInt(TrialStagePlan::getInterest).sum());
        loanTrialResp.setTotalWarrantyFee(trialStagePlansAndAdjust.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getWarrantyFee())).sum());
        int discountAmount = trialStagePlansAndAdjust.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getCouponPrincipal())).sum()
                + trialStagePlansAndAdjust.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getCouponInterest())).sum()
                + trialStagePlansAndAdjust.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getCouponWarrantyFee())).sum();
        int adjustAmount = trialStagePlansAndAdjust.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getAdjustPrincipal())).sum()
                + trialStagePlansAndAdjust.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getAdjustInterest())).sum()
                + trialStagePlansAndAdjust.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getAdjustWarrantyFee())).sum();
        loanTrialResp.setDiscountAmount(discountAmount);
        loanTrialResp.setAdjustAmount(adjustAmount);
        loanTrialResp.setCoupon(loanTrialBo.getCoupon());
        loanTrialResp.setTrialStagePlans(trialStagePlansAndAdjust);
        loanTrialResp.setActualAnnualFeeRate(loanTrialBo.getCalcAnnualFeeRate());
        // 反算名义年化
        loanTrialResp.setActualFeeRate(FunctionTools.calcMonthFeeRate(loanTrialBo.getCalcAnnualFeeRate(), loanTrialBo.getTotalStage(), loanTrialBo.getPrincipal()));
        // 根据还款计划反算实际年化
        BigDecimal realRate = calcRealAnnualFeeRate(loanTrialResp.getTrialStagePlans());
        // 根据还款计划反算实际年化-扣掉返利
        BigDecimal realRateWithRebateAmount = calcRealAnnualFeeRateWithRebateAmount(loanTrialResp.getTrialStagePlans());
        loanTrialResp.setRealAnnualFeeRate(realRate);
        // 字段补充
        LendConfigs lendConfigs = buildRate(loanTrialBo, realRate, realRateWithRebateAmount);
        loanTrialResp.getLoanConfigs().setLendConfigs(lendConfigs);
        loanTrialResp.setLoanConfigs(loanTrialBo.getLoanConfigs());
        trialStagePlansAndAdjust.forEach(e-> e.setCutInterestRates(Objects.isNull(e.getCutInterestRates())?0:e.getCutInterestRates()));
        loanTrialResp.setTotalCutInterestRates(trialStagePlansAndAdjust.stream().mapToInt(TrialStagePlan::getCutInterestRates).sum());

        // AMC模式时，映射为双保费模式进行计算
        amcConfigToSubWarranty(loanTrialBo);
        // 计算子成分
        if (containsSubComponents(loanTrialBo)){
            List<SubTrialStagePlan> subTrialStagePlans = calcSubPlans(loanTrialBo, trialStagePlansAndAdjust);
            loanTrialResp.setSubTrialStagePlans(subTrialStagePlans);
        }
        // AMC模式下，保费成分映射为AMC
        transferAmcFee(loanTrialBo, loanTrialResp);
        int lendDays = calcLendDays(loanTrialBo, loanTrialResp);
        loanTrialResp.setLendDays(lendDays);
        return loanTrialResp;
    }

    public static List<SubTrialStagePlan> calcSubPlans(LoanTrialBo loanTrialBo,List<TrialStagePlan> trialStagePlans){
        LendRule lendRule = loanTrialBo.getLendRule();
        List<SubTrialStagePlan> subTrialStagePlans;
        BigDecimal doubleGuaranteeFeePointcut = FunctionTools.divide100(lendRule.getDoubleGuaranteeFeePointcut());
        // 计算子保费切线时对应还款计划
        EqualPrincipalAndInterestService equalPrincipalAndInterestService = new EqualPrincipalAndInterestService();
        CalcTrialPlanBo calcTrialPlanBo = CalcTrialPlanBo.builder()
                .annualFeeRate(doubleGuaranteeFeePointcut)
                .lendDate(loanTrialBo.getLendDate())
                .principal(loanTrialBo.getPrincipal())
                .stage(loanTrialBo.getTotalStage())
                .build();
        List<TrialPlanDetail> reCalcTrialPlans = equalPrincipalAndInterestService.trialPlans(calcTrialPlanBo);
        subTrialStagePlans = trialStagePlans.stream().map(e -> {
            // 子保费切线时对应分期总金额
            Integer cutAmount = reCalcTrialPlans.stream().filter(plan -> e.getStageNo().equals(plan.getStageNo()))
                    .findFirst().orElseThrow(CjjServerException::new).getAmount();
            // 原始
            Integer origSchdGuarFeeOut = Math.max(e.getOriginalTotalAmount() - cutAmount, 0);
            Integer origSchdGuarFeeIn = e.getOriginalWarrantyFee() - origSchdGuarFeeOut;
            // 优惠
            Integer coupGuarFeeOut = Integer.min(e.getCouponWarrantyFee(), origSchdGuarFeeOut);
            Integer coupGuarFeeIn = e.getCouponWarrantyFee() - coupGuarFeeOut;
            // 调账
            Integer adjGuarFeeOut = Integer.min(e.getAdjustWarrantyFee(), origSchdGuarFeeOut - coupGuarFeeOut);
            Integer adjGuarFeeIn = e.getAdjustWarrantyFee() - adjGuarFeeOut;
            // 应收
            Integer schdGuarFeeOut = origSchdGuarFeeOut - coupGuarFeeOut - adjGuarFeeOut;
            Integer schdGuarFeeIn = origSchdGuarFeeIn - coupGuarFeeIn - adjGuarFeeIn;
            // 返现
            Integer rebateGuarFeeOut = Integer.min(e.getSchdTotRebateWarrantyFee(), origSchdGuarFeeOut);
            Integer rebateGuarFeeIn = e.getSchdTotRebateWarrantyFee() - rebateGuarFeeOut;

            CjjClientPreconditions.checkArgument(e.getOriginalWarrantyFee().equals(IntegerUtil.plus(origSchdGuarFeeIn, origSchdGuarFeeOut)));
            CjjClientPreconditions.checkArgument(e.getWarrantyFee().equals(IntegerUtil.plus(schdGuarFeeIn, schdGuarFeeOut)));
            return SubTrialStagePlan.builder()
                    .stageNo(e.getStageNo())
                    .origSchdGuarFeeIn(origSchdGuarFeeIn)
                    .schdTotalGuarFeeIn(schdGuarFeeIn)
                    .adjGuarFeeIn(adjGuarFeeIn)
                    .coupGuarFeeIn(coupGuarFeeIn)
                    .rebateGuarFeeIn(rebateGuarFeeIn)
                    .origSchdGuarFeeOut(origSchdGuarFeeOut)
                    .schdTotalGuarFeeOut(schdGuarFeeOut)
                    .adjGuarFeeOut(adjGuarFeeOut)
                    .coupGuarFeeOut(coupGuarFeeOut)
                    .rebateGuarFeeOut(rebateGuarFeeOut)
                    .build();
        }).collect(Collectors.toList());
        return subTrialStagePlans;
    }

    /**
     * 根据还款计划反算实际年化-去除返现金额
     * @param resultPlans 分期计划
     * @return 实际年化
     */
    public static BigDecimal calcRealAnnualFeeRateWithRebateAmount(List<TrialStagePlan> resultPlans) {
        int totalPrincipal = resultPlans.stream().mapToInt(TrialStagePlan::getPrincipal).sum();
        List<Integer> stagePlanAmounts = resultPlans.stream()
                .sorted(Comparator.comparing(TrialStagePlan::getStageNo))
                .map(TrialStagePlan::calcPlanAmountWithRebate).collect(Collectors.toList());
        return FunctionTools.calcIRR(totalPrincipal, stagePlanAmounts);
    }

    public static BigDecimal calcRealAnnualFeeRate(List<TrialStagePlan> resultPlans) {
        int totalPrincipal = resultPlans.stream().mapToInt(TrialStagePlan::getPrincipal).sum();
        List<Integer> stagePlanAmounts = resultPlans.stream()
                .sorted(Comparator.comparing(TrialStagePlan::getStageNo))
                .map(TrialStagePlan::getTotalAmount).collect(Collectors.toList());
        return FunctionTools.calcIRR(totalPrincipal, stagePlanAmounts);
    }


    private static BigDecimal calcIrrByDay(LoanTrialBo loanTrialBo, List<TrialStagePlan> trialStagePlansAndAdjust) {
        Map<Date, Integer> planInfoMap = trialStagePlansAndAdjust.stream()
                .collect(Collectors.toMap(TrialStagePlan::getRepaymentDate, TrialStagePlan::getTotalAmount));
        return FunctionTools.calcIRRByDay(loanTrialBo.getPrincipal(), loanTrialBo.getLendDate(), planInfoMap);
    }


    private static void amcConfigToSubWarranty(LoanTrialBo loanTrialBo) {
        if (loanTrialBo.getAccountingConfigBo() != null && loanTrialBo.getAccountingConfigBo().isAmcFeeMode()) {
            if (CalcPlanService.existWarrantyFee(loanTrialBo.getLendRule())) {
                // 存在保费时，将AMC模式转化为双保费模式进行计算
                CjjClientPreconditions.checkArgument(org.apache.commons.lang3.BooleanUtils.isNotTrue(loanTrialBo.getLendRule().getUseDoubleGuarantee()), ErrorCode.ERR_CONFIG_AMC_AND_SUB_WARRANTY.getValue());
                loanTrialBo.getLendRule().setUseDoubleGuarantee(true);
                loanTrialBo.getLendRule().setDoubleGuaranteeFeePointcut(FunctionTools.multiply100(loanTrialBo.getAccountingConfigBo().getAmcFeePointCut()));
            }
        }
    }

    private void transferAmcFee(LoanTrialBo loanTrialBo, LoanTrialResp loanTrialResp) {
        if (loanTrialBo.getAccountingConfigBo() != null && loanTrialBo.getAccountingConfigBo().isAmcFeeMode()) {
            if (CalcPlanService.existWarrantyFee(loanTrialBo.getLendRule())) {
                // 保1赋值为保费，保2赋值为AMC
                doubleWarrantyToAmcFee(loanTrialResp);
            } else {
                // 保费赋值为AMC
                warrantyToAmcFee(loanTrialResp);
            }
        }
    }

    private static void warrantyToAmcFee(LoanTrialResp loanTrialResp) {
        List<TrialStagePlan> trialStagePlans = loanTrialResp.getTrialStagePlans();
        trialStagePlans.forEach(trialStagePlan -> {
            // 保费金额赋值为AMC金额
            trialStagePlan.setAmcFee(trialStagePlan.getWarrantyFee());
            trialStagePlan.setOriginalAmcFee(trialStagePlan.getOriginalWarrantyFee());
            trialStagePlan.setCouponAmcFee(trialStagePlan.getCouponWarrantyFee());
            trialStagePlan.setAdjustAmcFee(trialStagePlan.getAdjustWarrantyFee());
            trialStagePlan.setSchdTotRebateAmcFee(trialStagePlan.getSchdTotRebateWarrantyFee());
            // 保费金额置0
            trialStagePlan.setWarrantyFee(0);
            trialStagePlan.setOriginalWarrantyFee(0);
            trialStagePlan.setCouponWarrantyFee(0);
            trialStagePlan.setAdjustWarrantyFee(0);
            trialStagePlan.setSchdTotRebateWarrantyFee(0);
        });
        loanTrialResp.setTotalWarrantyFee(trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getWarrantyFee())).sum());
        loanTrialResp.setTotalAmcFee(trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getAmcFee())).sum());
    }
    private static void doubleWarrantyToAmcFee(LoanTrialResp loanTrialResp) {
        List<SubTrialStagePlan> subTrialStagePlans = loanTrialResp.getSubTrialStagePlans();
        List<TrialStagePlan> trialStagePlans = loanTrialResp.getTrialStagePlans();
        trialStagePlans.forEach(trialStagePlan -> {
            SubTrialStagePlan subTrialStagePlan = subTrialStagePlans.stream().filter(e -> e.getStageNo().equals(trialStagePlan.getStageNo())).findFirst().orElseThrow(CjjClientException::new);
            // 保1金额赋值为主保费
            trialStagePlan.setWarrantyFee(subTrialStagePlan.getSchdTotalGuarFeeIn());
            trialStagePlan.setOriginalWarrantyFee(subTrialStagePlan.getOrigSchdGuarFeeIn());
            trialStagePlan.setCouponWarrantyFee(subTrialStagePlan.getCoupGuarFeeIn());
            trialStagePlan.setAdjustWarrantyFee(subTrialStagePlan.getAdjGuarFeeIn());
            trialStagePlan.setSchdTotRebateWarrantyFee(subTrialStagePlan.getRebateGuarFeeIn());
            // 保2金额赋值为AMC金额
            trialStagePlan.setAmcFee(subTrialStagePlan.getSchdTotalGuarFeeOut());
            trialStagePlan.setOriginalAmcFee(subTrialStagePlan.getOrigSchdGuarFeeOut());
            trialStagePlan.setCouponAmcFee(subTrialStagePlan.getCoupGuarFeeOut());
            trialStagePlan.setAdjustAmcFee(subTrialStagePlan.getAdjGuarFeeOut());
            trialStagePlan.setSchdTotRebateAmcFee(subTrialStagePlan.getRebateGuarFeeOut());
        });
        loanTrialResp.setSubTrialStagePlans(null);
        loanTrialResp.setTotalWarrantyFee(trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getWarrantyFee())).sum());
        loanTrialResp.setTotalAmcFee(trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getAmcFee())).sum());
    }



    private static int calcLendDays(LoanTrialBo loanTrialBo, LoanTrialResp loanTrialResp) {
        Date lastRepayDate = loanTrialResp.getTrialStagePlans().stream()
                .map(TrialStagePlan::getRepaymentDate)
                .max(Comparator.naturalOrder()).orElseThrow(CjjServerException::new);
        return DateUtil.getDaysBetween(loanTrialBo.getLendDate(), lastRepayDate);
    }

    /**
     * 补充信息
     * @param loanTrialBo 试算bo
     * @param realRate 实际年化
     * @param realRateWithRebateAmount 实际年化-扣掉返利
     * @return 借款扩展信息
     */
    private static LendConfigs buildRate(LoanTrialBo loanTrialBo, BigDecimal realRate, BigDecimal realRateWithRebateAmount) {
        LendConfigs lendConfigs = loanTrialBo.getLoanConfigs().getLendConfigs();
        if (lendConfigs == null) {
            lendConfigs = new LendConfigs();
        }
        lendConfigs.setRealAnnualFeeRate(realRate);
        lendConfigs.setRealRateWithRebateAmount(realRateWithRebateAmount);
        if (LendTrialSceneEnum.LEND_INCOME.name().equals(loanTrialBo.getLendTrialScene()) && CollectionUtils.isNotEmpty(loanTrialBo.getBankStagePlans())) {
            List<TrialStagePlan> bankPlans = loanTrialBo.getBankStagePlans().stream().map(bankStagePlan -> TrialStagePlan.builder()
                    .stageNo(bankStagePlan.getStageNo())
                    .principal(bankStagePlan.getPrincipal())
                    .interest(bankStagePlan.getInterest())
                    .warrantyFee(bankStagePlan.getWarrantyFee())
                    .repaymentDate(bankStagePlan.getRepaymentDate())
                    .build()).collect(Collectors.toList());
            BigDecimal realFundRate = calcRealAnnualFeeRate(bankPlans);
            lendConfigs.setRealFundRate(realFundRate);
        }
        // AMC赋值
        if (loanTrialBo.getAccountingConfigBo() != null) {
            lendConfigs.setAmcFeeMode(loanTrialBo.getAccountingConfigBo().isAmcFeeMode());
            lendConfigs.setAmcFeePointCut(loanTrialBo.getAccountingConfigBo().getAmcFeePointCut());
        }
        // 保费配置
        lendConfigs.setExistWarrantyFee(CalcPlanService.existWarrantyFee(loanTrialBo.getLendRule()));
        if (loanTrialBo.getLendRule() != null) {
            lendConfigs.setUseDoubleGuarantee(BooleanUtils.isTrue(loanTrialBo.getLendRule().getUseDoubleGuarantee()));
            BigDecimal doubleGuaranteeFeePointcut = FunctionTools.divide100(loanTrialBo.getLendRule().getDoubleGuaranteeFeePointcut());
            lendConfigs.setDoubleWarrantyPointcut(doubleGuaranteeFeePointcut);
        }
        return lendConfigs;
    }

    // 是否包含子成分
    private static boolean containsSubComponents(LoanTrialBo loanTrialBo) {
        return loanTrialBo.getLendRule() != null && org.apache.commons.lang3.BooleanUtils.toBoolean(loanTrialBo.getLendRule().getUseDoubleGuarantee());
    }

}
