package cn.caijiajia.fundcore.service.fundcore.clearing.syncplan;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.ClearingHistoryDataSyncReq;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ClearingConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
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
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2022/2/24
 * @desc 二清 历史数据同步
 **/
@Slf4j
@Service
public class ClearingDataSyncService extends AbstractClearingDataSync {

    @Autowired
    private Configs configs;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    protected DistributedLock distributedLock;

    /**
     * 二清 历史数据同步
     *
     * @param clearingHistoryDataSyncReq
     */
    public void clearingDataSync(ClearingHistoryDataSyncReq clearingHistoryDataSyncReq) {

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(clearingHistoryDataSyncReq.getStageOrderNo());

        String lockKey = String.format(ClearingConstant.CLEARING_SYNC_PLAN_LOCK_PREFIX, stageOrder.getFund(), stageOrder.getStageOrderNo());

        try {
            // 分布式锁
            distributedLock.lock(lockKey);

            List<StagePlan> stagePlans = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
            convertStagePlan(stagePlans, stageOrder);

            List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
            // 再次check
            if (!CollectionUtils.isEmpty(repayPlanItemBoList)) {
                // 如果已存在对应的还款计划，且此次二清数据同步中存在相应的期数参数，则根据期数进行更新
                if (clearingHistoryDataSyncReq.getStageNo() != null) {
                    adjustRepayPlan(stageOrder, stagePlans, repayPlanItemBoList, clearingHistoryDataSyncReq);
                }
                return;
            }

            // 初始化整个二清还款计划
            initRepayPlan(stageOrder, stagePlans);

        } catch (Exception e) {
            log.warn("同步还款计划，二清处理异常,{}", JSON.toJSONString(clearingHistoryDataSyncReq), e);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    private void initRepayPlan(StageOrder stageOrder, List<StagePlan> stagePlans) {

        String bank = DbKeyThreadlocalStore.getBankThreadLocal();

        // 宽限期
        Integer graceDay = configs.getFundcoreRepayGracePeriod().get(bank);
        String currentDate = LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD);

        BuildItemBo buildItemBo = BuildItemBo.builder()
                .orderId(stageOrder.getId())
                .assetId(stageOrder.getAssetId())
                .bank(bank)
                .graceDay(graceDay)
                .currentDate(currentDate)
                .settleStartStageNo(getSettleStartStageNo(stagePlans))
                .build();
        // 组装二清对应的还款计划列表
        List<RepayPlanItemBo> repayPlanItemList = stagePlans.stream().map(buildItem(buildItemBo)).collect(Collectors.toList());

        saveRepayPlan(repayPlanItemList);
    }

    /**
     * 用于维护无法整笔清理，部分分期的场景，只能根据订单和期数进行更新对应实还、应还、应结 ，以及打标等成分
     *
     * @param stageOrder
     * @param stagePlans
     * @param repayPlanItemBoList
     * @param clearingHistoryDataSyncReq
     */
    private void adjustRepayPlan(StageOrder stageOrder, List<StagePlan> stagePlans, List<RepayPlanItemBo> repayPlanItemBoList, ClearingHistoryDataSyncReq clearingHistoryDataSyncReq) {
        List<Integer> stageNoList = Arrays.stream(clearingHistoryDataSyncReq.getStageNo().split("-")).map(Integer::parseInt).collect(Collectors.toList());
        List<StagePlan> filterStagePlanList = stagePlans.stream().filter(stagePlan -> stageNoList.contains(stagePlan.getStageNo())).collect(Collectors.toList());

        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBoList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
        BuildItemBo buildItemBo = BuildItemBo.builder().settleStartStageNo(getSettleStartStageNo(stagePlans)).build();
        // 组装二清对应的还款计划列表
        List<RepayPlanItemBo> repayPlanItemList = filterStagePlanList.stream().map(buildChangeItem(buildItemBo, repayPlanItemBoMap)).collect(Collectors.toList());

        updateRepayPlan(repayPlanItemList);
    }

    private Function<StagePlan, RepayPlanItemBo> buildChangeItem(BuildItemBo buildItemBo, Map<Integer, RepayPlanItemBo> repayPlanItemBoMap) {
        return (stagePlan -> {
            RepayPlanItemBo itemBo = repayPlanItemBoMap.get(stagePlan.getStageNo());
            if (buildItemBo.getSettleStartStageNo() != null && stagePlan.getStageNo().intValue() >= buildItemBo.getSettleStartStageNo()) {
                itemBo.setAheadStatus(true);
            }
            itemBo.setHbRepaidTime(stagePlan.getHbRepaidTime());
            itemBo.setHbStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : itemBo.getHbStatus());

            // 实结
            itemBo.setActualRepaidPrincipal(0);
            itemBo.setActualRepaidInterest(0);
            itemBo.setActualRepaidPenalty(0);
            itemBo.setActualRepaidCharge(0);
            itemBo.setActualRepaidBreachOverdue(0);
            itemBo.setActualRepaidBreachEarlySettle(0);
            itemBo.setActualRepaidFee(0);
            itemBo.setActualRepaidTotalAmount(0);

            // 应结
            itemBo.setRepaidPrincipal(0);
            itemBo.setRepaidInterest(0);
            itemBo.setRepaidPenalty(0);
            itemBo.setRepaidCharge(0);
            itemBo.setRepaidBreachOverdue(0);
            itemBo.setRepaidBreachEarlySettle(0);
            itemBo.setRepaidFee(0);
            itemBo.setRepaidTotalAmount(0);

            // 未还
            itemBo.setUnpaidPrincipal(itemBo.getDuePrincipal());
            itemBo.setUnpaidInterest(itemBo.getDueInterest());
            itemBo.setUnpaidFee(itemBo.getDueFee());
            itemBo.setUnpaidCharge(itemBo.getDueCharge());
            itemBo.setUnpaidPenalty(itemBo.getDuePenalty());
            itemBo.setUnpaidBreachEarlySettle(itemBo.getDueBreachEarlySettle());
            itemBo.setUnpaidBreachOverdue(itemBo.getDueBreachOverdue());
            itemBo.setUnpaidReduAmount(itemBo.getDueReduAmount());
            itemBo.setUnpaidTotalAmount(itemBo.getDueTotalAmount());
            buildAlreadyPayOffPlan(itemBo, stagePlan);
            return itemBo;
        });

    }

    /**
     *
     * 组装二清还款计划项
     *
     * @param buildItemBo
     * @return
     */
    private Function<StagePlan, RepayPlanItemBo> buildItem(BuildItemBo buildItemBo) {
        return (stagePlan -> {

            // 还款项
            RepayPlanItemBo itemBo = RepayPlanItemBo.builder()
                    .orderId(buildItemBo.getOrderId().longValue())
                    .stageOrderNo(stagePlan.getStageOrderNo())
                    .stagePlanNo(stagePlan.getStagePlanNo())
                    .loanReceiptNo(stagePlan.getLoanReceiptNo())
                    .fund(buildItemBo.getBank())
                    .assetId(buildItemBo.getAssetId())
                    .stageNo(stagePlan.getStageNo())
                    .totalStage(stagePlan.getTotalStage())
                    .agreedRepayDate(stagePlan.getRepayDate())
                    .graceDays(Optional.ofNullable(buildItemBo.getGraceDay()).orElse(0))
                    .latestRepayDate(LocalDateUtils.addDay(stagePlan.getRepayDate(), buildItemBo.getGraceDay()))
                    .hbStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode())
                    .fundStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode())
                    .reconState(ReconResultStatus.UNRECON.toString())
                    .fundRepaidTime(stagePlan.getFundRepaidTime())
                    .hbRepaidTime(stagePlan.getHbRepaidTime())
                    .build();

            // 原始未还
            itemBo.setOrigDuePrincipal(defaultInt(stagePlan.getPrincipal()));
            itemBo.setOrigDueInterest(defaultInt(stagePlan.getInterest()));
            itemBo.setOrigDueFee(defaultInt(stagePlan.getFee()));
            itemBo.setLastInterestDate(buildItemBo.getCurrentDate());
            itemBo.setLastActualRepaidDate(DateUtils.dateToString(stagePlan.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
            itemBo.setOrigDueTotalAmount(IntegerMathUtil.add(itemBo.getOrigDuePrincipal(), itemBo.getOrigDueInterest(), itemBo.getOrigDueFee(), itemBo.getOrigDueCharge()));

            // 应还
            itemBo.setDuePrincipal(defaultInt(stagePlan.getPrincipal()));
            itemBo.setDueInterest(defaultInt(stagePlan.getInterest()));
            itemBo.setDueFee(defaultInt(stagePlan.getFee()));
            itemBo.setDuePenalty(defaultInt(stagePlan.getDamageFee()));
            Integer totalAmount = IntegerMathUtil.add(itemBo.getDuePrincipal(), itemBo.getDueInterest(), itemBo.getDueFee(), itemBo.getDuePenalty());
            itemBo.setDueTotalAmount(totalAmount);

            // is_margin = 1 && fund_pre_status   settleFlagList
            // extra_params                 extra_component
            // hb_pre_status                extra_component
            // is_settle_up_start  2 FUND_SETTLE_STATUS_FLAG   OD2  aheadStatus
            if (buildItemBo.getSettleStartStageNo() != null && stagePlan.getStageNo().intValue() >= buildItemBo.getSettleStartStageNo()) {
                itemBo.setAheadStatus(true);
            }
            itemBo.setUnpaidPrincipal(defaultInt(stagePlan.getPrincipal()));
            itemBo.setUnpaidInterest(defaultInt(stagePlan.getInterest()));
            itemBo.setUnpaidFee(defaultInt(stagePlan.getFee()));
            itemBo.setUnpaidPenalty(defaultInt(stagePlan.getDamageFee()));
            itemBo.setUnpaidTotalAmount(totalAmount);

            buildAlreadyPayOffPlan(itemBo, stagePlan);
            return itemBo;
        });
    }


    /**
     * 保存还款计划和快照
     *
     * @param repayPlanItemList
     */
    private void saveRepayPlan(List<RepayPlanItemBo> repayPlanItemList) {

        clearingRepayRepository.saveRepayPlanByDataSync(repayPlanItemList);
    }


    /**
     * 保存还款计划和快照
     *
     * @param repayPlanItemList
     */
    private void updateRepayPlan(List<RepayPlanItemBo> repayPlanItemList) {

        clearingRepayRepository.updateRepayPlanByDataSync(repayPlanItemList);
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
    }
}
