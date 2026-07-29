package cn.caijiajia.repayengine.service.assetbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.FunSwitchCode;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderLendSnapshotWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StagePlanLendSnapshotWrapper;
import cn.caijiajia.repayengine.repository.dto.TRepaymentPayItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItemExample;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentStagePlanItemMapper;
import cn.caijiajia.repayengine.service.assetbank.focusloancore.FocusLoanCoreIncomeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.dcp.service.DcpLoanCoreService;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.impl.event.handler.IncomeNotifyHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.impl.repaymentbill.RepaymentBillServiceImpl;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentStagePlanItemService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.sunline.cls.param.enums.BnpTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/08/26 11:56
 */
@Slf4j
@Service
public class BankGateWayIncomeNotifyService {
    private static final RELog RE_LOG = RELog.of(log);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private FocusLoanCoreIncomeNotifyService focusLoanCoreIncomeNotifyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private DcpLoanCoreService dcpLoanCoreService;
    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private RepayEngineFunctions functions;
    @Autowired(required = false)
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;
    @Autowired
    private RepaymentBillServiceImpl repaymentBillService;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;
    @Autowired
    private IRepaymentStagePlanItemService repaymentStagePlanItemService;
    @Autowired
    private IEventService eventService;

    public void incomeNotifyToBank(RepayApplyBo repayApplyBo) {
        Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap = repayApplyBo.getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        repaymentBillHandleForDcpMap.forEach((repaymentBillNo, repaymentBillHandleForDcp) -> {
            List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList();
            if (repayTrialPlanListComponentList.stream().noneMatch(planListComponent -> configFunctions.focusLoanCore(planListComponent.getAssetBank(), planListComponent.getAssetId()))) {
                return;
            }
            List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repaymentBillNo);
            deductBillList = deductBillList.stream()
                    .filter(item -> item.getDeductStatus() == DeductStatus.RECORD_SUCCESS)
                    .filter(item -> item.getPayType() != PayType.DEDUCT_PAY && item.getPayType() != PayType.COUPON_PAY)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(deductBillList)) {
                return;
            }
            focusLoanCoreIncomeNotifyService.incomeNotify4FocusLoanCore(deductBillList, repayApplyBo, repayApplyBo.getStagePlanItemList());
        });

        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = repayApplyBo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::fetchUnmergeRepayTrialPlanListComponentList)
                .flatMap(Collection::stream)
                .filter(component -> configFunctions.incomeNotify(component.getAssetBank(), component.getAssetId()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repayTrialPlanListComponentList)) {
            return;
        }
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        if (deductBillList.stream().noneMatch(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS)) {
            return;
        }
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        doIncomeNotify(repayApplyBo, repayTrialPlanListComponentList, repayApply,deductBillList.get(0));
    }

    private void doIncomeNotify(RepayApplyBo repayApplyBo, List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, RepayApply repayApply,DeductBill deductBill) {
        List<StageOrderWrapper> stageOrderWrapperList = dcpLoanCoreService.queryStageOrderWrapperList(repayApplyBo.getUid(), repayTrialPlanListComponentList, null);
        for (StageOrderWrapper stageOrderWrapper : stageOrderWrapperList) {
            for (StageOrderWrapper.StagePlan stagePlan : stageOrderWrapper.getStagePlanList()) {
                stagePlan.setStageOrderNo(stageOrderWrapper.getStageOrderNo());
            }
        }
        Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        List<IncomeNotify.NotifyPlan> notifyPlanList = buildNotifyPlans(repayApplyBo.getInComeComponentList(), stagePlanMap,null);
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = classifyNotifyPlanListByStageOrderNo(notifyPlanList);

        List<IncomeNotify> incomeNotifyList = buildIncomeNotifyList(repayTrialPlanListComponentList, stageOrderWrapperByOrderNoMap, repayApply, notifyPlanListByOrderNoMap,deductBill,repayApplyBo.getDcpEarlyRepayCurrPlanFlag());
        incomeNotify(incomeNotifyList);
    }

    private Map<String, List<IncomeNotify.NotifyPlan>> classifyNotifyPlanListByStageOrderNo(List<IncomeNotify.NotifyPlan> notifyPlanList) {
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = Maps.newHashMap();
        for (IncomeNotify.NotifyPlan notifyPlan : notifyPlanList) {
            notifyPlanListByOrderNoMap.putIfAbsent(notifyPlan.getStageOrderNo(), Lists.newArrayList());
            notifyPlanListByOrderNoMap.get(notifyPlan.getStageOrderNo()).add(notifyPlan);
        }
        return notifyPlanListByOrderNoMap;
    }

    private List<IncomeNotify.NotifyPlan> buildNotifyPlans(List<StagePlanRepayComponent> inComeComponentList, Map<String, StageOrderWrapper.StagePlan> stagePlanMap,Map<String, StagePlanLendSnapshotWrapper> stagePlanLendSnapshotMap) {
        List<IncomeNotify.NotifyPlan> notifyPlanList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(inComeComponentList) || MapUtils.isEmpty(stagePlanMap)) {
            return Lists.newArrayList();
        }
        inComeComponentList = inComeComponentList.stream()
                .filter(plan -> stagePlanMap.containsKey(plan.getStagePlanNo()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(inComeComponentList)) {
            return Lists.newArrayList();
        }
        //可能出现多扣款单入账同分期，此处进行聚合处理。
        List<StagePlanRepayComponent> reBuildInComeComponentList = reBuildInComeComponentByPlanNo(inComeComponentList);
        reBuildInComeComponentList.forEach(incomeComponentInfo -> {
            StageOrderWrapper.StagePlan stagePlan = stagePlanMap.get(incomeComponentInfo.getStagePlanNo());
            IncomeNotify.NotifyPlan notifyPlan = IncomeNotify.NotifyPlan.builder()
                    .stageOrderNo(stagePlan.getStageOrderNo())
                    .leftAmount(stagePlan.getLeftAmount())
                    .status(stagePlan.getLendStatus())
                    .stageNo(stagePlan.getStageNo())
                    .realRepayAmount(incomeComponentInfo.getRepayComponentInfoList().stream().mapToInt(RepayComponentInfo::getRepayAmount).sum())
                    .totalAmount(incomeComponentInfo.getRepayComponentInfoList().stream().mapToInt(RepayComponentInfo::getRepayAmount).sum())
                    .principle(sumComponentAmount(ComponentsEnum.PRINCIPAL, incomeComponentInfo.getRepayComponentInfoList()))
                    .fee(sumComponentAmount(ComponentsEnum.FEE, incomeComponentInfo.getRepayComponentInfoList()))
                    .interest(sumComponentAmount(ComponentsEnum.INTEREST, incomeComponentInfo.getRepayComponentInfoList()))
                    .lateFee(sumComponentAmount(ComponentsEnum.LATE_FEE, incomeComponentInfo.getRepayComponentInfoList()))
                    .warrantyFee(sumComponentAmount(ComponentsEnum.WARRANTY_FEE, incomeComponentInfo.getRepayComponentInfoList()))
                    .merchantFee(sumComponentAmount(ComponentsEnum.MERCHANT_FEE, incomeComponentInfo.getRepayComponentInfoList()))
                    .prepaymentFee(sumComponentAmount(ComponentsEnum.EARLY_SETTLE_FEE, incomeComponentInfo.getRepayComponentInfoList()))
                    .feeFree(stagePlan.getWorkOrderFeeDownAmount())
                    .interestFree(stagePlan.getWorkOrderInterestDownAmount())
                    .warrantyFeeFree(stagePlan.getWorkOrderWarrantyFeeDownAmount())
                    .prepaymentFeeFree(stagePlan.getWorkOrderEarlySettleFeeDownAmount())
                    .leftPrinciple(stagePlan.getLeftPrincipal())
                    .leftFee(stagePlan.getLeftFee())
                    .leftInterest(stagePlan.getLeftInterest())
                    //大兴安岭农商新增以下四项 需显性配置才stagePlanLendSnapshotMap才不会为null
                    .schdTotalAmount(sumSchdTotalAmt(MapUtils.isEmpty(stagePlanLendSnapshotMap) ? null : stagePlanLendSnapshotMap.get(incomeComponentInfo.getStagePlanNo())))
                    .schdPrinciple(sumSchdComponentAmount(BnpTypeEnum.PRINCIPAL.getBnpType(),MapUtils.isEmpty(stagePlanLendSnapshotMap) ? null : stagePlanLendSnapshotMap.get(incomeComponentInfo.getStagePlanNo())))
                    .schdFee(sumSchdComponentAmount(BnpTypeEnum.INTEREST.getBnpType(),MapUtils.isEmpty(stagePlanLendSnapshotMap) ? null : stagePlanLendSnapshotMap.get(incomeComponentInfo.getStagePlanNo())))
                    .schdWarrantyFee(sumSchdComponentAmount(BnpTypeEnum.GUARANTEE_FEE.getBnpType(),MapUtils.isEmpty(stagePlanLendSnapshotMap) ? null : stagePlanLendSnapshotMap.get(incomeComponentInfo.getStagePlanNo())))
                    .build();
            notifyPlanList.add(notifyPlan);
        });
        return notifyPlanList;
    }

    private Integer sumSchdComponentAmount(String componentType, StagePlanLendSnapshotWrapper stagePlanLendSnapshotWrapper) {
        if(stagePlanLendSnapshotWrapper == null || CollectionUtils.isEmpty(stagePlanLendSnapshotWrapper.getStagePlanComponentInfoList())){
            return null;
        }
        return stagePlanLendSnapshotWrapper.getStagePlanComponentInfoList()
                .stream().filter(item -> componentType.equals(item.getBnpType()))
                .mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getSchdAmt(), 0))
                .sum();
    }

    private List<StagePlanRepayComponent> reBuildInComeComponentByPlanNo(List<StagePlanRepayComponent> inComeComponentList) {
        List<StagePlanRepayComponent> reBuildInComeList = Lists.newArrayList();
        Map<String, List<StagePlanRepayComponent>> stagePlanRepayComponentMap = inComeComponentList.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStagePlanNo, Collectors.toList()));
        stagePlanRepayComponentMap.forEach((planNo,stagePlanRepayComponentList)->{
            reBuildInComeList.add(StagePlanRepayComponent.builder()
                    .stageOrderNo(stagePlanRepayComponentList.get(0).getStageOrderNo())
                    .stagePlanNo(planNo)
                    .stageNo(stagePlanRepayComponentList.get(0).getStageNo())
                    .billNo(stagePlanRepayComponentList.get(0).getBillNo())
                    .repayComponentInfoList(buildComponentInfoList(stagePlanRepayComponentList.stream().map(StagePlanRepayComponent::getRepayComponentInfoList).flatMap(Collection::stream).collect(Collectors.toList())))
                    .build());
        });
        return reBuildInComeList;
    }


    private List<RepayComponentInfo> buildComponentInfoList(List<RepayComponentInfo> repayComponentInfoList) {
        if(CollectionUtils.isEmpty(repayComponentInfoList)){
            return Lists.newArrayList();
        }
        List<RepayComponentInfo> repayComponentInfoRespList = Lists.newArrayList();
        Map<ComponentsEnum, List<RepayComponentInfo>> componentInfoMap = repayComponentInfoList.stream().collect(Collectors.groupingBy(RepayComponentInfo::getComponentsEnum, Collectors.toList()));

        componentInfoMap.forEach((componentsEnum,repayComponentInfoItemList)->{
            repayComponentInfoRespList.add(RepayComponentInfo.builder()
                    .componentsEnum(componentsEnum)
                    .repayAmount(repayComponentInfoItemList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getRepayAmount(), 0)).sum())
                    .totalAmount(repayComponentInfoItemList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getTotalAmount(), 0)).sum())
                    .leftAmount(repayComponentInfoItemList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getLeftAmount(), 0)).sum())
                    .build());
        });
        return repayComponentInfoRespList;
    }


    private Integer sumSchdTotalAmt(StagePlanLendSnapshotWrapper stagePlanLendSnapshotWrapper) {
        if(stagePlanLendSnapshotWrapper == null || CollectionUtils.isEmpty(stagePlanLendSnapshotWrapper.getStagePlanComponentInfoList())){
            return null;
        }
        return stagePlanLendSnapshotWrapper.getStagePlanComponentInfoList().stream()
                .filter(item -> item.getSchdAmt() != null)
                .mapToInt(StagePlanLendSnapshotWrapper.StagePlanComponentInfo::getSchdAmt)
                .sum();
    }

    private Integer sumComponentAmount(ComponentsEnum componentsEnum, List<RepayComponentInfo> repayComponentInfoList) {
        return repayComponentInfoList.stream().filter(item -> componentsEnum == item.getComponentsEnum()).mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getRepayAmount(), 0)).sum();
    }

    private List<IncomeNotify> buildIncomeNotifyList(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap, RepayApply repayApply,
                                                     Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap,DeductBill deductBill,Boolean earlyRepayCurrPlan) {
        List<IncomeNotify> incomeNotifyList = Lists.newArrayList();
        for (RepayTrialPlanListComponent repayTrialPlanListComponent : repayTrialPlanListComponentList) {
            if (!configFunctions.incomeNotify(repayTrialPlanListComponent.getAssetBank(), repayTrialPlanListComponent.getAssetId())) {
                continue;
            }
            Set<String> stageOrderSet = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getStageOrderNo).collect(Collectors.toSet());
            IncomeNotify incomeNotifyTemplate = IncomeNotify.builder()
                    .bizSerial(repayApply.getRepayApplyNo())
                    .bank(repayTrialPlanListComponent.getAssetBank().name())
                    .uid(repayApply.getUid())
                    .repaymentDate(repayApply.getCreateAt())
                    .ext("{}")
                    .build();
            notifyPlanListByOrderNoMap.forEach((stageOrderNo, notifyPlanListByOrderNo) -> {
                if (!stageOrderSet.contains(stageOrderNo)) {
                    return;
                }
                IncomeNotify incomeNotify = JSON.parseObject(JSON.toJSONString(incomeNotifyTemplate), IncomeNotify.class);
                incomeNotify.setBizSerial(incomeNotify.getBizSerial() + "-" + stageOrderNo);
                incomeNotify.setStageOrderNo(stageOrderNo);
                incomeNotify.setNotifyPlans(notifyPlanListByOrderNo);
                incomeNotify.setExt(buildExt(stageOrderWrapperByOrderNoMap.get(stageOrderNo),deductBill,earlyRepayCurrPlan));
                incomeNotifyList.add(incomeNotify);
            });
        }
        return incomeNotifyList;
    }

    private String buildExt(StageOrderWrapper stageOrderWrapper,DeductBill deductBill,Boolean earlyRepayCurrPlan) {
        JSONObject ext = new JSONObject();
        ext.put("orderStatus", calcOrderStatusForIncomeNotify(stageOrderWrapper.getOrderStatus()));
        ext.put("online", !PayType.AO_OFFLINE_PAY.name().equals(deductBill.getPayType().name()));//是否线下还款
        ext.put(CommonConst.BIZ_FACTS_KEY_DCP_EARLY_REPAY_CURR_PLAN, earlyRepayCurrPlan);
        return ext.toJSONString();
    }

    private String calcOrderStatusForIncomeNotify(String orderStatus) {
        if (StageOrderStatus.PAY_OFF.name().equals(orderStatus)) {
            return StageOrderStatus.PAY_OFF.name();
        }
        return StageOrderStatus.LENDING.name();
    }

    private void incomeNotify(List<IncomeNotify> incomeNotifyList) {
        Map<String, List<IncomeNotify>> incomeNotifyListByBank = Maps.newHashMap();
        for (IncomeNotify incomeNotify : incomeNotifyList) {
            incomeNotifyListByBank.putIfAbsent(incomeNotify.getBank(), Lists.newArrayList());
            incomeNotifyListByBank.get(incomeNotify.getBank()).add(incomeNotify);
        }
        incomeNotifyListByBank.forEach((assetBank, reqList) -> {
            try {
                bankGateWayClient.incomeNotifyList(assetBank, reqList);
            } catch (Exception e) {
                RE_LOG.warn(e, LogPayLoad.of("向BG推送入账结果数据，推送发生异常: " + assetBank, incomeNotifyList));
                throw e;
            }
        });
    }

    public void incomeNotifyToBank(RepayApply repayApply, List<DeductBill> deductBillList, List<StagePlanItem> stagePlanItemList, RepayApplyBo repayApplyBo) {
        //通知小贷+担保资方
        if (stagePlanItemList.stream().anyMatch(plan -> configFunctions.focusLoanCore(plan.getAssetBank(), plan.getAssetId()))) {
            focusLoanCoreIncomeNotifyService.incomeNotify4FocusLoanCore(deductBillList, repayApplyBo, stagePlanItemList);
        }
        //通知福琪华夏资方
        if (repayApply.getRepayStatus().isFinished() && BankEnum.FUQIHXB.equals(deductBillList.get(0).getAssetBank())) {
            // 这个地方用所有的扣款单，按照老逻辑
            sendThreePartySplitAccountDate(deductBillList, repayApply, repayApplyBo.getInComeComponentList());
        }
        //通知粤财信托资方
        if (repayApply.getRepayStatus().isFinished() && configFunctions.isSwitchOn(FunSwitchCode.YUECAI_INCOME_NOTIFY)) {
            if (BankEnum.YUECAI.equals(deductBillList.get(0).getAssetBank()) || includeYueCai(stagePlanItemList)) {
                incomeNotifyForYueCai(deductBillList, repayApply, repayApplyBo.getInComeComponentList());
            }
        }
        //通知其他资方
        incomeNotifyCommon(stagePlanItemList, repayApply, deductBillList, repayApplyBo.getInComeComponentList());

    }


    private void sendThreePartySplitAccountDate(List<DeductBill> deductBillList, RepayApply repayApply, List<StagePlanRepayComponent> inComeComponentLis) {
        if (!checkThreePartySplitAccount(deductBillList)) {
            return;
        }

        IncomeNotify incomeNotify = buildIncomeNotify(deductBillList, repayApply);

        List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList = Lists.newArrayList();
        deductBillList.forEach(item -> {
            setIncomeNotifyDate(incomeNotify, item);
            if (item.getExtInfo().getRepayDetailList() != null) {
                repayDetailPlanList.addAll(item.getExtInfo().getRepayDetailList());
            }
        });
        List<String> stageOrderNoList = inComeComponentLis.stream().map(StagePlanRepayComponent::getStageOrderNo).distinct().collect(Collectors.toList());
        List<String> stagePlanNoList = inComeComponentLis.stream().map(StagePlanRepayComponent::getStagePlanNo).distinct().collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayApply.getUid(), stageOrderNoList, stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));

        incomeNotify.setNotifyPlans(buildNotifyPlans(inComeComponentLis, stagePlanMap,null));

        String repaymentBillNo = getRepaymentBill(deductBillList, repayApply.getRepayApplyNo());

        safetySetIncomeNotifyCardInfo(incomeNotify, repaymentBillNo);

        setIncomeNotifyStageOrderNo(incomeNotify, repaymentBillNo);

        incomeNotify.getNotifyPlans().forEach(item -> item.setStageOrderNo(incomeNotify.getStageOrderNo()));

        bankGatewayProxyService.incomeNotify(incomeNotify);
    }


    private boolean checkThreePartySplitAccount(List<DeductBill> deductBillList) {
        for (DeductBill deductBill : deductBillList) {
            if (deductBill.getExtInfo() == null) {
                return false;
            }
            if (BooleanUtils.isNotTrue(deductBill.getExtInfo().getThreePartySplitAccount())) {
                return false;
            }
        }
        return true;
    }

    private IncomeNotify buildIncomeNotify(List<DeductBill> deductBillList, RepayApply repayApply) {
        return IncomeNotify.builder()
                .bank(getAssetBank(deductBillList, repayApply.getRepayApplyNo()))
                .repayLiftToken(repayApply.getBizSerial())
                .uid(repayApply.getUid())
                .repaymentDate(repayApply.getCreateAt())
                .ext("{}")
                .build();
    }

    private String getAssetBank(List<DeductBill> deductBillList, String repayApplyNo) {
        List<String> bankList = deductBillList.stream().map(obj -> obj.getAssetBank().name()).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bankList) || bankList.size() > 1) {
            throw REExceptionUtils.newClientException(ErrorCode.DEDUCT_BILL_BANK_ERROR, "repayApplyNo:" + repayApplyNo);
        }
        return bankList.get(0);
    }

    private void setIncomeNotifyDate(IncomeNotify incomeNotify, DeductBill item) {
        incomeNotify.setShuheAmount(item.getExtInfo().getShuheAmount());
        incomeNotify.setBankAmount(item.getExtInfo().getShareAmount());
        incomeNotify.setBizSerial(item.getIncomeSerialNo());
        incomeNotify.setThidPartSerial(item.getExtInfo().getThirdPartySerial());
        incomeNotify.setDeductChannel(item.getExtInfo().getRepayChannel());

        // 新增
        JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
        String bizCode = functions.getPaymentBizCode(item.getExtInfo(), item.getAssetBank());
        jsonObject.put("merchantSettleSign", bizCode);//商户结算标志，取值D0/D1,必须上送
        jsonObject.put("payFinishTime", DATE_TIME_FORMATTER.format(LocalDateTime.from(LocalDateTime.ofInstant(item.getUpdateAt().toInstant(), ZoneId.systemDefault()))));//支付成功时间或者代付成功的时间，必须上送
        incomeNotify.setExt(JSON.toJSONString(jsonObject));
    }

    private String getRepaymentBill(List<DeductBill> deductBillList, String repayApplyNo) {
        List<String> repaymentBillNo = deductBillList.stream().map(DeductBill::getRepaymentBillNo).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repaymentBillNo)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_NOT_NULL_ERROR, "repayApplyNo:" + repayApplyNo);
        }
        return repaymentBillNo.get(0);
    }

    private void safetySetIncomeNotifyCardInfo(IncomeNotify incomeNotify, String repaymentBillNo) {
        TRepaymentPayItem tRepaymentPayItem = repaymentBillService.getTRepaymentPayItem(repaymentBillNo, PayType.DEBIT_CARD.toString());
        if (tRepaymentPayItem == null || StringUtils.isBlank(tRepaymentPayItem.getExtInfo())) {
            throw REExceptionUtils.newClientException(ErrorCode.THREE_PARTY_SPLIT_ACCOUNTS_NOT_CARD_ERROR, "repaymentbill:" + repaymentBillNo);
        }
        JSONObject extend = JSON.parseObject(tRepaymentPayItem.getExtInfo());
        incomeNotify.setCardNo(tRepaymentPayItem.getPayInstrumentNo());
        incomeNotify.setCardBank(extend.get(Constant.PAY_ITEM_EXINFO_BSNK_NAME).toString());
    }


    private void setIncomeNotifyStageOrderNo(IncomeNotify incomeNotify, String repaymentBillNo) {
        List<String> orderNoList = getStageOrderList(repaymentBillNo);
        incomeNotify.setStageOrderNo(orderNoList.get(0));
    }

    private List<String> getStageOrderList(String repaymentBillNo) {
        TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
        stagePlanItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        List<TRepaymentStagePlanItem> tRepaymentStagePlanItems = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
        List<String> orderNoList = tRepaymentStagePlanItems.stream().map(TRepaymentStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        return orderNoList;
    }

    private boolean includeYueCai(List<StagePlanItem> stagePlanItemList) {
        return stagePlanItemList.stream().map(StagePlanItem::getAssetBank).anyMatch(BankEnum.YUECAI::equals);
    }

    /**
     * 原逻辑扩展性不强，为避免对原逻辑造成影响，故未直接修改原逻辑
     */
    public void incomeNotifyForYueCai(List<DeductBill> deductBillList, RepayApply repayApply, List<StagePlanRepayComponent> inComeComponentLis) {
        IncomeNotify incomeNotify = buildIncomeNotify(deductBillList, repayApply);

        deductBillList.forEach(item -> setIncomeNotifyDateForYuecai(incomeNotify, item));
        List<String> stageOrderNoList = inComeComponentLis.stream().map(StagePlanRepayComponent::getStageOrderNo).distinct().collect(Collectors.toList());
        List<String> stagePlanNoList = inComeComponentLis.stream().map(StagePlanRepayComponent::getStagePlanNo).distinct().collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayApply.getUid(), stageOrderNoList, stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));

        List<IncomeNotify.NotifyPlan> notifyPlanList = buildNotifyPlans(inComeComponentLis, stagePlanMap,null);

        String repaymentBillNo = getRepaymentBill(deductBillList, repayApply.getRepayApplyNo());

        setIncomeNotifyCardInfoCommon(incomeNotify, repaymentBillNo);

        List<String> stageOrderList = getStageOrderList(repaymentBillNo);
        LongAdder adder = new LongAdder();
        for (String order : stageOrderList) {
            List<StageOrderWrapper> orderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayApply.getUid(), Lists.newArrayList(order), null, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
            if (orderWrapperList.get(0).getBank() != BankEnum.YUECAI) {
                continue;
            }
            IncomeNotify incomeNotifyItem = JSON.parseObject(JSON.toJSONString(incomeNotify), IncomeNotify.class);
            refreshBizSerial(incomeNotifyItem, stageOrderList.size(), adder);
            incomeNotifyItem.setStageOrderNo(order);
            incomeNotifyItem.setNotifyPlans(notifyPlanList.stream().filter(plan -> StringUtils.equals(plan.getStageOrderNo(), order)).collect(Collectors.toList()));
            incomeNotify(incomeNotifyItem);
        }
    }

    private void setIncomeNotifyDateForYuecai(IncomeNotify incomeNotify, DeductBill item) {
        incomeNotify.setShuheAmount(item.getExtInfo().getShuheAmount());
        incomeNotify.setBankAmount(item.getExtInfo().getShareAmount());
        incomeNotify.setBizSerial(item.getIncomeSerialNo());
        incomeNotify.setThidPartSerial(item.getExtInfo().getThirdPartySerial());
        incomeNotify.setDeductChannel(item.getExtInfo().getRepayChannel());

        JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
        jsonObject.put("merchantSettleSign", BankEnum.YUECAI.name());//商户结算标志，取值D0/D1,必须上送
        jsonObject.put("payFinishTime", DATE_TIME_FORMATTER.format(LocalDateTime.from(LocalDateTime.ofInstant(item.getUpdateAt().toInstant(), ZoneId.systemDefault()))));//支付成功时间或者代付成功的时间，必须上送
        incomeNotify.setExt(JSON.toJSONString(jsonObject));
    }

    private void setIncomeNotifyCardInfoCommon(IncomeNotify incomeNotify, String repaymentBillNo) {
        TRepaymentPayItem tRepaymentPayItem = repaymentBillService.getTRepaymentPayItemOrNull(repaymentBillNo, PayType.DEBIT_CARD.toString());
        if (tRepaymentPayItem == null || StringUtils.isBlank(tRepaymentPayItem.getExtInfo())) {
            return;
        }
        JSONObject extend = JSON.parseObject(tRepaymentPayItem.getExtInfo());
        incomeNotify.setCardNo(tRepaymentPayItem.getPayInstrumentNo());
        incomeNotify.setCardBank(extend.get(Constant.PAY_ITEM_EXINFO_BSNK_NAME).toString());
    }

    private void refreshBizSerial(IncomeNotify incomeNotifyItem, int size, LongAdder counter) {
        if (size > 1) {
            counter.increment();
            incomeNotifyItem.setBizSerial(incomeNotifyItem.getBizSerial() + "-" + counter.intValue());
        }
    }

    private void incomeNotify(IncomeNotify incomeNotify) {
        try {
            bankGatewayProxyService.incomeNotify(incomeNotify);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("向BG推送入账结果数据，推送发生异常", incomeNotify));
            saveEvent(incomeNotify);
        }
    }

    private void saveEvent(IncomeNotify incomeNotify) {
        try {
            eventService.saveEvent(IncomeNotifyHandler.buildEvent(incomeNotify), CommonConst.REPAY_ENGINE);
        } catch (RuntimeException e) {
            if (REUtils.isDuplicateKeyException(e)) {
                RE_LOG.warn(e, LogPayLoad.of("向BG推送入账结果数据，异步推送任务写入重复", incomeNotify));
                return;
            }
            throw e;
        }
    }


    /**
     * 通知资方的通用逻辑
     *
     * @param stagePlanItemList
     * @param repayApply
     * @param inComeComponentList
     */
    private void incomeNotifyCommon(List<StagePlanItem> stagePlanItemList, RepayApply repayApply, List<DeductBill> deductBillList, List<StagePlanRepayComponent> inComeComponentList) {
        //判断所有资方的通知开关是否打开
        if (stagePlanItemList.stream().noneMatch(component -> configFunctions.incomeNotify(component.getAssetBank(), component.getAssetId()))) {
            return;
        }
        List<String> stageOrderNoList = inComeComponentList.stream().map(StagePlanRepayComponent::getStageOrderNo).distinct().collect(Collectors.toList());
        List<String> stagePlanNoList = inComeComponentList.stream().map(StagePlanRepayComponent::getStagePlanNo).distinct().collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayApply.getUid(), stageOrderNoList, stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        Map<String, StagePlanLendSnapshotWrapper> stagePlanLendSnapshotMap = null;
        if(stagePlanItemList.stream().anyMatch(component -> configFunctions.incomeNotifyNeedLendAmt(component.getAssetBank(), component.getAssetId()))){
            List<StageOrderLendSnapshotWrapper> stageOrderLendSnapshotWrapperList = loanCoreQueryService.listStageOrderLendSnapshotWrapper(repayApply.getUid(), stageOrderNoList, stagePlanNoList);
            stagePlanLendSnapshotMap = stageOrderLendSnapshotWrapperList.stream().map(StageOrderLendSnapshotWrapper::getStagePlanLendSnapshotWrapperList)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toMap(StagePlanLendSnapshotWrapper::getStagePlanNo, Function.identity()));
        }

        List<IncomeNotify.NotifyPlan> notifyPlanList = buildNotifyPlans(inComeComponentList, stagePlanMap,stagePlanLendSnapshotMap);
        //对通知资方的分期相关信息按还款订单号分组
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = classifyNotifyPlanListByStageOrderNo(notifyPlanList);

        //找到还款单号对应的所有还款订单号，并按还款订单号组装入账通知对象、发送给资方
        LongAdder counter = new LongAdder();
        //准备入账通知模板对象
//        IncomeNotify incomeNotifyTemplate = buildIncomeNotifyCommon(deductBill, repayApply);

        for (StageOrderWrapper orderWrapper : stageOrderWrapperList) {
            //当前资方的通知开关没打开则跳过
            if (!configFunctions.incomeNotify(orderWrapper.getBank(), orderWrapper.getAssetId())) {
                continue;
            }
            DeductBill deductBill = filterDeductBill(deductBillList,orderWrapper.getStageOrderNo());
            IncomeNotify incomeNotifyItem = buildIncomeNotifyCommon(deductBill, repayApply);
            //更新流水号
            refreshBizSerial(incomeNotifyItem, stageOrderWrapperList.size(), counter);
            //更新扩展域其他内容
            refreshExtField(incomeNotifyItem, repayApply);

            incomeNotifyItem.setStageOrderNo(orderWrapper.getStageOrderNo());
            incomeNotifyItem.setBank(orderWrapper.getBank().name());
            incomeNotifyItem.setNotifyPlans(notifyPlanListByOrderNoMap.get(orderWrapper.getStageOrderNo()));
            //改为通用入参，因西安、秦农新增通知改造此处。
            if (PayType.DEBIT_CARD.name().equals(deductBill.getPayType().name())) {
                safetySetIncomeNotifyCardInfo(incomeNotifyItem, deductBill.getRepaymentBillNo());
                incomeNotifyItem.setCardNo(deductBill.getPayInstrumentNo());
            }
            setIncomeNotifyExt(incomeNotifyItem, deductBill, StageOrderStatus.PAY_OFF.name().equals(orderWrapper.getOrderStatus()));
            incomeNotify(incomeNotifyItem);
        }
    }

    private void refreshExtField(IncomeNotify incomeNotify, RepayApply repayApply) {
        JSONObject extFieldJSONObject = JSONObject.parseObject(ObjectUtils.defaultIfNull(repayApply.getExtField(), "{}"));
        if (extFieldJSONObject.containsKey("chargeUpRecord")) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("chargeUpRecord", extFieldJSONObject.getString("chargeUpRecord"));
            incomeNotify.setExt(jsonObject.toJSONString());
        }
    }

    private IncomeNotify buildIncomeNotifyCommon(DeductBill deductBill, RepayApply repayApply) {
        return IncomeNotify.builder()
                .uid(repayApply.getUid())
                .bizSerial(deductBill.getIncomeSerialNo())
                .bankAmount(deductBill.fetchExtInfo().getShareAmount())
                .shuheAmount(deductBill.fetchExtInfo().getShuheAmount())
                .thidPartSerial(deductBill.fetchExtInfo().getMerchSerial())//大兴安岭添加此参数，资金组已确认如有多个任传其一。
                .repaymentDate(repayApply.getCreateAt())
                .repayLiftToken(repayApply.getBizSerial())
                .ext("{}")
                .build();
    }

    private void setIncomeNotifyExt(IncomeNotify incomeNotify, DeductBill deductBill, boolean settle) {
        incomeNotify.setDeductChannel(deductBill.getExtInfo().getRepayChannel());
        JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
        jsonObject.put("settle", settle);//是否结清标志
        jsonObject.put("online", !PayType.AO_OFFLINE_PAY.name().equals(deductBill.getPayType().name()));//是否线下还款
        //支付成功时间或者代付成功的时间，西安秦农迁移暴露问题，此处添加，和福琪、粤财逻辑一致。
        jsonObject.put("payFinishTime", DATE_TIME_FORMATTER.format(LocalDateTime.from(LocalDateTime.ofInstant(deductBill.getUpdateAt().toInstant(), ZoneId.systemDefault()))));
        //是否三方分账，东营资方添加。三方分账时不会出现拆多扣款单，所以取任一扣款单取值即可。
        jsonObject.put("multiShare", BooleanUtils.isTrue(deductBill.fetchExtInfo().getMultiShare()));
        //结算商户号主体，多方分账及支付宝支付时有值。目前枚举值有：xiaodai(小贷)、shuhe(数禾)、zhonghexin(中禾信)、wushi(伍师)、partner(合作方)
        jsonObject.put("shareMerchSubjectList", deductBill.fetchExtInfo().getShareMerchSubjectList());
        jsonObject.put("settlementSerial", deductBill.fetchExtInfo().getSettlementSerial());
        incomeNotify.setExt(JSON.toJSONString(jsonObject));

    }

    private DeductBill filterDeductBill(List<DeductBill> deductBillList,String orderNo) {
        if (deductBillList.size() == 1) {
            return deductBillList.get(0);
        }
        List<String> repaymentBillNoList = deductBillList.stream().map(DeductBill::getRepaymentBillNo).distinct().collect(Collectors.toList());
        if (repaymentBillNoList.size() == 1) {
            return deductBillList.get(0);
        }
        //根据订单号和本次还款所有的还款的编号查询，返回只含有一个还款单编号，通过此方式获取还款单编号。
        List<RepaymentStagePlanItem> repaymentStagePlanItemList = repaymentStagePlanItemService.getByOrderNoAndRepaymentBillNo(repaymentBillNoList, orderNo);
        if(CollectionUtils.isEmpty(repaymentStagePlanItemList)){
            return deductBillList.get(0);
        }
        List<DeductBill> currDeductBillList = deductBillList.stream().filter(item -> item.getRepaymentBillNo().equals(repaymentStagePlanItemList.get(0).getRepaymentBillNo())).collect(Collectors.toList());
        if(currDeductBillList.stream().anyMatch(item -> item.getPayChannel().isDocking())){
            return currDeductBillList.stream().filter(deductBill -> deductBill.getPayChannel().isDocking()).findFirst().get();
        }
        return currDeductBillList.get(0);
    }
}
