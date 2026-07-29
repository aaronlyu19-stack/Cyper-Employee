package cn.caijiajia.feecalculator.service.v2.loantrial;

import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.resp.WarrantyFeeRateResp;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.CalcTrialPlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanDetail;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.lendtrial.WarrantyFeeService;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import cn.caijiajia.feecalculator.service.v2.method.RepayMethodFactory;
import cn.caijiajia.feecalculator.service.v2.method.RepayMethodService;
import cn.caijiajia.fundconfig.common.constant.lendrule.RechargeTypeEnum;
import cn.caijiajia.fundconfig.common.constant.lendrule.RepayDayRelationToGuestEnum;
import cn.caijiajia.fundconfig.common.constant.lendrule.RepayDayTypeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.lendrule.RepayDaySetOfMonthEndConfig;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author yinjiaqi
 * @Date 2020/5/20 00:18
 */
@Service
public class CalcPlanService {

    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private RepayMethodFactory repayMethodFactory;

    public List<TrialStagePlan> getTrialStagePlans(LoanTrialBo loanTrialBo) {
        // 资方计划，放款回灌或需调用资方试算时才有值
        List<TrialStagePlan> trialStagePlans;
        if (isRecharge(loanTrialBo.getLendRule())) {
            List<BankStagePlan> bankStagePlans = getBankStagePlans(loanTrialBo);
            if (CollectionUtils.isNotEmpty(bankStagePlans)) {
                trialStagePlans = getSyncPlans(loanTrialBo, bankStagePlans);
            } else {
                trialStagePlans = getCalcPlans(loanTrialBo);
            }
        }else {
            trialStagePlans = getCalcPlans(loanTrialBo);
        }
        repayDayWithTimeAtStartOfDay(trialStagePlans);
        return trialStagePlans;
    }

    private void repayDayWithTimeAtStartOfDay(List<TrialStagePlan> trialStagePlans) {
        trialStagePlans.forEach(trialStagePlan -> {
            trialStagePlan.setRepaymentDate(new DateTime(trialStagePlan.getRepaymentDate()).withTimeAtStartOfDay().toDate());
        });
    }

    public List<TrialPlanDetail> calcTrialPlans(LoanTrialBo loanTrialBo, BigDecimal annualFeeRate) {
        RepayMethodService repayMethodService = repayMethodFactory.getRepayMethodFactory(loanTrialBo.getProductGroup(), loanTrialBo.getProductSub());
        String adjustmentRule = getAdjustmentRule(loanTrialBo);
        // 计算本息
        return repayMethodService.trialPlans(CalcTrialPlanBo.builder()
                .annualFeeRate(annualFeeRate)
                .principal(loanTrialBo.getPrincipal())
                .stage(loanTrialBo.getTotalStage())
                .lendDate(loanTrialBo.getLendDate())
                .accountConfig(loanTrialBo.getAccountConfig())
                .adjustmentRules(adjustmentRule)
                .build());
    }

    public String getAdjustmentRule(LoanTrialBo loanTrialBo) {
        if (loanTrialBo.getProduct() == null || loanTrialBo.getProduct().adjustmentRules == null) {
            return null;
        }
        return loanTrialBo.getProduct().adjustmentRules.name();
    }

    public List<TrialStagePlan> getCalcPlans(LoanTrialBo loanTrialBo) {
        List<TrialPlanDetail> trialPlanDetails;
        // 计算保费
        Map<Integer, Integer> calcWarrantyFeeMap = Maps.newHashMap();
        if (existWarrantyFee(loanTrialBo.getLendRule())) {
            // 计算本息,有保费时，按资金成本计算本息
            trialPlanDetails = calcTrialPlans(loanTrialBo, loanTrialBo.getCapitalIRR());
            calcWarrantyFeeMap = calcWarrantyFee(loanTrialBo, trialPlanDetails, loanTrialBo.getLendRule());
            // 账单制走新公式计算保费
//            if (isBill(loanTrialBo.getProductGroup())) {
//                // 计算保费（新）
//                calcWarrantyFeeMap = calcWarrantyFee(loanTrialBo, trialPlanDetails, loanTrialBo.getLendRule());
//            } else {
//                // 计算保费（旧）
//                calcWarrantyFeeMap = calcWarrantyFee(loanTrialBo);
//            }
        } else {
            trialPlanDetails = calcTrialPlans(loanTrialBo, loanTrialBo.getCalcAnnualFeeRate());
        }
        List<TrialStagePlan> mergeWarrantyFee = mergePlanWarrantyFee(trialPlanDetails, calcWarrantyFeeMap);
        // 计算每期还款日
        return reCalcPlanRepaymentDate(mergeWarrantyFee, loanTrialBo);
    }


    public List<BankStagePlan> getBankStagePlans(LoanTrialBo loanTrialBo) {
        List<BankStagePlan> bankStagePlans = Lists.newArrayList();
        // 资方回灌
        if (isRecharge(loanTrialBo.getLendRule())) {
            // 回灌类且外部传参
            if (CollectionUtils.isNotEmpty(loanTrialBo.getBankStagePlans())) {
                bankStagePlans = Lists.newArrayList();
                bankStagePlans.addAll(loanTrialBo.getBankStagePlans());
            } else if (fundTrialFlag(loanTrialBo.getLendRule())) {
                bankStagePlans = bankGateWayClient.queryStageOrderTrialInfo(loanTrialBo);
                CjjClientPreconditions.checkArgument(CollectionUtils.isNotEmpty(bankStagePlans));
                int sumPrincipal = bankStagePlans.stream().mapToInt(BankStagePlan::getPrincipal).sum();
                if (sumPrincipal != loanTrialBo.getPrincipal()) {
                    LogMonitorUtils.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_DOCKING_ERROR,"试算返回本金与总本金不一致", loanTrialBo);
                }
            }
        }
        return bankStagePlans;
    }

    /**
     * 是否调用资方试算
     * @param lendRule
     * @return
     */
    public static boolean fundTrialFlag(LendRule lendRule){
        if (lendRule == null) {
            return false;
        } else {
            return BooleanUtils.isTrue(lendRule.getCapitalLendTrial());
        }
    }

    public static boolean isRecharge(LendRule lendRule) {
        if (lendRule == null || lendRule.getRepayPlanConfig() == null) {
            return false;
        }
        // 是否回灌
        RechargeTypeEnum rechargeTypeEnum = lendRule.getRepayPlanConfig().getRechargeType();
        return RechargeTypeEnum.PRINCIPAL_INTEREST_RECHARGE.equals(rechargeTypeEnum) || RechargeTypeEnum.ALL_RECHARGE.equals(rechargeTypeEnum);
    }

    public static boolean isAllRecharge(LendRule lendRule) {
        if (lendRule == null || lendRule.getRepayPlanConfig() == null) {
            return false;
        }
        // 是否全回灌
        return RechargeTypeEnum.ALL_RECHARGE.equals(lendRule.getRepayPlanConfig().getRechargeType());
    }

    public static cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum getRechargeType(LendRule lendRule) {
        if (lendRule == null || lendRule.getRepayPlanConfig() == null || lendRule.getRepayPlanConfig().getRechargeType() == null) {
            return null;
        }
        switch (lendRule.getRepayPlanConfig().getRechargeType()) {
            case NO_RECHARGE:
                return cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum.NORMAL;
            case PRINCIPAL_INTEREST_RECHARGE:
                return cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum.PF_RECHARGE;
            case ALL_RECHARGE:
                return cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum.ALL_RECHARGE;
            default:
                return null;
        }
    }

    private List<TrialStagePlan> reCalcPlanRepaymentDate(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo) {
        ProductGroup productGroup = loanTrialBo.getProductGroup();
        LendRule lendRule = loanTrialBo.getLendRule();
        // 账单制产品不重算还款日
        if (isBill(productGroup)) {
            return trialStagePlans;
        } else {
            boolean needDealMonthEnd = needDealMonthEnd(loanTrialBo);
            return trialStagePlans.stream().map(trialStagePlan -> {
                Date repaymentDate = trialStagePlan.getRepaymentDate();
                if(needDealMonthEnd) {
                    //月末还款日处理
                    repaymentDate = calMonthEndRepayDate(loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd(), repaymentDate);
                }
                repaymentDate = calcRepaymentDate(lendRule, repaymentDate);
                TrialStagePlan newPlans = new TrialStagePlan();
                BeanCopyUtil.copy(trialStagePlan, newPlans);
                newPlans.setRepaymentDate(repaymentDate);
                return newPlans;
            }).collect(Collectors.toList());
        }
    }

    public static boolean isBill(ProductGroup productGroup) {
        return productGroup != null && BooleanUtils.isTrue(productGroup.productGroupType == ProductGroupType.Z);
    }

    private Date calcRepaymentDate(LendRule lendRule, Date repaymentDate) {
        if (earlierRepayDay(lendRule)) {
            repaymentDate = new DateTime(repaymentDate).minusDays(1).toDate();
        }
        return repaymentDate;
    }

    private boolean earlierRepayDay(LendRule lendRule) {
        return lendRule != null && lendRule.getRepayPlanConfig() != null &&
                lendRule.getRepayPlanConfig().getRepayDayRelationToGuest() == RepayDayRelationToGuestEnum.ADVANCE_ONE_DAY;
    }

    private List<TrialStagePlan> getSyncPlans(LoanTrialBo loanTrialBo, List<BankStagePlan> bankStagePlans) {
        CjjClientPreconditions.checkNotNull(loanTrialBo.getLendRule());
        CjjClientPreconditions.checkNotNull(loanTrialBo.getLendRule().getRepayPlanConfig());
        List<TrialPlanDetail> trialPlanDetails = transformTrialPlansByBank(bankStagePlans);

        Map<Integer, Integer> realPerWarrantyFeeMap = Maps.newHashMap();
        if (BooleanUtils.isTrue(loanTrialBo.getLendRule().getRepayPlanConfig().getContainWarrantyFee())) {
            RechargeTypeEnum rechargeTypeEnum = loanTrialBo.getLendRule().getRepayPlanConfig().getRechargeType();
            if (RechargeTypeEnum.ALL_RECHARGE == rechargeTypeEnum && CollectionUtils.isNotEmpty(bankStagePlans)) {
                bankStagePlans.forEach(bankStagePlan -> realPerWarrantyFeeMap.put(bankStagePlan.getStageNo(), bankStagePlan.getWarrantyFee()));
            } else {
                // 数禾计算保费(新) // 为防止双写差异，先继续按原有保费公式实现
//                Map<Integer, Integer> calcWarrantyFeeMap = calcWarrantyFee(loanTrialBo, trialPlanDetails, lendRule.getRepayPlanConfig(), productSub);
                // 数禾计算保费(旧)
                Map<Integer, Integer> calcWarrantyFeeMap = getWarrantyFeeAndSync(loanTrialBo, bankStagePlans);
                realPerWarrantyFeeMap.putAll(calcWarrantyFeeMap);
            }
        }

        List<TrialStagePlan> planAndWarrantyFee = mergePlanWarrantyFee(trialPlanDetails, realPerWarrantyFeeMap);
        return reCalcPlanRepaymentDate(planAndWarrantyFee, loanTrialBo);
    }

    /**
     * 计算保费（旧）
     * @param loanTrialBo
     * @return 担保费 = 总本金 * 每期担保费费率
     */
    private static Map<Integer, Integer> calcWarrantyFee(LoanTrialBo loanTrialBo) {
        Map<Integer, Integer> perStageWarrantyFee = Maps.newHashMap();
        if (existWarrantyFee(loanTrialBo.getLendRule())) {
            CjjClientPreconditions.checkNotNull(loanTrialBo.getLendRule());
            perStageWarrantyFee = getPerStageWarrantyFee(loanTrialBo);
        }
        return perStageWarrantyFee;
    }

    // 计算本息回灌时分期保费
    private Map<Integer, Integer> getWarrantyFeeAndSync(LoanTrialBo loanTrialBo, List<BankStagePlan> bankStagePlans) {

        List<TrialStagePlan> totalStagePlans = getCalcPlans(loanTrialBo);

        Map<Integer, TrialStagePlan> trialPlanDetailMap = totalStagePlans.stream().collect(Collectors.toMap(TrialStagePlan::getStageNo, trialStagePlan -> trialStagePlan, (key1, key2) -> key2));

        Map<Integer, Integer> perWarrantyFeeMap = Maps.newHashMap();
        bankStagePlans.forEach(bankStagePlan -> {
            TrialStagePlan totalPlanDetail = trialPlanDetailMap.get(bankStagePlan.getStageNo());
            int changePrincipal = IntegerUtil.subtract(totalPlanDetail.getPrincipal(),bankStagePlan.getPrincipal());
            int changeFee = IntegerUtil.subtract(totalPlanDetail.getInterest(),bankStagePlan.getInterest());
            int changeTotalAmount = changePrincipal + changeFee;
            int changeWarrantyFee = calcChangeWarrantyFee(totalPlanDetail.getWarrantyFee(), changeTotalAmount);
            int realWarranty = IntegerUtil.plusAll(totalPlanDetail.getWarrantyFee(), changeWarrantyFee);
            perWarrantyFeeMap.put(bankStagePlan.getStageNo(), realWarranty);

        });
        return perWarrantyFeeMap;
    }

    private int calcChangeWarrantyFee(Integer warrantyFee, int changeTotalAmount) {
        int changeWarrantyFee;
        int originalWarrantyFee = IntegerUtil.nullToZeroInt(warrantyFee);
        if (changeTotalAmount < originalWarrantyFee) {
            changeWarrantyFee = -changeTotalAmount;
        } else {
            changeWarrantyFee = -originalWarrantyFee;
        }
        return changeWarrantyFee;
    }

    private static Map<Integer, Integer> getPerStageWarrantyFee(LoanTrialBo loanTrialBo) {

        Map<Integer, Integer> map = Maps.newHashMap();

        BigDecimal principal = BigDecimal.valueOf(loanTrialBo.getPrincipal());
        // 倍数
        BigDecimal multiple = BigDecimal.valueOf(1);

        BigDecimal calcWarrantyFeeLimit = loanTrialBo.getCalcAnnualFeeRate();
        WarrantyFeeRateResp warrantyFeeRateResp = WarrantyFeeService.getWarrantyFeeRate(loanTrialBo.getCapitalIRR(),
                calcWarrantyFeeLimit, multiple, BigDecimal.valueOf(loanTrialBo.getTotalStage()));
        for (int stage = 1; stage < loanTrialBo.getTotalStage() + 1; stage++) {
            // 保费费率
            BigDecimal warrantyFeeRate;
            if (stage == 1) {
                // 首期保费费率
                warrantyFeeRate = warrantyFeeRateResp.getFirstWarrantyFeeRate();
            } else {
                // 余期保费费率
                warrantyFeeRate = warrantyFeeRateResp.getRemainingWarrantyFeeRate();
            }
            Integer warrantyFee = principal.multiply(warrantyFeeRate).setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
            map.put(stage, warrantyFee);
        }
        return map;
    }

    public static boolean existWarrantyFee(LendRule lendRule) {
        if (lendRule == null) {
            return false;
        }
        return lendRule.getRepayPlanConfig() != null && BooleanUtils.isTrue(lendRule.getRepayPlanConfig().getContainWarrantyFee());
    }

    private List<TrialStagePlan> mergePlanWarrantyFee(List<TrialPlanDetail> principalAndInterestPlans, Map<Integer, Integer> perStageWarrantyFee) {
        return principalAndInterestPlans.stream().map(principalAndInterest -> {
            Integer warrantyFee = perStageWarrantyFee.get(principalAndInterest.getStageNo());

            TrialStagePlan trialStagePlan = new TrialStagePlan();
            BeanCopyUtil.copy(principalAndInterest, trialStagePlan);
            trialStagePlan.setStageNo(principalAndInterest.getStageNo());
            trialStagePlan.setOriginalPrincipal(principalAndInterest.getPrincipal());
            trialStagePlan.setOriginalInterest(principalAndInterest.getInterest());
            trialStagePlan.setOriginalWarrantyFee(warrantyFee);
            trialStagePlan.setWarrantyFee(warrantyFee);
            return trialStagePlan;
        }).collect(Collectors.toList());
    }

    private List<TrialPlanDetail> transformTrialPlansByBank(List<BankStagePlan> bankStagePlans) {
        return bankStagePlans.stream().map(bankStagePlan -> {
            TrialPlanDetail trialPlanDetail = new TrialPlanDetail();
            trialPlanDetail.setStageNo(bankStagePlan.getStageNo());
            trialPlanDetail.setPrincipal(bankStagePlan.getPrincipal());
            trialPlanDetail.setInterest(bankStagePlan.getInterest());
            trialPlanDetail.setRepaymentDate(bankStagePlan.getRepaymentDate());
            return trialPlanDetail;
        }).collect(Collectors.toList());
    }

    /**
     * 计算保费（新）
     * @param loanTrialBo
     * @param trialPlanDetailList
     * @param lendRule
     * @return  每期担保费 = 每期总金额(用户定价) - 每期总金额(资金成本)
     */
    private Map<Integer, Integer> calcWarrantyFee(LoanTrialBo loanTrialBo, List<TrialPlanDetail> trialPlanDetailList, LendRule lendRule) {
        if (!existWarrantyFee(lendRule)) {
            return Maps.newHashMap();
        }
        // 按用户定价计算总金额
        List<TrialPlanDetail> totalPlanDetails = calcTrialPlans(loanTrialBo, loanTrialBo.getCalcAnnualFeeRate());

        return calcWarrantyFeeMap(loanTrialBo.getTotalStage(), trialPlanDetailList, totalPlanDetails);
    }

    /**
     * 计算分期保费
     *
     * @param totalStage                接口总期数
     * @param principalAndInterestPlans 本息成分
     * @param totalPlanDetails          总成分
     * @return 每期保费金额
     */
    private Map<Integer, Integer> calcWarrantyFeeMap(int totalStage, List<TrialPlanDetail> principalAndInterestPlans, List<TrialPlanDetail> totalPlanDetails) {
        Map<Integer, Integer> perWarrantyFeeMap = Maps.newHashMap();
        for (int stage = 1; stage <= totalStage; stage++) {
            TrialPlanDetail principalAndInterest = findTrialPlanDetailByStage(principalAndInterestPlans,stage);
            TrialPlanDetail totalPlan = findTrialPlanDetailByStage(totalPlanDetails,stage);
            int perWarrantyFee = Integer.max(totalPlan.getAmount() - principalAndInterest.getAmount(), 0);
            perWarrantyFeeMap.put(stage, perWarrantyFee);
        }
        return perWarrantyFeeMap;
    }

    private TrialPlanDetail findTrialPlanDetailByStage(List<TrialPlanDetail> principalAndInterestPlans,int stage) {
        return principalAndInterestPlans.stream().filter(trialPlanDetail -> trialPlanDetail.getStageNo().equals(stage)).findFirst().get();
    }


    /**
     * 月末放款日期处理
     */
    private Date calMonthEndRepayDate(RepayDaySetOfMonthEndConfig monthEndConfig, Date originalRepayDate) {
        return new DateTime(originalRepayDate).withDayOfMonth(monthEndConfig.getRepayDay()).toDate();
    }

    /**
     * 判断是否需要月末放款处理
     */
    public static boolean needDealMonthEnd(LoanTrialBo loanTrialBo){
        // 账单制不支持月末放款调息
        if (isBill(loanTrialBo.getProductGroup())) {
            return false;
        }
        if(loanTrialBo.getAccountingProcess() != null && loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd() != null){
            RepayDaySetOfMonthEndConfig monthEndConfig = loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd();
            if(RepayDayTypeEnum.DAY2DAY_ME == monthEndConfig.getType()) {
                if(!CalcPlanService.existWarrantyFee(loanTrialBo.getLendRule())) {
                    //无保费，抛出异常
                    throw new CjjClientException(ErrorCode.ERR_LEND_CONFIG.getCode(), ErrorCode.ERR_LEND_CONFIG.getValue());
                }
                //放款日期
                int lendDay = new DateTime(loanTrialBo.getLendDate()).getDayOfMonth();
                return monthEndConfig.getLoanDay().contains(lendDay);
            }
        }
        return false;
    }



}
