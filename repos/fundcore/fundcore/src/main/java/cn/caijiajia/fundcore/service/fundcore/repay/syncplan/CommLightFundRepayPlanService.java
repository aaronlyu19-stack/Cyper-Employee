package cn.caijiajia.fundcore.service.fundcore.repay.syncplan;


import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.ClearingHistoryDataSyncReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.RepayModeEnum;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.OrderPayOffProducer;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.RepaySparklingRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingDataSyncService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.productconfig.common.constant.ComponentsEnum.AMC_FEE;

/**
 * 标准轻资产 分期计划服务
 *
 * @auth ：majc
 * @date ：2025/1/17
 **/
@Slf4j
@Component
public class CommLightFundRepayPlanService {


    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private OrderPayOffProducer orderPayOffProducer;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private ClearingCommonService clearingCommonService;
    @Autowired
    private RepaySparklingRepayPlanService repaySparklingRepayPlanService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private Configs configs;
    @Autowired
    private ClearingDataSyncService clearingDataSyncService;

    /**
     * 根据还款成功结果更新还款计划
     *
     * @param result       还款结果对象，包含还款相关信息
     * @param repayTransBo 还款交易业务对象，包含还款交易详情
     */
    public void updatePlanByRepaySuccess(RepayResult result, RepayTransBo repayTransBo) {
        // 获取需要更新的还款计划期数列表
        List<Integer> stageNoList = Optional.ofNullable(result.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
        log.info("CommLightFundRepayPlanService,还款计划变更，二清还款计划变更相关信息：{}", JSON.toJSONString(repayTransBo));
        syncFundPlan(repayTransBo.getBank(), repayTransBo.getOrderNo(), stageNoList);
    }

    /**
     * 更新分期计划，根据同步业务流的流程触发
     *
     * @param bank      银行编码
     * @param orderNo   订单号
     */
    public List<RepayPlanItemBo> updatePlanBySyncPlan(String bank, String orderNo) {
        return syncFundPlan(bank, orderNo, null);
    }

    /**
     * 同步资方分期计划
     * @param bank      银行编码
     * @param orderNo   订单号
     */
    private List<RepayPlanItemBo> syncFundPlan(String bank, String orderNo, List<Integer> stageNoList) {
        // 生成锁键，用于分布式锁控制
        String lockKey = lockKey(bank, orderNo);
        try {
            // 分布式锁
            distributedLock.lock(lockKey);
            log.info("CommLightFundRepayPlanService,还款计划变更，二清还款计划变更相关信息：{}", JSON.toJSONString(orderNo));

            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);

            // 调用资方接口获取资方最新的还款计划列表
            List<RepayPlanStoreResult.RepayPlan> assetPlans = clearingCommonService.listAssetPlan(buildAssetPlanContext(stageOrder));

            // 获取当前的还款计划
            Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = checkAndSyncPlan(stageOrder);

            // 通过资方还款计划，开始构建本地分期计划的金额成分，分期状态，分期时间等相关字段
            List<RepayPlanItemBo> changeRepayPlanItemList = assetPlans.stream()
                    .map(buildItem(stageOrder, currRepayPlanItemBoMap))
                    .collect(Collectors.toList());

            // 只处理本次指定的分期计划
            if (!CollectionUtils.isEmpty(stageNoList)) {
                changeRepayPlanItemList = changeRepayPlanItemList.stream()
                        .filter(v -> stageNoList.contains(v.getStageNo()))
                        .collect(Collectors.toList());
            }

            List<RepayPlanItemBo> updatePlanList = checkUnChangeRepayPlan(changeRepayPlanItemList, currRepayPlanItemBoMap);
            if (CollectionUtils.isEmpty(updatePlanList)) {
                log.info("CommLightFundRepayPlanService,还款计划未发生变更");
                return null;
            }
            // 更新还款计划
            updateRepayPlan(updatePlanList, currRepayPlanItemBoMap);
            // 更新分期计划
            updateStagePlan(updatePlanList);
            // 更新分期订单
            updateStageOrder(stageOrder);
            // 执行还款变更后的处理
            clearingRepayChangeAfter(stageOrder, currRepayPlanItemBoMap, updatePlanList);
            return updatePlanList;
        } catch (Exception e) {
            log.warn("CommLightFundRepayPlanService,还款计划变更，二清处理异常,{}", orderNo, e);
            throw new RuntimeException("CommLightFundRepayPlanService,同步分期计划异常");
        } finally {
            distributedLock.unlock(lockKey);
        }
    }


    /**
     * 更新分期订单的状态
     * 根据变更的还款计划列表和当前的还款计划映射来更新分期订单的状态
     * 如果所有分期都已还清，则将订单标记为已结清；否则，将订单状态重置为借贷中
     *
     * @param stageOrder 订单表
     */
    private void updateStageOrder(StageOrder stageOrder) {
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());
        boolean ifAllPayOff = repayPlanItemBos.stream().allMatch(a -> ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == a.getFundStatus());
        if (ifAllPayOff) {
            Date maxDate = repayPlanItemBos.stream().map(RepayPlanItemBo::getFundRepaidTime).max(Comparator.naturalOrder()).orElse(new Date());
            // 如果最大分期的还款计划状态为已全部还清，则更新订单为结清状态
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(stageOrder.getId());
            updateOrder.setSettleUpAt(maxDate);
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
            updateOrder.setFundRepayTime(maxDate);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
            sendOrderPayOffMessage(stageOrder.getStageOrderNo());
        }
    }

    /**
     * 构建查询还款计划的上下文参数
     *
     * @param stageOrder
     * @return
     */
    private ClearingQueryAssetPlanContext buildAssetPlanContext(StageOrder stageOrder) {
        return ClearingQueryAssetPlanContext.builder()
                .stageOrder(stageOrder)
                .uid(stageOrder.getUid())
                .loanNo(stageOrder.getLoanReceiptNo())
                .bank(stageOrder.getFund())
                .build();
    }

    /**
     * 同步变更 stageplan 相关分期应还金额、实还金额、分期状态，交易时间等
     *
     * @auth ：majc
     * @date ：2025/1/17
     **/
    private void updateStagePlan(List<RepayPlanItemBo> changeRepayPlanItemList) {
        changeRepayPlanItemList.stream().forEach(changeItemBo -> {
            StagePlan stagePlan = stagePlanService.getStagePlan(changeItemBo.getStageOrderNo(), changeItemBo.getStageNo());
            stagePlan.setPrincipal(changeItemBo.getDuePrincipal());
            stagePlan.setInterest(changeItemBo.getDueInterest());
            stagePlan.setDamageFee(changeItemBo.getDuePenalty());
            stagePlan.setTotalAmount(changeItemBo.getDueTotalAmount());
            stagePlan.setActualAmount(changeItemBo.getActualRepaidTotalAmount());
            stagePlan.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == changeItemBo.getHbStatus() ? StagePlanStatusEnum.PAY_OFF.name() : StagePlanStatusEnum.LENDING.name());
            stagePlan.setHbRepaidTime(changeItemBo.getHbRepaidTime());
            stagePlan.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == changeItemBo.getFundStatus() ? StagePlanStatusEnum.PAY_OFF.name() : StagePlanStatusEnum.LENDING.name());
            stagePlan.setFundRepaidTime(changeItemBo.getFundRepaidTime());
            stagePlanService.updateByPrimaryKey(stagePlan);
        });
    }

    /**
     * 更新repayplan
     *
     * @param repayPlanItemList
     * @param currRepayPlanItemBoMap
     */
    private void updateRepayPlan(List<RepayPlanItemBo> repayPlanItemList, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap) {
        clearingRepayRepository.updateRepayPlanByDueAdjust(repayPlanItemList, currRepayPlanItemBoMap);
    }

    private List<RepayPlanItemBo> checkUnChangeRepayPlan(List<RepayPlanItemBo> changeRepayPlanItemList, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap) {
        return changeRepayPlanItemList.stream().filter(repayPlanItemBo ->
                ClearingCompareHelper.ifChangeComponent(repayPlanItemBo, currRepayPlanItemBoMap.get(repayPlanItemBo.getStageNo()), ClearingCompareHelper.COMPARE_REPAY_SUCCESS)).collect(Collectors.toList());

    }

    /**
     * 检测是否存在该还款计划 不存在则同步
     *
     * @param stageOrder
     */
    private Map<Integer, RepayPlanItemBo> checkAndSyncPlan(StageOrder stageOrder) {
        List<RepayPlanItemBo> currRepayPlanList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        if (CollectionUtils.isEmpty(currRepayPlanList)) {
            ClearingHistoryDataSyncReq historyDataSyncReq = ClearingHistoryDataSyncReq.builder()
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .bank(stageOrder.getFund())
                    .build();
            clearingDataSyncService.clearingDataSync(historyDataSyncReq);
            currRepayPlanList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        }
        // 从 extra_component 字段中获取应还、已还、未还的轻资产AMC资产管理费
        for (RepayPlanItemBo repayPlanItemBo : currRepayPlanList) {
            ClearingExtraComponentBo extraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(repayPlanItemBo.getExtraComponent());
            repayPlanItemBo.setDueAmcServiceFee(checkOrDefault(extraComponentBo.getDueAmcServiceFee()));
            repayPlanItemBo.setActualRepaidAmcServiceFee(checkOrDefault(extraComponentBo.getRepaidAmcServiceFee()));
            repayPlanItemBo.setUnpaidAmcServiceFee(checkOrDefault(extraComponentBo.getUnpaidAmcServiceFee()));
        }
        return currRepayPlanList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
    }

    /**
     * 构建还款计划项的功能
     * 该功能根据给定的还款计划和当前还款计划项的映射，创建一个新的还款计划项业务对象
     *
     * @param stageOrder             当前分期订单信息，用于设置还款计划项的订单ID和分期订单号
     * @param currRepayPlanItemBoMap 当前所有还款计划项的映射，键为分期编号，值为还款计划项业务对象
     * @return Function<RepayPlanStoreResult.RepayPlan, RepayPlanItemBo> 一个函数，接受还款计划并返回对应的还款计划项业务对象
     */
    public static Function<RepayPlanStoreResult.RepayPlan, RepayPlanItemBo> buildItem(StageOrder stageOrder, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap) {

        return (assetPlan -> {
            RepayPlanItemBo itemBo = new RepayPlanItemBo();
            // 从映射中获取当前分期的还款计划项业务对象，并复制属性到新的对象中
            RepayPlanItemBo repayPlanItemBo = currRepayPlanItemBoMap.get(assetPlan.getStageNo());
            BeanUtils.copyProperties(repayPlanItemBo, itemBo);
            itemBo.setOrderId(stageOrder.getId().longValue());
            itemBo.setStageOrderNo(stageOrder.getStageOrderNo());
            // 设置分期状态，资方状态 PAY_OFF为结清，否则为未结清
            itemBo.setFundStatus(BankPlanStatusEnum.PAY_OFF.equals(assetPlan.getCurrentStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
            // 设置还款成功时间，如果未提供，则不做更新
            itemBo.setFundRepaidTime(Optional.ofNullable(assetPlan.getRepaySuccessDate()).orElse(itemBo.getFundRepaidTime()));
            // 设置当前更新的时间
            itemBo.setLastPenaltyDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
            // 构建应还金额
            buildDueAmount(itemBo, assetPlan);
            // 构建实还金额
            buildActualAmount(itemBo, assetPlan);
            // 构建未还金额
            buildUnpaidAmount(itemBo, itemBo);
            if (ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == itemBo.getFundStatus()) {
                // 默认还款方式，为线上
                itemBo.setRepayMode(RepayModeEnum.ONLINE.name());
                // 判断是否为提前还款
                itemBo.setAheadStatus(checkEarlyRepay(stageOrder, itemBo));
            }
            // 根据资方的实还金额，重新判断分期状态，如果实还金额大于 0，则认为是部分还款
            itemBo.setFundStatus(setFundStatus(itemBo));
            // 还呗的分期状态时间，以资方为准
            itemBo.setHbStatus(itemBo.getFundStatus());
            itemBo.setHbRepaidTime(itemBo.getFundRepaidTime());

            // 判断是否有实还
            boolean haveActualAmount = Optional.ofNullable(itemBo.getActualRepaidTotalAmount()).orElse(0) > 0;
            // 判断未还是否为 0
            boolean unpaidTotalAmount = Optional.ofNullable(itemBo.getUnpaidTotalAmount()).orElse(0) == 0;

            // 如果有实还金额 或者 未还金额为0，且还款时间不为空，则更新实际还款日期和还款标签，并设置资方渠道
            if ((haveActualAmount || unpaidTotalAmount) && itemBo.getFundRepaidTime() != null) {
                // 设置结算日期
                itemBo.setLastActualRepaidDate(DateUtils.dateToString(itemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
                // 轻资产默认分润
                itemBo.setActualLabel(ClearingRepayLabelEnum.BENEFIT.getCode());
                ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
                // 设置扣款渠道，轻资产默认都是资方扣款
                if (StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel())) {
                    clearingExtraComponentBo.setDeductChannel(itemBo.getFund());
                    itemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
                }
            }

            // 记录应还、已还、未还的AMC资产管理费
            ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
            ClearingCommonHelper.calculateAndSetExtraComponentAmcServiceFee(clearingExtraComponentBo, assetPlan);
            itemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));

            return itemBo;
        });
    }

    private static Boolean checkEarlyRepay(StageOrder stageOrder, RepayPlanItemBo itemBo) {
        return itemBo.getAgreedRepayDate().compareTo(DateUtils.getStartTimeOfDay(itemBo.getFundRepaidTime())) > 0;
    }


    /**
     * 设置资金状态
     * 此方法根据还款计划项的相关属性来确定资金状态它是根据未还总金额、已还总金额和资金还款时间来判断的
     *
     * @param itemBo 还款计划项的业务对象，包含了还款计划的详细信息
     * @return 返回资金状态的字节码，表示全部还款、部分还款或未还款
     */
    private static Byte setFundStatus(RepayPlanItemBo itemBo) {
        // 如果资金状态已经是全部还款，则直接返回全部还款状态
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == itemBo.getFundStatus()) {
            return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
        }
        // 如果未还总金额为0且资金还款时间不为空，则认为是全部还款
        if (Optional.ofNullable(itemBo.getUnpaidTotalAmount()).orElse(0).intValue() == 0 && itemBo.getFundRepaidTime() != null) {
            return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
        }
        // 如果实际已还总金额大于0且资金还款时间不为空，则认为是部分还款
        if (Optional.ofNullable(itemBo.getActualRepaidTotalAmount()).orElse(0) > 0 && itemBo.getFundRepaidTime() != null) {
            return ClearingRepayPlanStatusEnum.PART_REPAY.getCode();
        }
        // 如果上述条件都不满足，则认为是未还款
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
        // 应还AMC资产管理费用
        itemBo.setDueAmcServiceFee(checkOrDefault(assetPlan.getAmcServiceFee()));
        // 总费用
        int dueTotalAmount = IntegerMathUtil.add(itemBo.getDuePrincipal(), itemBo.getDueBreachOverdue(), itemBo.getDueBreachEarlySettle(),
                itemBo.getDueFee(), itemBo.getDueCharge(), itemBo.getDuePenalty(), itemBo.getDueInterest(), itemBo.getDueAmcServiceFee());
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
        Map<String, Integer> realComponentMap = assetPlan.getRealComponents() == null ? new HashMap<>() : assetPlan.getRealComponents().stream().collect(Collectors.toMap(BankStagePlanBo.BalanceItem::getType, BankStagePlanBo.BalanceItem::getAmount));
        itemBo.setActualRepaidPrincipal(checkOrDefault(realComponentMap.get(ComponentsEnum.PRINCIPAL.name())));
        itemBo.setActualRepaidInterest(checkOrDefault(realComponentMap.get(ComponentsEnum.FEE.name())));
        itemBo.setActualRepaidPenalty(checkOrDefault(realComponentMap.get(ComponentsEnum.INTEREST.name())));
        itemBo.setActualRepaidCharge(checkOrDefault(realComponentMap.get(ComponentsEnum.WARRANTY_FEE.name())));
        itemBo.setActualRepaidBreachOverdue(checkOrDefault(realComponentMap.get(ComponentsEnum.LATE_FEE.name())));
        itemBo.setActualRepaidBreachEarlySettle(checkOrDefault(realComponentMap.get(ComponentsEnum.EARLY_SETTLE_FEE.name())));
        itemBo.setActualRepaidFee(checkOrDefault(realComponentMap.get(ComponentsEnum.MERCHANT_FEE.name())));
        itemBo.setActualRepaidAmcServiceFee(checkOrDefault(realComponentMap.get(AMC_FEE.name())));
        int actualTotalAmount = IntegerMathUtil.add(itemBo.getActualRepaidPrincipal(), itemBo.getActualRepaidPenalty(), itemBo.getActualRepaidInterest(), itemBo.getActualRepaidBreachOverdue(),
                itemBo.getActualRepaidBreachEarlySettle(), itemBo.getActualRepaidFee(), itemBo.getActualRepaidCharge(), itemBo.getActualRepaidAmcServiceFee());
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
        buildBo.setUnpaidAmcServiceFee(IntegerMathUtil.minus(buildBo.getDueAmcServiceFee(), sourceBo.getActualRepaidAmcServiceFee()));
        buildBo.setUnpaidReduAmount(buildBo.getDueReduAmount());
        int unpaidTotalAmount = IntegerMathUtil.add(buildBo.getUnpaidPrincipal(), buildBo.getUnpaidPenalty(), buildBo.getUnpaidInterest(), buildBo.getUnpaidBreachOverdue(),
                buildBo.getUnpaidBreachEarlySettle(), buildBo.getUnpaidFee(), buildBo.getUnpaidCharge(), buildBo.getUnpaidAmcServiceFee());
        unpaidTotalAmount -= Optional.ofNullable(buildBo.getDueReduAmount()).orElse(0);
        buildBo.setUnpaidTotalAmount(unpaidTotalAmount);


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

    protected String lockKey(String bank, String stageOrderNo) {
        return ClearingCommonHelper.lockKey(bank, stageOrderNo);
    }


    protected static Integer checkOrDefault(Integer val) {
        return ClearingCheckHelper.checkOrDefault(val);
    }

    /**
     * 发送轻资产订单结清消息
     *
     * @param orderNo
     */
    private void sendOrderPayOffMessage(String orderNo) {
        orderPayOffProducer.sendOrderPayOffMessage(orderNo);
    }


    public boolean syncGrayPlan(String bank, String uid) {
        try {
            String businessType = StandardBusinessTypeEnum.SYNC_PLAN_2_FUND.name();
            Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
            if (!businessGrayBanks.containsKey(businessType)) {
                return false;
            }
            // 如果配置了该策略，且配置了全量，则返回 true
            JSONObject jsonObject = businessGrayBanks.get(businessType);
            if (jsonObject.containsKey("ALL")) {
                return fundConfigService.ifLightAsset(bank);
            }
            // 是否包含bank
            if (jsonObject.containsKey(bank)) {
                // 匹配 uid 前缀 ，如果前缀匹配则返回 true
                // 如果配置的是空，则默认是全部 uid 皆可
                List<String> uidPrefix = jsonObject.getJSONArray(bank).toJavaList(String.class);
                return CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0);
            }
            return false;

        } catch (Exception e) {
            log.warn("灰度校验失败,{},{}", bank, uid, e);
            return false;
        }
    }

}
