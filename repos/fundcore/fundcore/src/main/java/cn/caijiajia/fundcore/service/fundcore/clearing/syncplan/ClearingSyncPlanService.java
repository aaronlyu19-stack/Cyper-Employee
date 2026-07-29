package cn.caijiajia.fundcore.service.fundcore.clearing.syncplan;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.constant.ClearingConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingConfigHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.LendSparklingRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ClearingSyncPlanService extends AbstractClearingDataSync{

    @Autowired
    private ClearingConfigHelper clearingConfigHelper;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ClearingCommonService clearingCommonService;
    @Autowired
    private LendSparklingRepayPlanService lendSparklingRepayPlanService;
    @Autowired
    protected DistributedLock distributedLock;

    /**
     * 还款计划不存在，同步还款计划
     *
     * @param context
     */
    public void syncPlan(ClearingSyncPlanContext context) {

        StageOrder stageOrder = context.getStageOrder();

        String lockKey = String.format(ClearingConstant.CLEARING_SYNC_PLAN_LOCK_PREFIX, stageOrder.getFund(), stageOrder.getStageOrderNo());

        try {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();

            // 分布式锁
            distributedLock.lock(lockKey);

            // 再次check
            if (!CollectionUtils.isEmpty(repayPlanService.listRepayPlan(stageOrder.getId().longValue()))) {
                return;
            }

            // 检查上下文参数，对数据不全的进行补充
            checkAndFillData(context, bank);

            // 获取stagePlan 并做数据转换为统一的格式，例如处理actualAmount 缩期问题
            List<StagePlan> stagePlans = context.getStagePlans();
            convertStagePlan(stagePlans,stageOrder);

            // 资方还款计划 以期数为key
            List<RepayPlanStoreResult.RepayPlan> assetPlans = context.getAssetPlans();
            Map<Integer, RepayPlanStoreResult.RepayPlan> assetPlanMap = assetPlans.stream()
                    .collect(Collectors.toMap(RepayPlanStoreResult.RepayPlan::getStageNo, Function.identity()));

            // 宽限期
            Integer graceDay = clearingConfigHelper.getRepayGracePeriod(bank,stageOrder.getAssetId());
            String currentDate = LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD);

            // 组装二清对应的还款计划列表
            BuildItemBo buildItemBo = BuildItemBo.builder()
                    .orderId(stageOrder.getId())
                    .assetId(stageOrder.getAssetId())
                    .bank(bank)
                    .graceDay(graceDay)
                    .currentDate(currentDate)
                    .settleStartStageNo(getSettleStartStageNo(stagePlans))
                    .loanLifeToken(context.getLoanLifeToken())
                    .build();
            List<RepayPlanItemBo> repayPlanItemList = stagePlans.stream().map(buildItem(assetPlanMap, buildItemBo, stageOrder)).collect(Collectors.toList());

            saveRepayPlan(repayPlanItemList, context);

            if(context.isIfLend()) {
                // 更新一清数据
                lendSparklingRepayPlanService.saveOrUpdateByRepayPlan(stageOrder, repayPlanItemList);
            }
        } catch (Exception e) {
            log.warn("同步还款计划，二清处理异常,{}", JSON.toJSONString(context), e);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 检测上下文数据
     * 并对数据不全的进行补充
     *
     * @param context
     */
    private void checkAndFillData(ClearingSyncPlanContext context, String bank) {
        StageOrder stageOrder = context.getStageOrder();
        List<StagePlan> stagePlanList = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
        context.setStagePlans(stagePlanList);

        if (CollectionUtils.isEmpty(context.getAssetPlans())) {
            ClearingQueryAssetPlanContext assetPlanContext = ClearingQueryAssetPlanContext.builder()
                    .stageOrder(stageOrder)
                    .uid(stageOrder.getUid())
                    .loanNo(stageOrder.getLoanReceiptNo())
                    .bank(bank)
                    .stagePlanList(context.getStagePlans())
                    .build();
            List<RepayPlanStoreResult.RepayPlan> assetPlans = clearingCommonService.listAssetPlan(assetPlanContext);
            context.setAssetPlans(assetPlans);
        }
    }

    /**
     * 组装二清还款计划项
     *
     * @param assetPlanMap
     * @param buildItemBo
     * @return
     */
    private Function<StagePlan, RepayPlanItemBo> buildItem(Map<Integer, RepayPlanStoreResult.RepayPlan> assetPlanMap, BuildItemBo buildItemBo, StageOrder stageOrder) {
        return stagePlan -> {

            // 还款项
            RepayPlanStoreResult.RepayPlan assetPlan = assetPlanMap.get(stagePlan.getStageNo());
            RepayPlanItemBo itemBo = RepayPlanItemBo.builder()
                    .orderId(buildItemBo.getOrderId().longValue())
                    .stageOrderNo(stagePlan.getStageOrderNo())
                    .stagePlanNo(stagePlan.getStagePlanNo())
                    .loanReceiptNo(stagePlan.getLoanReceiptNo())
                    .fund(buildItemBo.getBank())
                    .assetId(buildItemBo.getAssetId())
                    .stageNo(stagePlan.getStageNo())
                    .totalStage(stagePlan.getTotalStage())
                    .agreedRepayDate(assetPlan.getRepayDate())
                    .graceDays(Optional.ofNullable(buildItemBo.getGraceDay()).orElse(0))
                    .latestRepayDate(LocalDateUtils.addDay(stagePlan.getRepayDate(), buildItemBo.getGraceDay()))
                    .hbStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode())
                    .fundStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode())
                    .reconState(ReconResultStatus.UNRECON.toString())
                    .fundRepaidTime(stagePlan.getFundRepaidTime())
                    .hbRepaidTime(stagePlan.getHbRepaidTime())
                    .guaranteeModel(stageOrder.getGuaranteeModel())
                    .build();

            // 原始未还
            itemBo.setOrigDuePrincipal(defaultInt(assetPlan.getPrincipal()));
            itemBo.setOrigDueInterest(defaultInt(assetPlan.getInterest()));
            itemBo.setOrigDueFee(defaultInt(assetPlan.getFee()));
            itemBo.setOrigDueCharge(defaultInt(assetPlan.getWarrantyFee()));
            itemBo.setOrigDueAmcServiceFee(defaultInt(assetPlan.getAmcServiceFee()));
            itemBo.setLastInterestDate(buildItemBo.getCurrentDate());
            int totalAmount = IntegerMathUtil.add(itemBo.getOrigDuePrincipal(), itemBo.getOrigDueInterest(), itemBo.getOrigDueFee(), itemBo.getOrigDueCharge(), itemBo.getOrigDueAmcServiceFee());
            itemBo.setOrigDueTotalAmount(totalAmount);

            //应还本金
            itemBo.setDuePrincipal(defaultInt(assetPlan.getPrincipal()));
            // 应还利息
            itemBo.setDueInterest(defaultInt(assetPlan.getInterest()));
            // 应还罚息
            itemBo.setDuePenalty(defaultInt(assetPlan.getDamageFee()));
            // 应还违约金（逾期）
            itemBo.setDueBreachOverdue(defaultInt(assetPlan.getOverFee()));
            // 应还违约金（提前结清）
            itemBo.setDueBreachEarlySettle(defaultInt(assetPlan.getBreachEarlySettle()));
            // 应还手续费
            itemBo.setDueFee(defaultInt(assetPlan.getFee()));
            // 应还保费
            itemBo.setDueCharge(defaultInt(assetPlan.getWarrantyFee()));
            // 应还减免
            itemBo.setDueReduAmount(defaultInt(assetPlan.getReduAmount()));
            // 应还AMC资产管理费
            itemBo.setDueAmcServiceFee(defaultInt(assetPlan.getAmcServiceFee()));

            int dueTotalAmount = IntegerMathUtil.add(itemBo.getDuePrincipal(), itemBo.getDueBreachOverdue(), itemBo.getDueBreachEarlySettle(),
                    itemBo.getDueFee(), itemBo.getDueCharge(), itemBo.getDuePenalty(), itemBo.getDueInterest(), itemBo.getDueAmcServiceFee()) - itemBo.getDueReduAmount();
            itemBo.setDueTotalAmount(dueTotalAmount);

            // 未还
            itemBo.setUnpaidPrincipal(itemBo.getDuePrincipal());
            itemBo.setUnpaidInterest(itemBo.getDueInterest());
            itemBo.setUnpaidFee(itemBo.getDueFee());
            itemBo.setUnpaidCharge(itemBo.getDueCharge());
            itemBo.setUnpaidReduAmount(itemBo.getDueReduAmount());
            itemBo.setUnpaidPenalty(itemBo.getDuePenalty());
            itemBo.setUnpaidBreachEarlySettle(itemBo.getDueBreachEarlySettle());
            itemBo.setUnpaidBreachOverdue(itemBo.getDueBreachOverdue());
            itemBo.setUnpaidAmcServiceFee(itemBo.getDueAmcServiceFee());
            itemBo.setUnpaidTotalAmount(dueTotalAmount);

            if (buildItemBo.getSettleStartStageNo() != null && stagePlan.getStageNo().intValue() >= buildItemBo.getSettleStartStageNo()) {
                itemBo.setAheadStatus(true);
            }

            buildAlreadyPayOffPlan(itemBo, stagePlan);
            // 记录应还、已还、未还的AMC资产管理费（轻资产订单AMC模式下有值）
            ClearingExtraComponentBo extraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
            ClearingCommonHelper.calculateAndSetExtraComponentAmcServiceFee(extraComponentBo, assetPlan);
            itemBo.setExtraComponent(JSON.toJSONString(extraComponentBo));
            itemBo.setExtraComponent(JSON.toJSONString(buildExtraComponent(itemBo, buildItemBo)));

            return itemBo;
        };
    }

    private ClearingExtraComponentBo buildExtraComponent(RepayPlanItemBo itemBo, BuildItemBo buildItemBo) {
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
        clearingExtraComponentBo.setBizSerial(buildItemBo.getLoanLifeToken());
        return clearingExtraComponentBo;
    }


    /**
     * 保存还款计划和快照
     *
     * @param repayPlanItemList
     * @param context
     */
    private void saveRepayPlan(List<RepayPlanItemBo> repayPlanItemList, ClearingSyncPlanContext context) {

        clearingRepayRepository.saveRepayPlanBySyncPlan(repayPlanItemList,context);
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    private static class BuildItemBo {
        private Integer orderId;
        private String assetId;
        private String bank;
        private Integer graceDay;
        private String currentDate;
        private Integer settleStartStageNo;
        /**
         * 上游流水号
         */
        private String loanLifeToken;
    }
}
