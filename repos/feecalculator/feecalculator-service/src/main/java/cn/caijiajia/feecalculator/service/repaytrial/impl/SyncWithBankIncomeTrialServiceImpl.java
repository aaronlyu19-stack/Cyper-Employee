package cn.caijiajia.feecalculator.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.repay.BankStagePlan;
import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeDetailByDeduct;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeOrderTrial;
import cn.caijiajia.feecalculator.common.resp.repay.IncomePlanTrial;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import cn.caijiajia.feecalculator.service.repaytrial.IncomeTrialService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepaySparkingValidationService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-05-08 13:51
 */
@Service
@Slf4j
public class SyncWithBankIncomeTrialServiceImpl implements IncomeTrialService {

    @Autowired
    private RepaySparkingValidationService repaySparkingValidationService;

    @Autowired
    private Configs configs;

    private static final List<ComponentsEnum> REPAY_COMPONENTS_LIST = Lists.newArrayList(ComponentsEnum.PRINCIPAL
            , ComponentsEnum.FEE
            , ComponentsEnum.WARRANTY_FEE
            , ComponentsEnum.EARLY_SETTLE_FEE
            , ComponentsEnum.LATE_FEE
            , ComponentsEnum.INTEREST
            , ComponentsEnum.COMPOUND_INTEREST
            , ComponentsEnum.AMOUNT
    );

    /**
     * 资方回灌试算
     */
    @Override
    public List<IncomeDetailByDeduct> incomeTrial(IncomeTrialReq incomeTrialReq, Map<String, RepayTrialOrder> originalOrderMap) {
        List<IncomeDetailByDeduct> incomeDetailByDeductList = Lists.newArrayList();

        incomeTrialReq.getIncomeTrialByDeducts().forEach(incomeTrialByDeduct -> {

            List<IncomeOrderTrial> incomeOrderTrials = Lists.newArrayList();

            List<RepayTrialOrder> repayStageOrders = incomeTrialReq.getRepayStageOrders();
            repayStageOrders.forEach(order -> {
                IncomeOrderTrial incomeOrderTrial = incomeOrderTrial(order, incomeTrialByDeduct.getRepayAmount());
                incomeOrderTrials.add(incomeOrderTrial);
            });

            IncomeDetailByDeduct incomeDetail = new IncomeDetailByDeduct();
            incomeDetail.setIncomeSerial(incomeTrialByDeduct.getIncomeSerial());
            incomeDetail.setBizSerial(incomeTrialByDeduct.getBizSerial());
            incomeDetail.setIncomeOrderTrials(incomeOrderTrials);
            incomeDetail.setCouponUseAmount(0);

            incomeDetailByDeductList.add(incomeDetail);
        });

        return incomeDetailByDeductList;
    }


    private IncomeOrderTrial incomeOrderTrial(RepayTrialOrder repayTrialOrder, Integer repayAmount){
        List<OrdersInfo.PlanInfo> originalPlanList = repayTrialOrder.getOriginalStagePlans();
        List<BankStagePlan> afterIncomeBankStagePlans = repayTrialOrder.getBankStagePlans();
        //本次还款的分期
        List<RepayTrialPlan> repayStagePlans = repayTrialOrder.getRepayStagePlans();

        //入账后资方的分期明细
        Map<Integer, BankStagePlan> afterIncomeBankStagePlanMap = afterIncomeBankStagePlans.stream()
                .collect(Collectors.toMap(BankStagePlan::getStageNo, planBo -> planBo, (key1, key2) -> key2));
        //入账时，资方入账成分金额明细
        Map<Integer, BankStagePlan> bankRepayPlanMap = repayTrialOrder.getBankRepayPlans().stream()
                .collect(Collectors.toMap(BankStagePlan::getStageNo, planBo -> planBo, (key1, key2) -> key2));

        //入账后
        List<Integer> bankPlanStages = afterIncomeBankStagePlans.stream().map(BankStagePlan::getStageNo).collect(Collectors.toList());

        //资方缩期的分期，需要把分期的各个成分金额调减为0
        List<OrdersInfo.PlanInfo> bankNotExitPlan = getNotExistPlanInfos(originalPlanList, bankPlanStages);
        List<Integer> bankNotExitPlanNo = bankNotExitPlan.stream().map(OrdersInfo.PlanInfo::getStageNo).collect(Collectors.toList());

        //判断还款金额是否能覆盖回灌的金额
        boolean flag = isRepayAmountEqualBankIncomeAmount(repayTrialOrder, repayAmount);
        if(!flag) {
            boolean isEarlySettle = CollectionUtils.isNotEmpty(bankNotExitPlan);
            //处理入账后的分期明细和入账成分明细
            dealIncomeData(repayTrialOrder, afterIncomeBankStagePlanMap, bankRepayPlanMap, isEarlySettle);
        }

        Map<Integer, OrdersInfo.PlanInfo> originalPlanMap = originalPlanList.stream().
                collect(Collectors.toMap(OrdersInfo.PlanInfo::getStageNo, planInfo -> planInfo, (key1, key2) -> key2));

        //分期入账明细
        List<IncomePlanTrial> incomePlanTrialList = Lists.newArrayList();

        //本次还款的分期
        repayStagePlans.forEach(repayStagePlan -> {
            if(CollectionUtils.isNotEmpty(bankNotExitPlanNo) && bankNotExitPlanNo.contains(repayStagePlan.getStageNo())){
                return;
            }
            IncomePlanTrial incomePlanTrial = calculatePlanAdjustInfo(originalPlanMap.get(repayStagePlan.getStageNo())
                    , afterIncomeBankStagePlanMap.get(repayStagePlan.getStageNo()), bankRepayPlanMap.get(repayStagePlan.getStageNo()));
            incomePlanTrialList.add(incomePlanTrial);
        });

        if(CollectionUtils.isNotEmpty(bankNotExitPlan)){
            bankNotExitPlan.forEach(planInfo -> {
                IncomePlanTrial incomePlanTrial = calculatePlanAdjustInfo(planInfo, null, null);
                incomePlanTrialList.add(incomePlanTrial);
            });
        }

        return buildIncomeOrderTrial(repayTrialOrder, originalPlanList, incomePlanTrialList);
    }



    private IncomePlanTrial calculatePlanAdjustInfo(OrdersInfo.PlanInfo originalPlan, BankStagePlan bankStagePlan
            , BankStagePlan repayPlan){
        //originalPlan - 原始分期计划
        //bankStagePlans - 回灌试算时，资方入账后的分期计划
        //bankRepayPlans - 资方入账成分明细，传入成分还款金额

        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newHashMap();
        if(bankStagePlan == null){
            //缩期，直接把原始分期各个成分都调成0
            REPAY_COMPONENTS_LIST.forEach(componentsEnum -> {
                Integer preValue = getComponentAmount(originalPlan, componentsEnum);
                Integer preLeftValue = getComponentLeftAmount(originalPlan, componentsEnum);

                if(preValue != null && preLeftValue != null){
                    int postValue = 0;
                    int postLeftValue = 0;
                    int repayCouponDownValue = 0;
                    int repayCouponReverseValue = 0;
                    int reduceValue = preValue;
                    int repayValue = 0;

                    AdjustAmountInfoBo adjustAmountInfoBo = getAdjustAmountInfoBo(preValue, preLeftValue, postValue, postLeftValue, repayCouponDownValue, repayCouponReverseValue, reduceValue, repayValue, true);

                    if(adjustAmountInfoBo != null){
                        //成分属性公式校验
                        if(configs.getSparklingConfigs().isOrderV2SparklingRespFlag()) {
                            repaySparkingValidationService.validateAmount(adjustAmountInfoBo, originalPlan.getStagePlanNo(), componentsEnum.name());
                        }
                        adjustAmountInfoBoMap.put(componentsEnum, adjustAmountInfoBo);
                    }
                }
            });
        }else {
            Map<ComponentsEnum, BankStagePlan.ComponentAmount> bankComponentAmountMap = getBankComponentAmountMap(bankStagePlan);

            REPAY_COMPONENTS_LIST.forEach(componentsEnum -> {
                Integer preValue = getComponentAmount(originalPlan, componentsEnum);
                Integer preLeftValue = getComponentLeftAmount(originalPlan, componentsEnum);

                if(preValue != null && preLeftValue != null){
                    BankStagePlan.ComponentAmount bankComponentAmount = bankComponentAmountMap.get(componentsEnum);
                    int postValue = bankComponentAmount == null ? 0 : bankComponentAmount.getAmount();
                    int postLeftValue = bankComponentAmount == null ? 0 : bankComponentAmount.getLeftAmount();
                    int repayCouponDownValue = 0;
                    int repayCouponReverseValue = 0;
                    int reduceValue = preValue - postValue;
                    int repayValue = 0;

                    if(repayPlan.getComponentAmountMap().containsKey(componentsEnum) && componentsEnum != ComponentsEnum.AMOUNT){
                        repayValue = repayPlan.getComponentAmountMap().get(componentsEnum).getRepayAmount();
                    }

                    AdjustAmountInfoBo adjustAmountInfoBo = getAdjustAmountInfoBo(preValue, preLeftValue
                            , postValue, postLeftValue, repayCouponDownValue, repayCouponReverseValue, reduceValue, repayValue, true);

                    if(adjustAmountInfoBo != null){
                        if(adjustAmountInfoBo.getPreValue() - adjustAmountInfoBo.getPostValue() !=
                                adjustAmountInfoBo.getPreLeftValue() - adjustAmountInfoBo.getPostLeftValue() - adjustAmountInfoBo.getRepayValue()
                                && componentsEnum != ComponentsEnum.AMOUNT) {
                            LogMonitorUtils.logMonitor(LogMonitorKeyEnum.BANK_INCOME_AMOUNT_NOT_MATCH);
                        }

                        //成分属性公式校验
                        if(configs.getSparklingConfigs().isOrderV2SparklingRespFlag()) {
                            repaySparkingValidationService.validateAmount(adjustAmountInfoBo, originalPlan.getStagePlanNo(), componentsEnum.name());
                        }
                        adjustAmountInfoBoMap.put(componentsEnum, adjustAmountInfoBo);
                    }
                }
            });
        }

        return getIncomePlanTrial(originalPlan, adjustAmountInfoBoMap);
    }

    private IncomePlanTrial getIncomePlanTrial(OrdersInfo.PlanInfo originalPlan, Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap) {
        int amount = adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT).getPostValue();
        int leftAmount = adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT).getPostLeftValue();
        int repayAmount = adjustAmountInfoBoMap.values().stream().mapToInt(AdjustAmountInfoBo::getRepayValue).sum();

        adjustAmountInfoBoMap.get(ComponentsEnum.AMOUNT).setRepayValue(repayAmount);

        IncomePlanTrial incomePlanTrial = new IncomePlanTrial();
        incomePlanTrial.setStagePlanNo(originalPlan.getStagePlanNo());
        incomePlanTrial.setStageNo(originalPlan.getStageNo());
        incomePlanTrial.setAmount(amount);
        incomePlanTrial.setLeftAmount(leftAmount);
        incomePlanTrial.setRepayAmount(repayAmount);
        incomePlanTrial.setAdjustAmountInfoBo(adjustAmountInfoBoMap);
        return incomePlanTrial;
    }

    private Map<ComponentsEnum, BankStagePlan.ComponentAmount> getBankComponentAmountMap(BankStagePlan bankStagePlan) {
        Map<ComponentsEnum, BankStagePlan.ComponentAmount>  bankComponentAmountMap = bankStagePlan.getComponentAmountMap();
        //资方成分中未包含AMOUNT成分，内部计算
        if (!bankComponentAmountMap.containsKey(ComponentsEnum.AMOUNT)) {
            int amount = bankComponentAmountMap.values().stream().mapToInt(BankStagePlan.ComponentAmount::getAmount).sum();
            int leftAmount = bankComponentAmountMap.values().stream().mapToInt(BankStagePlan.ComponentAmount::getLeftAmount).sum();

            BankStagePlan.ComponentAmount componentAmount = new BankStagePlan.ComponentAmount();
            componentAmount.setAmount(amount);
            componentAmount.setLeftAmount(leftAmount);
            bankComponentAmountMap.put(ComponentsEnum.AMOUNT, componentAmount);
        }
        return bankComponentAmountMap;
    }



    private boolean isRepayAmountEqualBankIncomeAmount(RepayTrialOrder repayTrialOrder, Integer repayAmount) {
        //资方入账金额
        int bankRepayAmount = repayTrialOrder.getBankRepayPlans()
                .stream()
                .mapToInt(bankStagePlan -> bankStagePlan.getComponentAmountMap().values()
                        .stream()
                        .mapToInt(BankStagePlan.ComponentAmount::getRepayAmount)
                        .sum())
                .sum();

        if (bankRepayAmount != repayAmount) {
            log.info("大地跨日入账场景，大地入账金额：{}，实际扣款金额：{}", bankRepayAmount, repayAmount);
        }
        return bankRepayAmount == repayAmount;
    }

    private void dealIncomeData(RepayTrialOrder repayTrialOrder, Map<Integer, BankStagePlan> afterIncomeBankStagePlanMap, Map<Integer, BankStagePlan> bankRepayPlanMap, boolean isEarlySettle) {
        if(isEarlySettle){
            //提前结清,缩期，用试算时的资方分期明细调账、入账
            repayTrialOrder.getBankRepayTrialPlans().forEach(repayTrialPlan -> {
                bankRepayPlanMap.put(repayTrialPlan.getStageNo(), repayTrialPlan);
                //repayTrialPlan为各个成分还款金额，以还款金额作为应收，剩余金额为0
                BankStagePlan bankStagePlan = BeanCopyUtil.depthCopy(repayTrialPlan, BankStagePlan.class);
                bankStagePlan.getComponentAmountMap()
                        .values()
                        .forEach(componentAmount -> {
                            componentAmount.setAmount(componentAmount.getRepayAmount());
                            componentAmount.setLeftAmount(0);
                        });
                afterIncomeBankStagePlanMap.put(bankStagePlan.getStageNo(), bankStagePlan);
            });
        }else {
            //非提前结清
            repayTrialOrder.getRepayStagePlans().forEach(repayPlan -> {
                Map<Integer, BankStagePlan> repayTrialBankPlanMap = repayTrialOrder.getBankRepayTrialPlans().stream()
                        .collect(Collectors.toMap(BankStagePlan::getStageNo, planBo -> planBo, (key1, key2) -> key2));
                BankStagePlan repayTrialBankPlan = repayTrialBankPlanMap.get(repayPlan.getStageNo());
                //还款金额
                bankRepayPlanMap.put(repayPlan.getStageNo(), repayTrialBankPlan);

                Map<Integer, BankStagePlan> preBankPlanMap = repayTrialOrder.getPreBankPlans().stream()
                        .collect(Collectors.toMap(BankStagePlan::getStageNo, planBo -> planBo, (key1, key2) -> key2));
                BankStagePlan preBankPlan = preBankPlanMap.get(repayPlan.getStageNo());

                preBankPlan.getComponentAmountMap().forEach(((componentsEnum, componentAmount) -> {
                    //成分还款金额
                    int repayAmount = 0;
                    if(repayTrialBankPlan.getComponentAmountMap().containsKey(componentsEnum)) {
                        repayAmount = repayTrialBankPlan.getComponentAmountMap().get(componentsEnum).getRepayAmount();
                    }

                    if(repayAmount > componentAmount.getAmount()){
                        throw new CjjClientException(ErrorCode.ERR_COMPONENT_REPAY_AMOUNT.getCode()
                                , String.format("成分还款金额大于应收金额, 分期号：%s，应收金额：%s，还款金额：s%", repayPlan.getStagePlanNo(), componentAmount.getAmount(), repayAmount));
                    }
                    componentAmount.setLeftAmount(componentAmount.getAmount() - repayAmount);
                }));

                afterIncomeBankStagePlanMap.put(repayPlan.getStageNo(), preBankPlan);
            });
        }
    }
}
