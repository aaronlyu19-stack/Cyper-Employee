package cn.caijiajia.repayengine.service.assetbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderLendSnapshotWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StagePlanLendSnapshotWrapper;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyPayItem;
import cn.caijiajia.repayengine.service.assetbank.focusloancore.FocusLoanCoreIncomeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.dcp.service.DcpLoanCoreService;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.impl.event.handler.IncomeNotifyHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.util.RepayStructMapping;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.sunline.cls.param.enums.BnpTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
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
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 通知资方入账
 * @author: wuqingwu
 * @create: 2023/09/11 17:45
 */

@Slf4j
@Service
public class FundInComeNotifyService {



    private static final RELog RE_LOG = RELog.of(log);
    private static final String BEFORE_LOAN = "BEFORE_LOAN";
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;
    @Autowired
    private FocusLoanCoreIncomeNotifyService focusLoanCoreIncomeNotifyService;

    @Autowired
    private DcpLoanCoreService dcpLoanCoreService;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IEventService eventService;
    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepaymentBillService repaymentBillService;
    @Autowired
    private GrayApiConfigs grayApiConfigs;
    @Autowired
    private XdUnsecuredDeductBillRequestService xdUnsecuredDeductBillRequestService;


    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");



    public void incomeNotifyToFund(RepayApply repayApply, List<DeductBill> deductBillList, RepayApplyBo repayApplyBo) {

        List<StagePlanItem> stagePlanItemList = repayApplyBo.getStagePlanItemList();
        if(stagePlanItemList.stream().allMatch(component -> configFunctions.noneIncomeNotify(component.getAssetBank(),component.getAssetId()))){
            return;
        }

        List<StagePlanRepayComponent> inComeComponentList = repayApplyBo.getInComeComponentList();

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
        //找到还款单号对应的所有还款订单号，并按还款订单号组装入账通知对象、发送给资方
        for (StageOrderWrapper orderWrapper : stageOrderWrapperList) {
            if (configFunctions.noneIncomeNotify(orderWrapper.getBank(), orderWrapper.getAssetId())) {
                continue;
            }
            DeductBill deductBill = filterDeductBill(deductBillList);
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
                safetySetIncomeNotifyCardInfo(incomeNotifyItem, deductBill.getRepayApplyNo());
                incomeNotifyItem.setCardNo(deductBill.getPayInstrumentNo());
            }
            setIncomeNotifyExt(incomeNotifyItem, deductBill, StageOrderStatus.PAY_OFF.name().equals(orderWrapper.getOrderStatus()));
            incomeNotify(incomeNotifyItem);
        }
    }

    /**
     * 通知资金入账
     *
     * @param repayApply
     * @param deductBillList 扣款单
     * @param repaymentIncomeBill 入账单
     * @param inComeComponentList 客账入账明细
     */
    public void incomeNotifyToFund(RepayApply repayApply, List<DeductBill> deductBillList, RepaymentIncomeBill repaymentIncomeBill, List<StagePlanRepayComponent> inComeComponentList) {

        List<String> stageOrderNoList = inComeComponentList.stream().map(StagePlanRepayComponent::getStageOrderNo).distinct().collect(Collectors.toList());
        List<String> stagePlanNoList = inComeComponentList.stream().map(StagePlanRepayComponent::getStagePlanNo).distinct().collect(Collectors.toList());

        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayApply.getUid(), stageOrderNoList, stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        Map<String, StagePlanLendSnapshotWrapper> stagePlanLendSnapshotMap = null;
        if(configFunctions.incomeNotifyNeedLendAmt(repaymentIncomeBill.getAssetBank(), repaymentIncomeBill.getAssetId())){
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
        //找到还款单号对应的所有还款订单号，并按还款订单号组装入账通知对象、发送给资方
        for (StageOrderWrapper orderWrapper : stageOrderWrapperList) {
            if (configFunctions.noneIncomeNotify(orderWrapper.getBank(), orderWrapper.getAssetId())) {
                continue;
            }
            DeductBill deductBill = filterDeductBill(deductBillList);
            IncomeNotify incomeNotifyItem = buildIncomeNotifyCommon(deductBill, repayApply, repaymentIncomeBill);
            //更新流水号
            refreshBizSerial(incomeNotifyItem, stageOrderWrapperList.size(), counter);
            //更新扩展域其他内容
            refreshExtField(incomeNotifyItem, repayApply);

            incomeNotifyItem.setStageOrderNo(orderWrapper.getStageOrderNo());
            incomeNotifyItem.setBank(orderWrapper.getBank().name());
            incomeNotifyItem.setNotifyPlans(notifyPlanListByOrderNoMap.get(orderWrapper.getStageOrderNo()));
            //改为通用入参，因西安、秦农新增通知改造此处。
            if (PayType.DEBIT_CARD.name().equals(deductBill.getPayType().name())) {
                safetySetIncomeNotifyCardInfo(incomeNotifyItem, deductBill.getRepayApplyNo());
                incomeNotifyItem.setCardNo(deductBill.getPayInstrumentNo());
            }
            setIncomeNotifyExt(incomeNotifyItem, deductBill, StageOrderStatus.PAY_OFF.name().equals(orderWrapper.getOrderStatus()));
            incomeNotify(incomeNotifyItem);
        }
    }
    private void refreshBizSerial(IncomeNotify incomeNotifyItem, int size, LongAdder counter) {
        if (size > 1) {
            counter.increment();
            incomeNotifyItem.setBizSerial(incomeNotifyItem.getBizSerial() + "-" + counter.intValue());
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

    private IncomeNotify buildIncomeNotifyCommon(DeductBill deductBill, RepayApply repayApply, RepaymentIncomeBill repaymentIncomeBill) {
        return IncomeNotify.builder()
                .uid(repayApply.getUid())
                .bizSerial(calBizSerial(deductBill,repaymentIncomeBill))
                .bankAmount(deductBill.fetchExtInfo().getShareAmount())
                .shuheAmount(deductBill.fetchExtInfo().getShuheAmount())
                .thidPartSerial(deductBill.fetchExtInfo().getMerchSerial())//大兴安岭添加此参数，资金组已确认如有多个任传其一。
                .repaymentDate(repayApply.getCreateAt())
                .repayLiftToken(repayApply.getBizSerial())
                .ext("{}")
                .build();
    }

    /**
     * 如果是资方扣，则使用资方扣流水号
     * 如果是回灌，则使用回灌的扣款流水号
     * 其他场景，使用入账单流水号
     * @param deductBill  扣款单
     * @param repaymentIncomeBill  入账单
     * @return 通知资方入账流水号
     */
    private String calBizSerial(DeductBill deductBill, RepaymentIncomeBill repaymentIncomeBill) {
        if(deductBill.getPayChannel().isDocking() || PayType.isSuccessRecharge(deductBill.getPayType())){
            return deductBill.getDeductBillNo();
        }
        return repaymentIncomeBill.getIncomeBillNo();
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


    private Integer sumComponentAmount(ComponentsEnum componentsEnum, List<RepayComponentInfo> repayComponentInfoList) {
        return repayComponentInfoList.stream().filter(item -> componentsEnum == item.getComponentsEnum()).mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getRepayAmount(), 0)).sum();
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

    private Integer sumSchdComponentAmount(String componentType, StagePlanLendSnapshotWrapper stagePlanLendSnapshotWrapper) {
        if(stagePlanLendSnapshotWrapper == null || CollectionUtils.isEmpty(stagePlanLendSnapshotWrapper.getStagePlanComponentInfoList())){
            return null;
        }
        return stagePlanLendSnapshotWrapper.getStagePlanComponentInfoList()
                .stream().filter(item -> componentType.equals(item.getBnpType()))
                .mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getSchdAmt(), 0))
                .sum();
    }


    private DeductBill filterDeductBill(List<DeductBill> deductBillList) {
        if (deductBillList.size() == 1) {
            return deductBillList.get(0);
        }
        if(deductBillList.stream().anyMatch(item -> item.getPayChannel().isDocking())){
            return deductBillList.stream().filter(deductBill -> deductBill.getPayChannel().isDocking()).findFirst().get();
        }
        return deductBillList.stream().filter(deductBill -> deductBill.getPayChannel().isPayment()).findFirst().orElse(deductBillList.get(0));
    }


    private void refreshExtField(IncomeNotify incomeNotify, RepayApply repayApply) {
        JSONObject extFieldJSONObject = JSONObject.parseObject(ObjectUtils.defaultIfNull(repayApply.getExtField(), "{}"));
        if (extFieldJSONObject.containsKey(Constant.CHARGE_UP_RECORD)) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(Constant.CHARGE_UP_RECORD, extFieldJSONObject.getString(Constant.CHARGE_UP_RECORD));
            incomeNotify.setExt(jsonObject.toJSONString());
        }
    }

    private void safetySetIncomeNotifyCardInfo(IncomeNotify incomeNotify, String repayApplyNo) {
        TRepayApplyPayItem repayApplyPayItem = repayApplyService.getRepayApplyPayItem(repayApplyNo, PayType.DEBIT_CARD.toString());
        if (repayApplyPayItem == null || StringUtils.isBlank(repayApplyPayItem.getExtInfo())) {
            throw REExceptionUtils.newClientException(ErrorCode.THREE_PARTY_SPLIT_ACCOUNTS_NOT_CARD_ERROR, "repayApplyNo:" + repayApplyNo);
        }
        JSONObject extend = JSON.parseObject(repayApplyPayItem.getExtInfo());
        incomeNotify.setCardBank(extend.get(Constant.PAY_ITEM_EXINFO_BSNK_NAME).toString());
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



    private void incomeNotify(IncomeNotify incomeNotify) {
        try {
            bankGatewayProxyService.incomeNotify(incomeNotify);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("向BG推送入账结果数据,推送发生异常", incomeNotify));
            saveEvent(incomeNotify);
        }
    }


    private void saveEvent(IncomeNotify incomeNotify) {
        try {
            eventService.saveEvent(IncomeNotifyHandler.buildEvent(incomeNotify), CommonConst.REPAY_ENGINE);
        } catch (RuntimeException e) {
            if (REUtils.isDuplicateKeyException(e)) {
                RE_LOG.warn(e, LogPayLoad.of("向BG推送入账结果数据,异步推送任务写入重复", incomeNotify));
                return;
            }
            throw e;
        }
    }


    public void incomeNotifyBank(List<OrderRepayTrial> orderIncomeTrialList, RepaymentIncomeBill repaymentIncomeBill,List<DeductBill> deductBillList, Map<String,Object> extMap) {
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repaymentIncomeBill.getRepayApplyNo(), false);
        DeductBill deductBill = getDeductBill(deductBillList);

        List<IncomeNotify> incomeNotifyList = Lists.newArrayList();
        orderIncomeTrialList.forEach( orderRepayTrial -> {
            IncomeNotify incomeNotify = IncomeNotify.builder()
                    .bank(orderRepayTrial.getAssetBank())
                    .stageOrderNo(orderRepayTrial.getStageOrderNo())
                    .bizSerial(repaymentIncomeBill.getIncomeBillNo())
                    .uid(repayApply.getUid())
                    .deductChannel(deductBill.fetchExtInfo().getRepayChannel())
                    .thidPartSerial(deductBill.fetchExtInfo().getThirdPartySerial())
                    .accountingStage(BEFORE_LOAN)
                    .repaymentDate(repayApply.getCreateAt())
                    .ext(extMap == null ? null : JSON.toJSONString(extMap))
                    .build();
            List<IncomeNotify.NotifyPlan> notifyPlanList = Lists.newArrayList();
            orderRepayTrial.getPlanRepayTrialList().forEach( planRepayTrial -> {
                IncomeNotify.NotifyPlan notifyPlan = IncomeNotify.NotifyPlan.builder()
                        .stageOrderNo(orderRepayTrial.getStageOrderNo())
                        .stageNo(planRepayTrial.getStageNo())
                        .realRepayAmount(planRepayTrial.getPlanRepayAmount())
                        .principle(sumComponentAmount(ComponentsEnum.PRINCIPAL, planRepayTrial.getRepayComponentInfo()))
                        .fee(sumComponentAmount(ComponentsEnum.FEE, planRepayTrial.getRepayComponentInfo()))
                        .warrantyFee(sumComponentAmount(ComponentsEnum.WARRANTY_FEE, planRepayTrial.getRepayComponentInfo()))
                        .repayDate(repayApply.getCreateAt())
                        .build();
                notifyPlanList.add(notifyPlan);
            });
            incomeNotify.setNotifyPlans(notifyPlanList);
            incomeNotifyList.add(incomeNotify);
        });
        //通知资金
        try {
            bankGateWayClient.incomeNotifyList(repaymentIncomeBill.getAssetBank().name(), incomeNotifyList);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("向BG通知资方先入账结果数据,发生异常:{}", incomeNotifyList));
            throw e;
        }
    }


    /**
     * 查询入账明细
     * @param assetBank
     * @param bizSerial
     * @return
     */
    public List<StagePlanRepayComponent> queryIncomeDetail(String assetBank, String bizSerial) {
        List<IncomeNotifyDetailResp> incomeNotifyDetailRespList = bankGateWayClient.incomeNotifyDetail(assetBank, bizSerial);
        if(CollectionUtils.isEmpty(incomeNotifyDetailRespList)){
            throw REExceptionUtils.newServerException(ErrorCode.QUERY_INCOME_NOTIFY_DETAIL_ERROR,"返回为空");
        }
        List<StagePlanRepayComponent> stagePlanRepayComponentList = Lists.newArrayList();
        incomeNotifyDetailRespList.forEach(incomeNotifyDetail -> {
            if(IncomeNotifyDetailResp.IncomeStatus.IGNORE == incomeNotifyDetail.getIncomeStatus()
                    || IncomeNotifyDetailResp.IncomeStatus.HOLD == incomeNotifyDetail.getIncomeStatus()){
                stagePlanRepayComponentList.add(StagePlanRepayComponent.builder()
                        .stageOrderNo(incomeNotifyDetail.getOrderNo())
                        .fundIncomeStatus(incomeNotifyDetail.getIncomeStatus().name())
                        .build());
                return;
            }
            if(IncomeNotifyDetailResp.IncomeStatus.NORMAL != incomeNotifyDetail.getIncomeStatus()){
                throw REExceptionUtils.newServerException(ErrorCode.QUERY_INCOME_NOTIFY_DETAIL_ERROR,"等待资方入账");
            }
            if(CollectionUtils.isEmpty(incomeNotifyDetail.getBalanceItemList())){
                throw REExceptionUtils.newServerException(ErrorCode.QUERY_INCOME_NOTIFY_DETAIL_ERROR,"资方入账明细返回为空");
            }
            incomeNotifyDetail.getBalanceItemList().forEach(balanceItemPlan -> {
                stagePlanRepayComponentList.add(buildBankStagePlanComponent(balanceItemPlan,incomeNotifyDetail.getOrderNo(),incomeNotifyDetail.getIncomeStatus()));
            });
        });
        return stagePlanRepayComponentList;
    }

    private StagePlanRepayComponent buildBankStagePlanComponent(IncomeNotifyDetailResp.BalanceItemPlan balanceItemPlan,String orderNo,IncomeNotifyDetailResp.IncomeStatus incomeStatus) {
        Map<ComponentsEnum, RepayComponentInfo> componentAmountMap = Maps.newHashMap();
        for (IncomeNotifyDetailResp.BalanceItem component : balanceItemPlan.getCurrentItems()) {
            ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, component.getType()).orNull());
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
            componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
            componentAmountMap.get(componentsEnum).setRepayAmount(component.getAmount());
        }
        for (IncomeNotifyDetailResp.BalanceItem component : balanceItemPlan.getBalanceItems()) {
            ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, component.getType()).orNull());
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
            componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
            componentAmountMap.get(componentsEnum).setTotalAmount(component.getAmount());
        }
        return StagePlanRepayComponent.builder().stageOrderNo(orderNo).fundIncomeStatus(incomeStatus != null ? incomeStatus.name() : null)
                .stageNo(balanceItemPlan.getStage()).repayComponentInfoList(Lists.newArrayList(componentAmountMap.values())).build();
    }


    private DeductBill getDeductBill(List<DeductBill> deductBillList) {
        if (deductBillList.size() == 1) {
            return deductBillList.get(0);
        }
        if(deductBillList.stream().anyMatch(item -> item.getPayChannel().isDocking())){
            return deductBillList.stream().filter(deductBill -> deductBill.getPayChannel().isDocking()).findFirst().get();
        }
        return deductBillList.stream().filter(item -> PayType.isOnlinePay(item.getPayType())).findAny().orElse(deductBillList.get(0));
    }


    /**
     * 推送小贷+担保
     * @param repayTrialPlanListComponentList
     * @param repayApplyBo
     * @param deductBillList
     */
    public void incomeNotifyToFocusloancore(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, RepayApplyBo repayApplyBo ,List<DeductBill> deductBillList) {
        if (repayTrialPlanListComponentList.stream().noneMatch(planListComponent -> configFunctions.focusLoanCore(planListComponent.getAssetBank(), planListComponent.getAssetId()))) {
            return;
        }
        deductBillList = deductBillList.stream()
                .filter(item -> item.getDeductStatus() == DeductStatus.RECORD_SUCCESS)
                .filter(item -> item.getPayType() != PayType.DEDUCT_PAY && item.getPayType() != PayType.COUPON_PAY)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(deductBillList)) {
            return;
        }
        focusLoanCoreIncomeNotifyService.incomeNotify4FocusLoanCore(deductBillList, repayApplyBo, repayApplyBo.getStagePlanItemList());
    }


    public void incomeNotifyToFund(List<StagePlanRepayComponent> inComeComponentList, List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, RepaymentIncomeBill incomeBill,Date repaymentDate, boolean offlinePay){
        List<StageOrderWrapper> stageOrderWrapperList = dcpLoanCoreService.queryStageOrderWrapperList(incomeBill.getUid(), repayTrialPlanListComponentList, null);
        for (StageOrderWrapper stageOrderWrapper : stageOrderWrapperList) {
            for (StageOrderWrapper.StagePlan stagePlan : stageOrderWrapper.getStagePlanList()) {
                stagePlan.setStageOrderNo(stageOrderWrapper.getStageOrderNo());
            }
        }
        Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        List<IncomeNotify.NotifyPlan> notifyPlanList = buildNotifyPlans(inComeComponentList, stagePlanMap,null);
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = classifyNotifyPlanListByStageOrderNo(notifyPlanList);

        List<IncomeNotify> incomeNotifyList = buildIncomeNotifyList(repayTrialPlanListComponentList, stageOrderWrapperByOrderNoMap, incomeBill,
                repaymentDate,notifyPlanListByOrderNoMap,offlinePay);
        incomeNotify(incomeNotifyList);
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

    private List<IncomeNotify> buildIncomeNotifyList(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap,
                                                     RepaymentIncomeBill incomeBill,Date repaymentDate,
                                                     Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap,Boolean offlinePay) {
        List<IncomeNotify> incomeNotifyList = Lists.newArrayList();
        for (RepayTrialPlanListComponent repayTrialPlanListComponent : repayTrialPlanListComponentList) {
            if (!configFunctions.incomeNotify(repayTrialPlanListComponent.getAssetBank(), repayTrialPlanListComponent.getAssetId())) {
                continue;
            }
            Set<String> stageOrderSet = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getStageOrderNo).collect(Collectors.toSet());
            IncomeNotify incomeNotifyTemplate = IncomeNotify.builder()
                    .bizSerial(configFunctions.grayNotifyListBizSerial(incomeBill.getUid()) ? incomeBill.getIncomeBillNo() : incomeBill.getRepayApplyNo())
                    .bank(repayTrialPlanListComponent.getAssetBank().name())
                    .uid(incomeBill.getUid())
                    .repaymentDate(repaymentDate)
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
                incomeNotify.setExt(buildExt(stageOrderWrapperByOrderNoMap.get(stageOrderNo),offlinePay));
                incomeNotifyList.add(incomeNotify);
            });
        }
        return incomeNotifyList;
    }

    private String buildExt(StageOrderWrapper stageOrderWrapper,Boolean offlinePay) {
        JSONObject ext = new JSONObject();
        ext.put("orderStatus", calcOrderStatusForIncomeNotify(stageOrderWrapper.getOrderStatus()));
        ext.put("online", !offlinePay);//是否线下还款
        ext.put(CommonConst.BIZ_FACTS_KEY_DCP_EARLY_REPAY_CURR_PLAN, Boolean.TRUE);
        return ext.toJSONString();
    }

    private String calcOrderStatusForIncomeNotify(String orderStatus) {
        if (StageOrderStatus.PAY_OFF.name().equals(orderStatus)) {
            return StageOrderStatus.PAY_OFF.name();
        }
        return StageOrderStatus.LENDING.name();
    }


    /**
     * 单订单入账前同步资方记录
     * 处理小贷无担保资产的扣款单数据同步
     *
     * @param repayApplyBo 还款申请业务对象
     */
    public void synFundRecordBeforeIncome(RepayApplyBo repayApplyBo) {
        // 1. 获取并校验扣款成功的扣款单
        List<DeductBill> deductSuccBillList = getDeductSuccessDeductBills(repayApplyBo.getCurrentRepaymentBillNo());
        if (CollectionUtils.isEmpty(deductSuccBillList)) {
            return;
        }

        // 2. 获取还款单并校验是否为单订单场景
        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(
                repayApplyBo.getCurrentRepaymentBillNo(), true);
        if (repaymentBill == null) {
            RE_LOG.info("还款单不存在: repaymentBillNo={}", repayApplyBo.getCurrentRepaymentBillNo());
            return;
        }
        if (!isSingleOrderScenario(repaymentBill)) {
            // 多订单在入账后处理
            return;
        }

        // 3. 校验是否为小贷无担保资产
        DeductBill deductBill = deductSuccBillList.get(0);
        if (deductBill == null || deductBill.fetchExtInfo() == null) {
            RE_LOG.info("扣款单信息不完整: repaymentBillNo={}", repayApplyBo.getCurrentRepaymentBillNo());
            return;
        }

        String assetId = deductBill.fetchExtInfo().getAssetId();
        if (StringUtils.isBlank(assetId)) {
            RE_LOG.info("扣款单AssetId为空: deductBillNo={}", deductBill.getDeductBillNo());
            return;
        }

        if (!isXdUnsecuredAsset(assetId)) {
            // 不属于小贷无担保指定资金包，不处理
            return;
        }

        // 4. 校验分期计划列表
        List<RepaymentStagePlanItem> stagePlanItemList = repaymentBill.getStagePlanItemList();
        if (CollectionUtils.isEmpty(stagePlanItemList)) {
            RE_LOG.info("还款单分期计划为空: repaymentBillNo={}", repaymentBill.getRepaymentBillNo());
            return;
        }

        // 5. 同步交易数据到资方
        syncTransData(deductSuccBillList, repaymentBill.getRepayAmount(), stagePlanItemList, deductBill.getAssetBank());
    }


    /**
     * 多订单入账后同步资方记录
     * 处理小贷无担保资产的扣款单实际扣款金额更新和分期还款明细同步
     *
     * @param repayApplyBo 还款申请业务对象
     */
    public void synFundRecordAfterIncome(RepayApplyBo repayApplyBo) {
        // 1. 获取并校验入账成功的扣款单
        List<DeductBill> deductSuccBillList = getRecordSuccessDeductBills(repayApplyBo.getCurrentRepaymentBillNo());
        if (CollectionUtils.isEmpty(deductSuccBillList)) {
            return;
        }

        // 2. 获取还款单并校验是否为多订单场景
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(
                repayApplyBo.getCurrentRepaymentBillNo(),
                repayApplyBo.getRepaymentBillList());
        if (repaymentBill.getStageOrderItemList().size() <= 1) {
            // 单订单在入账前已处理
            return;
        }

        // 3. 筛选出小贷无担保资产的分期计划
        List<StagePlanItem> xdUnsecuredStagePlans = filterXdUnsecuredStagePlans(repaymentBill);
        if (CollectionUtils.isEmpty(xdUnsecuredStagePlans)) {
            // 不存在小贷无担保指定资金包，不处理
            return;
        }

        // 4. 获取并校验入账明细
        List<StagePlanRepayComponent> inComeComponentList = repayApplyBo.getInComeComponentList();
        if (CollectionUtils.isEmpty(inComeComponentList)) {
            throw REExceptionUtils.newServerException(
                    ErrorCode.REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR,
                    repayApplyBo.getRepayApplyNo());
        }

        // 5. 筛选出匹配的入账明细
        List<StagePlanRepayComponent> matchedInComeList = filterMatchedIncomeComponents(
                inComeComponentList,
                xdUnsecuredStagePlans);
        if (CollectionUtils.isEmpty(matchedInComeList)) {
            return;
        }

        // 6. 过滤出匹配的扣款单（只保留在matchedInComeList中出现的deductBillNo）
        List<DeductBill> matchedDeductBillList = filterMatchedDeductBills(
                deductSuccBillList,
                matchedInComeList);
        if (CollectionUtils.isEmpty(matchedDeductBillList)) {
            throw REExceptionUtils.newServerException(
                    ErrorCode.REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR,
                    repayApplyBo.getRepayApplyNo() + ",未匹配到扣款单");
        }

        // 7. 更新扣款单的实际扣款金额
        updateDeductBillRealAmount(matchedDeductBillList, matchedInComeList);

        // 8. 构造分期还款明细并同步
        List<RepaymentStagePlanItem> stagePlanItems = buildRepaymentStagePlanItems(
                matchedInComeList,
                repayApplyBo.getCurrentRepaymentBillNo());
        Integer totalRepayAmount = calculateTotalRepayAmount(stagePlanItems);

        // 9. 同步交易数据到资方
        syncTransData(matchedDeductBillList, totalRepayAmount, stagePlanItems,xdUnsecuredStagePlans.get(0).getAssetBank());
    }

    /**
     * 组装小贷无担保交易数据并同步至 Fundcore。
     *
     * @param deductBillList 扣款单列表
     * @param repayAmount 还款金额
     * @param stagePlanItemList 还款计划明细
     * @param assetBank 资产方
     */
    private void syncTransData(List<DeductBill> deductBillList, Integer repayAmount,
                               List<RepaymentStagePlanItem> stagePlanItemList, BankEnum assetBank) {
        DeductBill deductBill = deductBillList.get(0);
        EntryNotifyDto entryNotifyDto = new EntryNotifyDto();
        entryNotifyDto.setBank(assetBank.name());
        entryNotifyDto.setBizSerial(deductBill.getRepaymentBillNo());
        entryNotifyDto.setUid(deductBill.getUid());
        entryNotifyDto.setRepayAmount(repayAmount);
        entryNotifyDto.setStagePlanItemList(RepayStructMapping.INSTANCE.convertRepaymentStagePlanItems(stagePlanItemList));
        entryNotifyDto.setRepayDate(DateUtil.toDate(deductBill.fetchExtInfo().getRepayApplyDate()));
        // payChannel 读取扣款单落库值；PAYMENT 场景仅在出站请求中转换 deductChannel。
        entryNotifyDto.setDeductBills(xdUnsecuredDeductBillRequestService.convert(deductBillList));
        bankGateWayClient.entryNotify(entryNotifyDto);
    }

    /**
     * 获取入账成功的扣款单
     */
    private List<DeductBill> getRecordSuccessDeductBills(String repaymentBillNo) {
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repaymentBillNo);
        return deductBillList.stream()
                .filter(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS)
                .collect(Collectors.toList());
    }

    /**
     * 筛选出小贷无担保资产的分期计划
     */
    private List<StagePlanItem> filterXdUnsecuredStagePlans(BaseRepaymentBill repaymentBill) {
        return repaymentBill.getStageOrderItemList().stream()
                .map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream)
                .filter(item -> isXdUnsecuredAsset(item.getAssetId()))
                .collect(Collectors.toList());
    }

    /**
     * 筛选出stagePlanNo匹配的入账明细
     */
    private List<StagePlanRepayComponent> filterMatchedIncomeComponents(
            List<StagePlanRepayComponent> inComeComponentList,
            List<StagePlanItem> stagePlanItems) {
        Set<String> stagePlanNoSet = stagePlanItems.stream()
                .map(StagePlanItem::getStagePlanNo)
                .collect(Collectors.toSet());

        return inComeComponentList.stream()
                .filter(component -> stagePlanNoSet.contains(component.getStagePlanNo()))
                .collect(Collectors.toList());
    }

    /**
     * 筛选出匹配的扣款单（只保留在入账明细中出现的deductBillNo）
     */
    private List<DeductBill> filterMatchedDeductBills(
            List<DeductBill> deductBillList,
            List<StagePlanRepayComponent> incomeComponentList) {
        // 提取入账明细中所有的deductBillNo
        Set<String> matchedDeductBillNoSet = incomeComponentList.stream()
                .map(StagePlanRepayComponent::getDeductBillNo)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());

        // 过滤扣款单，只保留deductBillNo在matchedDeductBillNoSet中的扣款单
        return deductBillList.stream()
                .filter(deductBill -> matchedDeductBillNoSet.contains(deductBill.getDeductBillNo()))
                .collect(Collectors.toList());
    }

    /**
     * 更新扣款单的实际扣款金额
     */
    private void updateDeductBillRealAmount(
            List<DeductBill> deductBillList,
            List<StagePlanRepayComponent> incomeComponentList) {
        // 按deductBillNo维度统计入账总金额
        Map<String, Integer> deductBillAmountMap = incomeComponentList.stream()
                .collect(Collectors.groupingBy(
                        StagePlanRepayComponent::getDeductBillNo,
                        Collectors.summingInt(this::calculateComponentTotalAmount)
                ));

        // 更新扣款单的实际扣款金额
        deductBillList.forEach(deductBill -> {
            Integer totalAmount = deductBillAmountMap.get(deductBill.getDeductBillNo());
            if (totalAmount != null) {
                deductBill.setRealDeductAmount(totalAmount);
            }
        });
    }

    /**
     * 计算单个StagePlanRepayComponent的总金额
     */
    private Integer calculateComponentTotalAmount(StagePlanRepayComponent component) {
        return component.getRepayComponentInfoList().stream()
                .mapToInt(RepayComponentInfo::getRepayAmount)
                .sum();
    }

    /**
     * 构造分期还款明细列表
     */
    private List<RepaymentStagePlanItem> buildRepaymentStagePlanItems(
            List<StagePlanRepayComponent> incomeComponentList,
            String repaymentBillNo) {
        // 按stagePlanNo分组
        Map<String, List<StagePlanRepayComponent>> stagePlanNoMap = incomeComponentList.stream()
                .collect(Collectors.groupingBy(StagePlanRepayComponent::getStagePlanNo));

        return stagePlanNoMap.entrySet().stream()
                .map(entry -> buildSingleRepaymentStagePlanItem(
                        entry.getKey(),
                        entry.getValue(),
                        repaymentBillNo))
                .collect(Collectors.toList());
    }

    /**
     * 构造单个RepaymentStagePlanItem
     */
    private RepaymentStagePlanItem buildSingleRepaymentStagePlanItem(
            String stagePlanNo,
            List<StagePlanRepayComponent> components,
            String repaymentBillNo) {
        // 统计该stagePlanNo下的总还款金额
        Integer totalAmount = components.stream()
                .mapToInt(this::calculateComponentTotalAmount)
                .sum();

        // 从第一个component获取基础信息
        StagePlanRepayComponent firstComponent = components.get(0);

        // 校验stageNo是否为空
        if (firstComponent.getStageNo() == null) {
            throw REExceptionUtils.newServerException(
                    ErrorCode.REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR,
                    "入账明细stageNo为空,stagePlanNo:" + stagePlanNo);
        }

        return RepaymentStagePlanItem.builder()
                .stagePlanNo(stagePlanNo)
                .stageOrderNo(firstComponent.getStageOrderNo())
                .stageNo(firstComponent.getStageNo().shortValue())
                .amount(totalAmount)
                .repaymentBillNo(repaymentBillNo)
                .build();
    }

    /**
     * 计算总还款金额
     */
    private Integer calculateTotalRepayAmount(List<RepaymentStagePlanItem> stagePlanItems) {
        return stagePlanItems.stream()
                .mapToInt(RepaymentStagePlanItem::getAmount)
                .sum();
    }

    /**
     * 获取扣款成功的扣款单（状态为DEDUCT_SUCCESS）
     * 用于入账前同步场景
     */
    private List<DeductBill> getDeductSuccessDeductBills(String repaymentBillNo) {
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repaymentBillNo);
        return deductBillList.stream()
                .filter(deductBill -> deductBill.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS)
                .collect(Collectors.toList());
    }

    /**
     * 判断是否为单订单场景
     *
     * @param repaymentBill 还款单
     * @return true-单订单，false-多订单
     */
    private boolean isSingleOrderScenario(RepaymentBill repaymentBill) {
        List<String> orderNos = repaymentBill.getStagePlanItemList().stream()
                .map(RepaymentStagePlanItem::getStageOrderNo)
                .distinct()
                .collect(Collectors.toList());
        return orderNos.size() == 1;
    }

    /**
     * 判断资产是否为小贷无担保资产
     *
     * @param assetId 资产ID
     * @return true-是小贷无担保资产，false-不是
     */
    private boolean isXdUnsecuredAsset(String assetId) {
        return grayApiConfigs.getXdUnsecuredAssetList().contains(assetId);
    }

}
