package cn.caijiajia.repayengine.service.monitor.incomeresulttoas;

import cn.caijiajia.accountsettlement.common.constant.DeductChannelEnum;
import cn.caijiajia.accountsettlement.common.constant.PayOffEnum;
import cn.caijiajia.accountsettlement.common.constant.RepayWayEnum;
import cn.caijiajia.accountsettlement.common.dto.settlementnotice.StageDto;
import cn.caijiajia.accountsettlement.common.request.settlementnotice.OrderStagePayOffReq;
import cn.caijiajia.accountsettlement.common.request.settlementnotice.OrderStageReq;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayengine.client.feign.AccountSettlementClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.FeignMethodUrlConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.impl.event.handler.PushIncomeResultToAsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/12/4
 */
@Slf4j
@Service
public class IncomeResultToAsService {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private ConfigFunctions configFunction;

    @Autowired
    private RepayEngineFunctions repayEngineFunctions;

    @Autowired
    private AccountSettlementClient accountSettlementClient;

    @Autowired
    private IEventService eventService;

    /**
     * 将入账试算的提前结清标识更新到借款订单上下文中
     *
     * @param repayContext 还款流程上下文
     * @param repayTrialBo 试算上下文
     */
    public static void assembleEarlySettleForStageOrderContext(RepayApplyContext repayContext, RepayTrialBoV3 repayTrialBo) {
        if (repayContext.getStageOrderContextMap() == null) {
            repayContext.setStageOrderContextMap(Maps.newHashMap());
        }
        Map<String, StageOrderContext> stageOrderContextMap = repayContext.getStageOrderContextMap();
        repayTrialBo.getOrderRepayTrialList().forEach(orderRepayTrial -> {
            stageOrderContextMap.computeIfAbsent(orderRepayTrial.getStageOrderNo(), stageOrderNo ->
                    StageOrderContext.builder()
                            .stageOrderNo(stageOrderNo)
                            .build()
            );
            stageOrderContextMap.get(orderRepayTrial.getStageOrderNo()).setEarlySettleType(orderRepayTrial.getEarlySettleTypeEnum());
        });
    }

    /**
     * @param repayApplyBo          用户还款提交分期列表
     * @param stageOrderContextMap  借款订单上下文
     * @param deductBillSuccessList 扣款成功扣款单列表
     * @param stageOrderWrapperList 用户还款提交订单最新还款计划
     */
    public void pushIncomeResultToAs(RepayApplyBo repayApplyBo, Map<String, StageOrderContext> stageOrderContextMap, List<DeductBill> deductBillSuccessList, RepayApply repayApply, List<StageOrderWrapper> stageOrderWrapperList) {
        if (stageOrderContextMap == null) {
            stageOrderContextMap = Maps.newHashMap();
        }
        try {
            doPushIncomeResultToAs(repayApplyBo, stageOrderContextMap, deductBillSuccessList, repayApply, stageOrderWrapperList);
        } catch (Exception e) {
            RE_LOG.warn(e, "将入账结果推送到结算系统「pushIncomeResultToAs」发生异常");
            throw e;
        }
    }

    private void doPushIncomeResultToAs(RepayApplyBo repayApplyBo, Map<String, StageOrderContext> stageOrderContextMap, List<DeductBill> deductBillSuccessList, RepayApply repayApply, List<StageOrderWrapper> stageOrderWrapperList) {
        OrderStageReq req = buildOrderStageReq(repayApplyBo, stageOrderContextMap, deductBillSuccessList, repayApply, stageOrderWrapperList);
        if (CollectionUtils.isNotEmpty(req.getOrderStagePayOffReqList())) {
            pushIncomeResultToAs(req, repayApply.getRepayApplyNo());
        }
    }

    private void pushIncomeResultToAs(OrderStageReq req, String repayApplyNo) {
        try {
            accountSettlementClient.pushIncomeResult(req);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("向结算系统推送入账结果数据，推送发生异常", req));
            saveEvent(req, repayApplyNo);
        }
    }

    private void saveEvent(OrderStageReq req, String repayApplyNo) {
        try {
            eventService.saveEvent(PushIncomeResultToAsHandler.buildEvent(req, repayApplyNo), CommonConst.REPAY_ENGINE);
        } catch (RuntimeException e) {
            if (REUtils.isDuplicateKeyException(e)) {
                RE_LOG.warn(e, LogPayLoad.of("向结算系统推送入账结果数据，异步推送任务写入重复", req));
                return;
            }
            throw e;
        }
    }

    /**
     * @param stageOrderContextMap  借款订单上下文
     * @param deductBillSuccessList 扣款成功扣款单列表
     * @param stageOrderWrapperList 用户还款提交订单最新还款计划
     */
    private OrderStageReq buildOrderStageReq(RepayApplyBo repayApplyBo, Map<String, StageOrderContext> stageOrderContextMap, List<DeductBill> deductBillSuccessList, RepayApply repayApply, List<StageOrderWrapper> stageOrderWrapperList) {
        Map<String, StageOrderWrapper> stageOrderMap = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getOrderNo, Function.identity()));
        Map<String, List<StagePlanItem>> map = Maps.newHashMap();
        repayApplyBo.getStagePlanItemList().forEach(item -> {
            map.computeIfAbsent(item.getStageOrderNo(), key -> Lists.newArrayList());
            map.get(item.getStageOrderNo()).add(item);
        });

        Set<String> splitAccountStagePlanNoSet = buildSplitAccountStagePlanNoList(repayApplyBo, deductBillSuccessList);

        return OrderStageReq.builder()
                .orderStagePayOffReqList(map.entrySet().stream()
                        .map(entry -> buildOrderReq(stageOrderMap.get(entry.getKey()), entry.getValue(), stageOrderContextMap.get(entry.getKey()), deductBillSuccessList, repayApply, splitAccountStagePlanNoSet))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .collect(Collectors.toList()))
                .build();
    }

    private Set<String> buildSplitAccountStagePlanNoList(RepayApplyBo repayApplyBo, List<DeductBill> deductBillSuccessList) {
        if (!repayEngineFunctions.vh310(repayApplyBo.getGrayVersion()) && repayApplyBo.getRepayCategory() != RepayCategory.BILL) {
            if (configFunction.pushIncomeResultBank(deductBillSuccessList.get(0).getAssetBank().name()) && BooleanUtils.isTrue(deductBillSuccessList.get(0).getExtInfo().getMultiShare())) {
                Set<String> set = Sets.newHashSet();
                set.addAll(repayApplyBo.getStagePlanItemList().stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList()));
                return set;
            }
            return null;
        }
        Set<String> set = Sets.newHashSet();
        deductBillSuccessList.stream().map(DeductBill::fetchExtInfo).forEach(deductBillExtInfo -> {
            // 在新流程中需保证，只有在需分账时，multiShare才能设值
            if (BooleanUtils.isNotTrue(deductBillExtInfo.getMultiShare())) {
                return;
            }
            set.addAll(deductBillExtInfo.getRepayStagePlanInfo().stream()
                    .map(DeductBillStageOrderComponent::getStagePlanList)
                    .flatMap(Collection::stream)
                    .map(DeductBillStageOrderComponent.StagePlanInfo::getStagePlanNo)
                    .collect(Collectors.toList()));
        });
        return set;
    }

    /**
     * @param stageOrder                 单订单用户还款提交订单最新还款计划
     * @param repayPlanList              单订单用户还款提交分期列表
     * @param stageOrderContext          借款订单上下文
     * @param deductBillList             扣款成功扣款单列表
     * @param splitAccountStagePlanNoSet 分账涉及到的分期列表
     */
    private Optional<OrderStagePayOffReq> buildOrderReq(StageOrderWrapper stageOrder, List<StagePlanItem> repayPlanList, StageOrderContext stageOrderContext, List<DeductBill> deductBillList, RepayApply repayApply, Set<String> splitAccountStagePlanNoSet) {
        if (stageOrder == null || CollectionUtils.isEmpty(repayPlanList)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.ACCOUNT_SETTLEMENT_CALL_ERROR,
                    "stageOrder:" + (stageOrder != null) + ", planList:" + CollectionUtils.size(repayPlanList));
        }
        if (!configFunction.pushIncomeResultToAs(stageOrder.getBank(), stageOrder.getAssetId())) {
            return Optional.empty();
        }
        Map<String, StageOrderWrapper.StagePlan> planMap = stageOrder.getStagePlanList().stream().collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        List<StageOrderWrapper.StagePlan> repayPlanLatestList = repayPlanList.stream()
                .map(plan -> planMap.get(plan.getStagePlanNo()))
                .collect(Collectors.toList());

        List<StageOrderWrapper.StagePlan> repayPlanPayOffList = repayPlanLatestList.stream()
                .filter(item -> StagePlanStatus.PAY_OFF.name().equals(item.getLendStatus()))
                .sorted(Comparator.comparingInt(StageOrderWrapper.StagePlan::getStageNo))
                .collect(Collectors.toList());

        if (repayPlanPayOffList.isEmpty()) {
            return Optional.empty();
        }
        OrderStagePayOffReq req = new OrderStagePayOffReq();
        req.setBank(stageOrder.getBank().name());
        req.setAssetId(stageOrder.getAssetId());
        req.setProduct(stageOrder.getProduct() != null ? stageOrder.getProduct().name() : stageOrder.getBusinessType().name());
        req.setOrderEarlyPayOff(isEarlySettleUp(repayPlanLatestList, stageOrderContext == null ? null : stageOrderContext.getEarlySettleType(), BooleanUtils.isTrue(deductBillList.get(0).fetchExtInfo().getEarlySettle())));
        req.setOrderNo(stageOrder.getOrderNo());

        List<StageDto> rtnPlanList = stageOrder.getStagePlanList().stream()
                .filter(plan -> plan.getStageNo() >= repayPlanPayOffList.get(0).getStageNo())
                .sorted(Comparator.comparingInt(StageOrderWrapper.StagePlan::getStageNo))
                .map(plan -> buildStageDto(plan, repayApply, splitAccountStagePlanNoSet,deductBillList))
                .collect(Collectors.toList());

        req.setStageList(rtnPlanList);
        return Optional.of(req);
    }

    /**
     * 判断分期是否是提前结清
     */
    public boolean isEarlySettleUp(List<StageOrderWrapper.StagePlan> planInfoList, EarlySettleTypeEnum earlySettleType, boolean earlySettle) {
        if (planInfoList.stream().anyMatch(item -> StagePlanStatus.getUnderLendingStatus().contains(item.getLendStatus()))) {
            return false;
        }
        if (earlySettleType == null) {
            return earlySettle;
        }
        return earlySettleType == EarlySettleTypeEnum.ALL_EARLY_SETTLE;
    }

    private StageDto buildStageDto(StageOrderWrapper.StagePlan stagePlan, RepayApply repayApply, Set<String> splitAccountStagePlanNoSet,List<DeductBill> deductBillList) {
        PayOffEnum payOffEnum = null;
        Date actualRepayDate = null;
        int actualAmount = 0;
        if (StagePlanStatus.getUnderLendingStatus().contains(stagePlan.getLendStatus())) {
            if (ExceedStatus.getExceed().contains(stagePlan.getExceedStatus())) {
                payOffEnum = PayOffEnum.EXCEED_UN_PAY_OFF;
            } else {
                payOffEnum = PayOffEnum.UN_PAY_OFF;
            }
            actualRepayDate = null;
        }
        if (StagePlanStatus.PAY_OFF.name().equals(stagePlan.getLendStatus())) {
            int flagNum = DateUtil.compareDate(stagePlan.getRepaidAt(), stagePlan.getRepaymentDate());
            if (flagNum == -1) {
                payOffEnum = PayOffEnum.EARLY_PAY_OFF;
            } else if (flagNum == 0) {
                payOffEnum = PayOffEnum.PAY_OFF;
            } else {
                payOffEnum = PayOffEnum.EXCEED_PAY_OFF;
            }

            actualRepayDate = stagePlan.getRepaidAt();
            actualAmount = stagePlan.getAmount();
        }
        RepayWayEnum repayWayEnum;
        if (RepayWay.AO_OFFLINE.equals(repayApply.getRepayWay())) {
            repayWayEnum = RepayWayEnum.OFFLINE;
        } else if (FeignMethodUrlConst.ADD_BATCH.equals(ConvertUtils.convertExtInfo(repayApply.getExtField()).get(FeignMethodUrlConst.BATCH_FLAG))) {
            //未还款的分期也默认ONLINE
            repayWayEnum = RepayWayEnum.OFFLINE_LITTLE_BATCH_DEDUCTION;
        } else {
            repayWayEnum = RepayWayEnum.ONLINE;
        }
        return StageDto.builder()
                .stage(stagePlan.getStageNo())
                .repayDate(stagePlan.getRepaymentDate())
                .payOffEnum(payOffEnum)
                .amount(stagePlan.getAmount())
                .actualAmount(actualAmount)
                .actualRepayDate(actualRepayDate)
                .repayWay(repayWayEnum)
                .principal(stagePlan.getPrincipal())
                .isSplitAmount(buildSplitAccount(stagePlan, splitAccountStagePlanNoSet))
                .splitAmount(buildSplitAccount(stagePlan, splitAccountStagePlanNoSet))
                .deductChannel(getPayChannel(deductBillList))
                .build();
    }

    private DeductChannelEnum getPayChannel(List<DeductBill> deductBillList){
        if(configFunction.pushIncomeResultBank(deductBillList.get(0).getAssetBank().name())){
            //此处只针对西安、秦农资方，配合结算改造使用，西安、秦农一笔还款只会有一种扣款渠道，
            return DeductChannelEnum.valueOf(deductBillList.get(0).getPayChannel().name());
        }
        return null;
    }

    private Boolean buildSplitAccount(StageOrderWrapper.StagePlan stagePlan, Set<String> splitAccountStagePlanNoSet) {
        if (splitAccountStagePlanNoSet == null) {
            return false;
        }
        return splitAccountStagePlanNoSet.contains(stagePlan.getStagePlanNo());
    }
}
