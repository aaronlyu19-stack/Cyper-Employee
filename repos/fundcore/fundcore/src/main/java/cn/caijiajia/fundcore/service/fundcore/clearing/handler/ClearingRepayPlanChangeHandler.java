package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.*;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/20
 * @desc 二清 还款成功流程处理类
 **/
@Slf4j
@Component
public class ClearingRepayPlanChangeHandler extends AbstractClearingRepayHandler<ClearingRepayPlanChangeContext> {

    /**
     * 还款成功 二清还款计划变更相关信息
     *
     * @param context
     */
    @Override
    public void handle(ClearingRepayPlanChangeContext context) {
        String bank = context.getBank();
        String orderNo = context.getOrderNo();
        String lockKey = lockKey(bank, orderNo);
        try {

            // 分布式锁
            distributedLock.lock(lockKey);

            // 根据配置 可支持的二清资方 做二清还款计划保存
            if (!supportBank(bank)) {
                return;
            }
            log.info("还款计划变更，二清还款计划变更相关信息：{}", JSON.toJSONString(context));
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);

            // 调用资方接口获取资方最新的还款计划列表
            List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
            if (context.getRepayPlanStoreResult() == null) {
                assetPlans = clearingCommonService.listAssetPlan(buildAssetPlanContext(stageOrder));
            } else {
                assetPlans = context.getRepayPlanStoreResult().getPlans();
            }
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(orderNo);

            // 获取当前的还款计划，获取期中对应期数的应还本金、利息等字段
            // 检测是否存在该还款计划 不存在则同步
            Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = checkAndSyncPlan(stageOrder, stagePlanList, assetPlans);

            Map<Integer, StagePlan> stagePlanMap = stagePlanList.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));

            // 通过资方还款计划获取应还罚息、手续费等信息，进行入库参数组装
            BuildItemBo buildItemBo = new BuildItemBo();
            buildItemBo.setStagePlanMap(stagePlanMap);
            buildItemBo.setStageOrder(stageOrder);
            buildItemBo.setLastPenaltyDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
            buildItemBo.setCurrRepayPlanItemBoMap(currRepayPlanItemBoMap);
            List<RepayPlanItemBo> changeRepayPlanItemList = assetPlans.stream().map(buildItem(buildItemBo)).collect(Collectors.toList());

            // 检查还款计划并根据某些条件重置对应的指标
            checkAndResetItemBo(changeRepayPlanItemList, stageOrder);

            // 检测未变更的还款计划剔除
            changeRepayPlanItemList = checkUnChangeRepayPlan(changeRepayPlanItemList, currRepayPlanItemBoMap);

            if (CollectionUtils.isEmpty(changeRepayPlanItemList)) {
                log.warn("二清还款计划变更未发现成分变动,{}", JSON.toJSONString(context));
                return;
            }

            // 更新还款计划为最新信息
            updateRepayPlan(changeRepayPlanItemList, currRepayPlanItemBoMap, stageOrder);

            clearingRepayChangeAfter(stageOrder, currRepayPlanItemBoMap, changeRepayPlanItemList);
        } catch (Exception e) {
            log.warn("还款计划变更，二清处理异常", e);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    private ClearingQueryAssetPlanContext buildAssetPlanContext(StageOrder stageOrder) {
        return ClearingQueryAssetPlanContext.builder()
                .stageOrder(stageOrder)
                .uid(stageOrder.getUid())
                .loanNo(stageOrder.getLoanReceiptNo())
                .bank(stageOrder.getFund())
                .build();
    }


    private void updateRepayPlan(List<RepayPlanItemBo> repayPlanItemList, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap, StageOrder stageOrder) {

        clearingRepayRepository.updateRepayPlanByDueAdjust(repayPlanItemList, currRepayPlanItemBoMap);
    }


    private List<RepayPlanItemBo> checkUnChangeRepayPlan(List<RepayPlanItemBo> changeRepayPlanItemList, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap) {
        return changeRepayPlanItemList.stream().filter(repayPlanItemBo ->
                ClearingCompareHelper.checkIfChangeRepayPlan(repayPlanItemBo, currRepayPlanItemBoMap.get(repayPlanItemBo.getStageNo()), ClearingCompareHelper.COMPARE_REPAY_SUCCESS)).collect(Collectors.toList());

    }

    /**
     * 检测是否存在该还款计划 不存在则同步
     *
     * @param stageOrder
     * @param stagePlanList
     * @param assetPlans
     */
    private Map<Integer, RepayPlanItemBo> checkAndSyncPlan(StageOrder stageOrder, List<StagePlan> stagePlanList, List<RepayPlanStoreResult.RepayPlan> assetPlans) {
        List<RepayPlanItemBo> currRepayPlanList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        if (CollectionUtils.isEmpty(currRepayPlanList)) {
            ClearingSyncPlanContext context = ClearingSyncPlanContext.builder()
                    .assetPlans(assetPlans)
                    .stageOrder(stageOrder)
                    .stagePlans(stagePlanList)
                    .build();
            clearingSyncPlanService.syncPlan(context);
            currRepayPlanList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        }
        return currRepayPlanList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
    }

    /**
     * 构建还款成功入库项参数
     *
     * @param buildItemBo
     * @return
     */
    public static Function<RepayPlanStoreResult.RepayPlan, RepayPlanItemBo> buildItem(BuildItemBo buildItemBo) {
        Map<Integer, StagePlan> stagePlanMap = buildItemBo.getStagePlanMap();
        StageOrder stageOrder = buildItemBo.getStageOrder();
        Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = buildItemBo.getCurrRepayPlanItemBoMap();
        String lastPenaltyDate = buildItemBo.getLastPenaltyDate();

        return (assetPlan -> {
            StagePlan stagePlan = stagePlanMap.get(assetPlan.getStageNo());
            RepayPlanItemBo itemBo = new RepayPlanItemBo();
            RepayPlanItemBo repayPlanItemBo = currRepayPlanItemBoMap.get(assetPlan.getStageNo());
            BeanUtils.copyProperties(repayPlanItemBo, itemBo);
            itemBo.setOrderId(stageOrder.getId().longValue());
            itemBo.setStageOrderNo(stageOrder.getStageOrderNo());
            itemBo.setStagePlanNo(stagePlan.getStagePlanNo());
            itemBo.setAheadStatus(checkEarlyRepay(stageOrder, stagePlan));
            itemBo.setHbStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : itemBo.getHbStatus());
            itemBo.setHbRepaidTime(stagePlan.getHbRepaidTime());
            itemBo.setFundStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : itemBo.getFundStatus());
            itemBo.setLastPenaltyDate(lastPenaltyDate);
            itemBo.setReconState(stagePlan.getReconState());


            buildDueAmount(itemBo, assetPlan);
            Date fundRepaidTime = Optional.ofNullable(assetPlan.getRepaySuccessDate()).orElse(stagePlan.getFundRepaidTime());
            Optional.ofNullable(fundRepaidTime).ifPresent(v -> itemBo.setFundRepaidTime(fundRepaidTime));
            if (!CollectionUtils.isEmpty(assetPlan.getRealComponents()) && itemBo.getFundRepaidTime() != null) {
                buildActualAmount(itemBo, assetPlan);

                buildUnpaidAmount(itemBo, itemBo);
            } else {
                buildUnpaidAmount(itemBo, repayPlanItemBo);
            }
            itemBo.setFundStatus(setFundStatus(itemBo));
            boolean haveActualAmount = Optional.ofNullable(itemBo.getActualRepaidTotalAmount()).orElse(0) > 0;
            if (haveActualAmount && itemBo.getFundRepaidTime() != null) {
                itemBo.setLastActualRepaidDate(DateUtils.dateToString(itemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
                itemBo.setActualLabel(Optional.ofNullable(itemBo.getActualLabel()).orElse(ClearingRepayLabelEnum.BENEFIT.getCode()));
                ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
                if (StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel())) {
                    clearingExtraComponentBo.setDeductChannel(itemBo.getFund());
                    itemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
                }
            }
            return itemBo;
        });
    }

    private static Byte setFundStatus(RepayPlanItemBo itemBo) {
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == itemBo.getFundStatus()) {
            return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
        }
        if (Optional.ofNullable(itemBo.getUnpaidTotalAmount()).orElse(0).intValue() == 0 && itemBo.getFundRepaidTime() != null) {
            return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
        }
        if (Optional.ofNullable(itemBo.getActualRepaidTotalAmount()).orElse(0) > 0 && itemBo.getFundRepaidTime() != null) {
            return ClearingRepayPlanStatusEnum.PART_REPAY.getCode();
        }
        return ClearingRepayPlanStatusEnum.NOT_REPAY.getCode();
    }
    /**
     * 构建应还成分
     *
     * @param itemBo
     * @param assetPlan
     */
    private static void buildDueAmount(RepayPlanItemBo itemBo, RepayPlanStoreResult.RepayPlan assetPlan) {
        //应还本金
        itemBo.setDuePrincipal(checkOrDefault(assetPlan.getPrincipal()));
        // 应还利息
        itemBo.setDueInterest(checkOrDefault(assetPlan.getInterest()));
        // 应还罚息
        itemBo.setDuePenalty(checkOrDefault(assetPlan.getDamageFee()));
        // 应还违约金（逾期）
        itemBo.setDueBreachOverdue(checkOrDefault(assetPlan.getOverFee()));
        // 应还违约金（提前结清）
        itemBo.setDueBreachEarlySettle(checkOrDefault(assetPlan.getBreachEarlySettle()));
        // 应还手续费
        itemBo.setDueFee(checkOrDefault(assetPlan.getFee()));
        // 应还保费
        itemBo.setDueCharge(checkOrDefault(assetPlan.getWarrantyFee()));
        // 应还减免
        itemBo.setDueReduAmount(checkOrDefault(assetPlan.getReduAmount()));
        // 总费用
        int dueTotalAmount = IntegerMathUtil.add(itemBo.getDuePrincipal(), itemBo.getDueBreachOverdue(), itemBo.getDueBreachEarlySettle(),
                itemBo.getDueFee(), itemBo.getDueCharge(), itemBo.getDuePenalty(), itemBo.getDueInterest());
        dueTotalAmount -= Optional.ofNullable(itemBo.getDueReduAmount()).orElse(0);
        itemBo.setDueTotalAmount(dueTotalAmount);
    }

    /**
     * 构建实还成分
     *
     * @param itemBo
     * @param assetPlan
     */
    private static void buildActualAmount(RepayPlanItemBo itemBo, RepayPlanStoreResult.RepayPlan assetPlan) {
        Map<String, Integer> realComponentMap = assetPlan.getRealComponents().stream().collect(Collectors.toMap(BankStagePlanBo.BalanceItem::getType, BankStagePlanBo.BalanceItem::getAmount));
        itemBo.setActualRepaidPrincipal(checkOrDefault(realComponentMap.get(ComponentsEnum.PRINCIPAL.name())));
        itemBo.setActualRepaidInterest(checkOrDefault(realComponentMap.get(ComponentsEnum.FEE.name())));
        itemBo.setActualRepaidPenalty(checkOrDefault(realComponentMap.get(ComponentsEnum.INTEREST.name())));
        itemBo.setActualRepaidCharge(checkOrDefault(realComponentMap.get(ComponentsEnum.WARRANTY_FEE.name())));
        itemBo.setActualRepaidBreachOverdue(checkOrDefault(realComponentMap.get(ComponentsEnum.LATE_FEE.name())));
        itemBo.setActualRepaidBreachEarlySettle(checkOrDefault(realComponentMap.get(ComponentsEnum.EARLY_SETTLE_FEE.name())));
        itemBo.setActualRepaidFee(checkOrDefault(realComponentMap.get(ComponentsEnum.MERCHANT_FEE.name())));
        int actualTotalAmount = IntegerMathUtil.add(itemBo.getActualRepaidPrincipal(), itemBo.getActualRepaidPenalty(), itemBo.getActualRepaidInterest(), itemBo.getActualRepaidBreachOverdue(),
                itemBo.getActualRepaidBreachEarlySettle(), itemBo.getActualRepaidFee(), itemBo.getActualRepaidCharge());
        itemBo.setActualRepaidTotalAmount(actualTotalAmount);
    }

    /**
     * 构建未还本金成分
     *
     * @param buildBo
     * @param sourceBo
     */
    private static void buildUnpaidAmount(RepayPlanItemBo buildBo, RepayPlanItemBo sourceBo) {

        // 更新对应未还信息
        buildBo.setUnpaidPrincipal(IntegerMathUtil.minus(buildBo.getDuePrincipal(), sourceBo.getActualRepaidPrincipal()));
        buildBo.setUnpaidInterest(IntegerMathUtil.minus(buildBo.getDueInterest(), sourceBo.getActualRepaidInterest()));
        buildBo.setUnpaidPenalty(IntegerMathUtil.minus(buildBo.getDuePenalty(), sourceBo.getActualRepaidPenalty()));
        buildBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(buildBo.getDueBreachOverdue(), sourceBo.getActualRepaidBreachOverdue()));
        buildBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(buildBo.getDueBreachEarlySettle(), sourceBo.getActualRepaidBreachEarlySettle()));
        buildBo.setUnpaidFee(IntegerMathUtil.minus(buildBo.getDueFee(), sourceBo.getActualRepaidFee()));
        buildBo.setUnpaidCharge(IntegerMathUtil.minus(buildBo.getDueCharge(), sourceBo.getActualRepaidCharge()));
        buildBo.setUnpaidReduAmount(buildBo.getDueReduAmount());
        int unpaidTotalAmount = IntegerMathUtil.add(buildBo.getUnpaidPrincipal(), buildBo.getUnpaidPenalty(), buildBo.getUnpaidInterest(), buildBo.getUnpaidBreachOverdue(),
                buildBo.getUnpaidBreachEarlySettle(), buildBo.getUnpaidFee(), buildBo.getUnpaidCharge());
        unpaidTotalAmount -= Optional.ofNullable(buildBo.getDueReduAmount()).orElse(0);
        buildBo.setUnpaidTotalAmount(unpaidTotalAmount);


    }


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    class BuildItemBo {
        /**
         * 原stage_plan 的数据
         */
        private Map<Integer, StagePlan> stagePlanMap;
        /**
         * 订单数据
         */
        private StageOrder stageOrder;
        /**
         * 当前表里最新的数据
         */
        private Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap;
        /**
         * 最近一次的罚息日期
         */
        private String lastPenaltyDate;

    }

    /**
     * 检查是否提前还款
     *
     * @param stageOrder
     * @param stagePlan
     * @return
     */
    private static boolean checkEarlyRepay(StageOrder stageOrder, StagePlan stagePlan) {
        return StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus())
                && stagePlan.getHbRepaidTime() != null
                && stageOrder.getSettleUpAt() != null
                && DateUtils.compareDateByMonth(stagePlan.getHbRepaidTime(), stageOrder.getSettleUpAt())
                && stagePlan.getRepayDate().compareTo(DateUtils.getStartTimeOfDay(stagePlan.getHbRepaidTime())) >= 0;
    }


    private void clearingRepayChangeAfter(StageOrder stageOrder, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap, List<RepayPlanItemBo> changeRepayPlanItemList) {
        try {
            if (CollectionUtils.isEmpty(changeRepayPlanItemList)) {
                return;
            }
            for (RepayPlanItemBo repayPlanItemBo : changeRepayPlanItemList) {
                RepayPlanItemBo currBo = currRepayPlanItemBoMap.get(repayPlanItemBo.getStageNo());
                repaySparklingRepayPlanService.sendSettlementNotify(stageOrder, currBo, repayPlanItemBo);
            }
        } catch (Exception e) {
            log.warn("还款计划变更，发送消息异常");
        }
    }

    @Override
    public String bizType() {
        return ClearingBizType.REPAY_PLAN_CHANGE.name();
    }

}
