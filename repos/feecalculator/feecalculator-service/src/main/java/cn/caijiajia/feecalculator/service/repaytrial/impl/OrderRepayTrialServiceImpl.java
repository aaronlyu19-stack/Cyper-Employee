package cn.caijiajia.feecalculator.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.req.repay.RepayStageOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepayStagePlan;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.StageOrderRepayTrial;
import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialMethod;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.base.Preconditions;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2019-05-06 09:56
 */
@Service
public class OrderRepayTrialServiceImpl implements RepayTrialMethod {

    @Autowired
    private Configs configs;

    /**
     * 订单制还款试算实现类
     *
     * @param repayTrialReq
     * @return
     */
    @Override
    public RepayTrialResp repayTrial(RepayTrialReq repayTrialReq) {

        //构建试算结果对象
        RepayTrialResp repayTrialResp = new RepayTrialResp();

        //构想订单试算列表
        List<StageOrderRepayTrial> stageOrderRepayTrials = Lists.newArrayList();

        //获取试算请求里面的订单列表
        List<RepayStageOrder> repayStageOrders = repayTrialReq.getRepayStageOrders();

        if (repayStageOrders == null) {
            return repayTrialResp;
        }


        for (RepayStageOrder stageOrder : repayStageOrders) {

            StageOrderRepayTrial orderRepayTrial = new StageOrderRepayTrial();

            // 筛选出LENDING/THIRD_PAYING状态分期并排序，以按照分期顺序调整
            List<RepayStagePlan> stagePlanList = filterAndSortStagePlans(stageOrder.getRepayStagePlans());

            //获取订单金额调整明细
            Map<ComponentsEnum, Integer> adjustedComponents = stageOrder.getAdjustedComponents();

            //(涉及分期)剩余待还总金额
            orderRepayTrial.setTotalAmount(stagePlanList.stream().mapToInt(RepayStagePlan::getLeftAmount).sum());

            //分期维度金额科目试算入口
            List<StageOrderRepayTrial.PlanRepayTrial> planRepayTrials = getPlanRepayTrial(stageOrder, stagePlanList, adjustedComponents);

            //分期试算结果
            orderRepayTrial.setPlanRepayTrialList(planRepayTrials);

            //本次试算订单应还总金额
            orderRepayTrial.setRepayAmount(planRepayTrials.stream().mapToInt(StageOrderRepayTrial.PlanRepayTrial::getAmount).sum());

            stageOrderRepayTrials.add(orderRepayTrial);
        }

        repayTrialResp.setStageOrderRepayTrials(stageOrderRepayTrials);

        return repayTrialResp;
    }


    /**
     * 筛选出LENDING/THIRD_PAYING状态分期并排序，以按照分期顺序调整
     *
     * @param stagePlanList
     * @return
     */
    private List<RepayStagePlan> filterAndSortStagePlans(List<RepayStagePlan> stagePlanList) {
        return stagePlanList.stream()
                .filter(stagePlan -> StringUtils.equals(StagePlanStatus.LENDING.name(), stagePlan.getStagePlanStatus().name())
                        || StringUtils.equals(StagePlanStatus.THIRD_PAYING.name(), stagePlan.getStagePlanStatus().name()))
                .sorted(Comparator.comparing(RepayStagePlan::getStageNo))
                .collect(Collectors.toList());
    }

    /**
     * 分期试算
     *
     * @param stageOrder
     * @param stagePlanList
     * @param adjustedComponents
     * @return 分期试算结果列表
     */
    private List<StageOrderRepayTrial.PlanRepayTrial> getPlanRepayTrial(RepayStageOrder stageOrder, List<RepayStagePlan> stagePlanList, Map<ComponentsEnum, Integer> adjustedComponents) {

        //默认提前结清手续费(银行提供，银行收取)
        int earlySettleFee = ObjectUtils.defaultIfNull(adjustedComponents.get(ComponentsEnum.EARLY_SETTLE_FEE), 0);
        //默认提前结清应还利息(银行提供，银行收取)
        int fee = ObjectUtils.defaultIfNull(adjustedComponents.get(ComponentsEnum.FEE), 0);

        //提前结清试算逻辑
        stageOrder.setEarlySettle(ObjectUtils.defaultIfNull(stageOrder.getEarlySettle(), false));

        //获取当前订单的算费配置
        Map<String, String> bankConfigs = configs.getRepayTrialConfigGroupByBank().get(stageOrder.getBank());
        if (stageOrder.getEarlySettle() && bankConfigs != null) {
            if (Constants.TRUE.equals(bankConfigs.get(Constants.CONFIG_KEY_IS_FEE_RECALC_WHEN_EARLY_REPAY))) {
                fee = (fee == 0 && earlySettleFee == 0 ?
                        calFee4EarlyRepay(stagePlanList) : fee);
            }
            if (Constants.TRUE.equals(bankConfigs.get(Constants.CONFIG_KEY_IS_EARLY_SETTLE_FEE_RECALC_WHEN_EARLY_REPAY))) {
                earlySettleFee = (earlySettleFee == 0 ? calEarlySettleFee4EarlyRepay(stagePlanList, fee,
                        new BigDecimal(bankConfigs.get(Constants.CONFIG_KEY_EARLY_SETTLE_FEE_RATIO_WHEN_EARLY_REPAY))) : earlySettleFee);
            }
            if (Constants.TRUE.equals(bankConfigs.get(Constants.CONFIG_KEY_IS_REDUCE_FOR_CUSTOMER_WHEN_EARLY_REPAY))) {
                //对客不减免逻辑，相关费用调整到保费收取
                return adjustFeeReduce4Customer(stageOrder, stagePlanList, fee,
                        earlySettleFee);
            }
        }

        //对客不减免逻辑，相关费用调整到保费收取
        return adjustFeeUnReduce4Customer(stageOrder, stagePlanList, fee, earlySettleFee);
    }

    /**
     * 计算提前还款豁免后应付利息
     *
     * @param stagePlanList 分期信息
     */
    private Integer calFee4EarlyRepay(List<RepayStagePlan> stagePlanList) {
        //获取剩余本金未结清本金
        stagePlanList.forEach(stagePlan -> {
            stagePlan.setFee(FunctionTools.calcFee(getLeftPrincipal4Order(stagePlan.getStageNo(), stagePlanList),
                    stagePlan.getAnnualFeeRate(), stagePlan.getCapitalUesDays()));
        });
        return stagePlanList.stream().mapToInt(RepayStagePlan::getFee).sum();
    }


    /**
     * 获取指定分期以后的剩余本金综合
     *
     * @param stageNo
     * @param stagePlanList
     */
    private Integer getLeftPrincipal4Order(Integer stageNo, List<RepayStagePlan> stagePlanList) {

        return stagePlanList.stream().filter(repayStagePlan -> repayStagePlan.getStageNo() >= stageNo).mapToInt(RepayStagePlan::getLeftPrincipal).sum();
    }

    /**
     * 计算提前还款应付手续费
     *
     * @param stagePlanList    分期信息
     * @param fee4EarlyPayOff  提前结清利息
     * @param proportionRation 本金计提比例
     */
    private Integer calEarlySettleFee4EarlyRepay(List<RepayStagePlan> stagePlanList, Integer fee4EarlyPayOff, BigDecimal proportionRation) {
        Preconditions.checkNotNull(proportionRation, "proportionRation is null!");
        int orderLeftPrincipal =
                stagePlanList.stream().mapToInt(RepayStagePlan::getLeftPrincipal).sum();
        //剩余应还利息
        int orderLeftFee =
                stagePlanList.stream().mapToInt(RepayStagePlan::getLeftFee).sum();
        int earlySettleFee =
                Integer.min(new BigDecimalBuilder(proportionRation).multiply(orderLeftPrincipal).intValue(), IntegerUtil.add(orderLeftFee, -fee4EarlyPayOff));
        return earlySettleFee < 0 ? 0 : earlySettleFee;
    }

    /**
     * 适用于银行豁免，实际对客减免的情况，数禾保费保持不变
     *
     * @param stageOrder
     * @param stagePlanList
     * @param fee
     * @param earlySettleFee
     * @return
     */
    private List<StageOrderRepayTrial.PlanRepayTrial> adjustFeeReduce4Customer(RepayStageOrder stageOrder, List<RepayStagePlan> stagePlanList, int fee, int earlySettleFee) {
        List<StageOrderRepayTrial.PlanRepayTrial> planRepayTrialList = new ArrayList<>();

        for (int index = 0; index < stagePlanList.size(); ++index) {
            RepayStagePlan stagePlan = stagePlanList.get(index);
            StageOrderRepayTrial.PlanRepayTrial planRepayTrial = new StageOrderRepayTrial.PlanRepayTrial();
            planRepayTrial.setEarlySettleFee(0);
            planRepayTrial.setFee(0);
            //首期手续提前结清手续费时收取利息和提前结清手续费
            if (index == 0) {
                planRepayTrial.setEarlySettleFee(earlySettleFee);
                planRepayTrial.setFee(fee);
            }
            planRepayTrial.setWarrantyFee(stagePlan.getWarrantyFee());

            planRepayTrial.setAmount(
                    IntegerUtil.add(stagePlan.getLeftPrincipal(),
                            planRepayTrial.getFee(),
                            planRepayTrial.getWarrantyFee(),
                            planRepayTrial.getEarlySettleFee()));
            builderRepayTrialResp(stageOrder, stagePlan, planRepayTrial);
            planRepayTrialList.add(planRepayTrial);
        }
        return planRepayTrialList;
    }

    /**
     * 构建还款试算响应对象
     */
    private void builderRepayTrialResp(RepayStageOrder stageOrder, RepayStagePlan stagePlan, StageOrderRepayTrial.PlanRepayTrial planRepayTrial) {
        planRepayTrial.setStageNo(stagePlan.getStageNo());
        planRepayTrial.setStatus(stagePlan.getStagePlanStatus().name());
        planRepayTrial.setStagePlanNo(stagePlan.getStagePlanNo());
        planRepayTrial.setUid(stageOrder.getUid());
        planRepayTrial.setBank(stageOrder.getBank());
        planRepayTrial.setPrincipal(stagePlan.getLeftPrincipal());
        planRepayTrial.setTotalAmount(stagePlan.getLeftAmount());
        planRepayTrial.setLateFee(stagePlan.getLeftLateFee());
        planRepayTrial.setInterest(stagePlan.getLeftInterest());
        planRepayTrial.setStageOrderNo(stageOrder.getOrderNo());
        //手续费、保费、提前结清手续费调整明细
        StageOrderRepayTrial.PlanAdjustInfoBo adjustInfoBo = new StageOrderRepayTrial.PlanAdjustInfoBo();

        if (!stagePlan.getLeftFee().equals(planRepayTrial.getFee())) {
            //调整手续费
            adjustInfoBo.setEarlySettleFeeDownAmount(stagePlan.getLeftFee() - planRepayTrial.getFee());
        }

        if (!stagePlan.getLeftWarrantyFee().equals(planRepayTrial.getWarrantyFee())) {
            //调整保费
            adjustInfoBo.setEarlySettleWarrantyFeeDownAmount(stagePlan.getLeftWarrantyFee() - planRepayTrial.getWarrantyFee());
        }

        planRepayTrial.setPlanAdjustInfoBo(adjustInfoBo);
    }

    /**
     * 适用于银行豁免，实际对客不减免的情况，相关费用调整到数禾保费继续收取
     *
     * @param stageOrder
     * @param stagePlanList
     * @param fee
     * @param earlySettleFee
     * @return
     */
    private List<StageOrderRepayTrial.PlanRepayTrial> adjustFeeUnReduce4Customer(RepayStageOrder stageOrder, List<RepayStagePlan> stagePlanList, int fee, int earlySettleFee) {
        List<StageOrderRepayTrial.PlanRepayTrial> planRepayTrialList = new ArrayList<>();

        //先调整利息
        int index = 1;
        int adjustWarrantyFee = earlySettleFee;

        for (RepayStagePlan stagePlan : stagePlanList) {
            StageOrderRepayTrial.PlanRepayTrial planRepayTrial = new StageOrderRepayTrial.PlanRepayTrial();
            if (index == 1) {
                planRepayTrial.setEarlySettleFee(earlySettleFee);
            }

            if (fee > 0) {
                int adjustFee = Math.min(fee, stagePlan.getLeftFee());
                planRepayTrial.setWarrantyFee(stagePlan.getLeftWarrantyFee() + stagePlan.getLeftFee() - adjustFee);
                planRepayTrial.setFee(adjustFee);
                fee -= adjustFee;
            } else {
                planRepayTrial.setWarrantyFee(stagePlan.getLeftWarrantyFee() + stagePlan.getLeftFee());
                planRepayTrial.setFee(0);
            }

            int planWarrantyFee = planRepayTrial.getWarrantyFee();

            if (planRepayTrial.getWarrantyFee() < adjustWarrantyFee) {
                planRepayTrial.setWarrantyFee(0);
            } else {
                planRepayTrial.setWarrantyFee(planRepayTrial.getWarrantyFee() - Math.max(adjustWarrantyFee, 0));
            }

            adjustWarrantyFee = adjustWarrantyFee - planWarrantyFee;

            planRepayTrial.setAmount(stagePlan.getLeftPrincipal() + planRepayTrial.getFee() + planRepayTrial.getWarrantyFee() + ObjectUtils.defaultIfNull(planRepayTrial.getEarlySettleFee(), 0));

            builderRepayTrialResp(stageOrder, stagePlan, planRepayTrial);

            planRepayTrialList.add(planRepayTrial);

            index++;
        }
        return planRepayTrialList;
    }

}
