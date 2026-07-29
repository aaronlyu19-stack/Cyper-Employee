package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.msg.PayResultItem;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @description: 发送结果消息
 * @author: wuqingwu
 * @create: 2023/09/08 11:40
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH180050)
public class RepayApplyBizFlowPH180050ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private RepayEngineProducer repayEngineProducer;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH180050;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {


        //根据还款申请号查询还款申请信息
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), true);

        //获取当前还款申请下所有扣款单
        List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayContext.getBo().getRepayApplyNo(), null);
        AtomicInteger earlySettleAmtTotal = new AtomicInteger(0);
        if(RepayStatus.SUCCESS == repayApply.getRepayStatus() || RepayStatus.PART_SUCCESS == repayApply.getRepayStatus()){
            List<StagePlanRepayComponent> stagePlanRepayComponentList = loanCoreQueryService.queryIncomeDetailsByRepayApplyNo(repayApply.getRepayApplyNo(), earlySettleAmtTotal);
            if(CollectionUtils.isEmpty(stagePlanRepayComponentList)){
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR,repayApply.getRepayApplyNo());
            }
            repayContext.getBo().setInComeComponentList(stagePlanRepayComponentList);
            if(earlySettleAmtTotal.get() > 0){
                repayApplyService.addExtInfoReduceAmount(repayContext.getBo().getRepayApplyNo(), Constant.REPAY_DEDUCTED_AMOUNT, earlySettleAmtTotal.get());
            }
        }
        //组装扣款明细信息
        List<PlanRepayDetail> planRepayDetails = fetchRepayDetailsFromDeductBills(repayContext.getBo().getInComeComponentList(),deductBillList);

        List<PayResultItem> payResultItemList = fetchPayResultsFormDeductBillList(deductBillList);

        StringBuilder message = new StringBuilder();
        StringBuilder repayChannel = new StringBuilder();

        payResultItemList.stream().filter(item -> StringUtil.isNotBlank(item.getMessage())).forEach(item -> {
            message.append(item.getMessage()).append("|");
        });
        payResultItemList.stream().filter(item -> StringUtil.isNotBlank(item.getRepayChannel())).forEach(item -> {
            repayChannel.append(item.getRepayChannel()).append("|");
        });

        List<String> stageOrderNoList = repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        List<String> orderPlanNoList = repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStagePlanNo).distinct().collect(Collectors.toList());

        RepayApplyResultMsg repayApplyResultMsg = RepayApplyResultMsg.builder()
                .uid(repayApply.getUid())
                .bizSerial(repayApply.getBizSerial())
                .repayApplyNo(repayApply.getRepayApplyNo())
                .requestSource(repayApply.getRequestSource())
                .repayTag(repayApply.getRepayTag())
                .repayType(repayApply.getRepayType())
                .repayWay(repayApply.getRepayWay())
                .repayChannel(repayChannel.toString())
                .status(repayApply.getRepayStatus())
                .successAmount(repayApply.getRepaySuccessAmount())
                .failureAmount(Math.max(repayApply.getRepayAmount() - repayApply.getRepaySuccessAmount(),0))
                .lockSerial(repayApply.getRepayLockSerial())
                .message(message.toString())
                .extInfoMap(ConvertUtils.convertExtInfo(repayApply.getExtField()))
                .finishedTime(repayApply.getUpdateAt())
                .repayApplySplit(deductBillList.size() > 1)
                .payResultItemList(payResultItemList)
                .stageOrderNoList(stageOrderNoList)
                .stagePlanNoList(orderPlanNoList)
                .repayDetailList(planRepayDetails)
                .reduceAmount(earlySettleAmtTotal.get())
                .build();

        try {
            repayEngineProducer.sendRepayResultMsg(repayApplyResultMsg);
        } catch (CjjClientException | CjjServerException ce) {
            repayContext.setMessage(ce.getMessage());
            return createPausedProcessResult(ce.getMessage());
        }

        //添加还款视图埋点
        repayFlowTraceProxy.dealRepayMsg(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        repayFlowTraceProxy.resultMsg(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        return createSuccessProcessResult();
    }



    private List<PlanRepayDetail> fetchRepayDetailsFromDeductBills(List<StagePlanRepayComponent> inComeComponentList,List<BaseDeductBill> deductBillList) {
        if(CollectionUtils.isEmpty(inComeComponentList)){
            return Lists.newArrayList();
        }
        Map<String, PlanRepayDetail> planDetailMap = Maps.newHashMap();
        inComeComponentList.forEach(incomeComponentItem -> {
            BaseDeductBill deductBill = deductBillList.stream().filter(item -> item.getDeductBillNo().equals(incomeComponentItem.getDeductBillNo())).collect(Collectors.toList()).get(0);
            DeductBillExtInfo extInfo = deductBill.fetchExtInfo();
            PlanRepayDetail detail = new PlanRepayDetail();
            detail.setOrderNo(incomeComponentItem.getStageOrderNo());
            detail.setStagePlanNo(incomeComponentItem.getStagePlanNo());
            detail.setUid(deductBill.getUid());
            detail.setRepayAmount(incomeComponentItem.getRepayComponentInfoList().stream().mapToInt(RepayComponentInfo::getRepayAmount).sum());
            detail.setPrinciple(sumComponentAmount(ComponentsEnum.PRINCIPAL,incomeComponentItem.getRepayComponentInfoList()));
            detail.setFee(sumComponentAmount(ComponentsEnum.FEE,incomeComponentItem.getRepayComponentInfoList()));
            detail.setLateFee(sumComponentAmount(ComponentsEnum.LATE_FEE,incomeComponentItem.getRepayComponentInfoList()));
            detail.setInterest(sumComponentAmount(ComponentsEnum.INTEREST,incomeComponentItem.getRepayComponentInfoList()));
            detail.setWarrantyFee(sumComponentAmount(ComponentsEnum.WARRANTY_FEE,incomeComponentItem.getRepayComponentInfoList()));
            detail.setCompoundInterest(sumComponentAmount(ComponentsEnum.COMPOUND_INTEREST,incomeComponentItem.getRepayComponentInfoList()));
            detail.setEarlySettleFee(sumComponentAmount(ComponentsEnum.EARLY_SETTLE_FEE,incomeComponentItem.getRepayComponentInfoList()));
            detail.setAmcFee(sumComponentAmount(ComponentsEnum.AMC_FEE,incomeComponentItem.getRepayComponentInfoList()));

            //================拍拍贷API需求添加以下成分 start================
            detail.setChangePrinciple(sumChangeAmount(ComponentsEnum.PRINCIPAL, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeFee(sumChangeAmount(ComponentsEnum.FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeInterest(sumChangeAmount(ComponentsEnum.INTEREST, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeWarrantyFee(sumChangeAmount(ComponentsEnum.WARRANTY_FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeEarlySettleFee(sumChangeAmount(ComponentsEnum.EARLY_SETTLE_FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeAmcFee(sumChangeAmount(ComponentsEnum.AMC_FEE, incomeComponentItem.getRepayComponentInfoList()));
            //================拍拍贷API需求添加以下成分 end================

            detail.setDeductCreatedAt(deductBill.getCreateAt());
            detail.setDeductStartedAt(DateUtil.toDate(extInfo.getDeductStartedAt()));
            detail.setDeductEndedAt(DateUtil.toDate(extInfo.getDeductEndedAt()));
            detail.setRecordStartedAt(DateUtil.toDate(extInfo.getRecordStartedAt()));
            detail.setRecordEndedAt(DateUtil.toDate(extInfo.getRecordEndedAt()));
            detail.setDeductBillNo(deductBill.getDeductBillNo());
            detail.setRepayChannel(extInfo.getRepayChannel());
            detail.setPayChannel(deductBill.getPayChannel());
            detail.setPayType(deductBill.getPayType());
            detail.setDeductStatus(deductBill.getDeductStatus());
            detail.setDeductDesc(deductBill.getDeductStatus().getCaption());
            if (planDetailMap.containsKey(incomeComponentItem.getStagePlanNo())) {
                detail = mergeIntValue(planDetailMap.get(incomeComponentItem.getStagePlanNo()), detail);
            }
            planDetailMap.put(detail.getStagePlanNo(), detail);
        });
        return buildPlanRepayDetails(planDetailMap);
    }

    private Integer sumComponentAmount(ComponentsEnum componentsEnum, List<RepayComponentInfo> repayComponentInfoList) {
        return repayComponentInfoList.stream().filter(item -> componentsEnum == item.getComponentsEnum()).mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getRepayAmount(),0)).sum();
    }
    private Integer sumChangeAmount(ComponentsEnum componentsEnum, List<RepayComponentInfo> repayComponentInfoList) {
        return repayComponentInfoList.stream().filter(item -> componentsEnum == item.getComponentsEnum()).mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getChangeAmount(),0)).sum();
    }

    private List<PayResultItem> fetchPayResultsFormDeductBillList(List<BaseDeductBill> deductBillList) {
        //只有本次扣款成功或扣款失败的扣款单才需要发消息
        List<BaseDeductBill> finishDeductBillList =
                deductBillList.stream().filter(deductBill -> deductBill.getDeductStatus().isFinishedStatus()).
                        collect(Collectors.toList());
        if (finishDeductBillList.size() == 0) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR);
        }
        Map<PayType, List<BaseDeductBill>> payTypeListMap =
                deductBillList.stream()
                        .filter(item -> item.getDeductStatus() != DeductStatus.ABORTED)
                        .collect(Collectors.groupingBy(BaseDeductBill::getPayType));
        List<PayResultItem> payResultItemList = Lists.newArrayList();
        payTypeListMap.forEach((payType, deductBillListByPayType) -> {
            PayResultItem payResultItem = new PayResultItem();
            int successAmount = 0;
            int failureAmount = 0;
            String message = "";
            String repayChannel = "";
            String payInstrumentNo = "";
            for (BaseDeductBill deductBill : deductBillListByPayType) {
                if (deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS) {
                    successAmount += deductBill.getRealDeductAmount();
                } else if (deductBill.getDeductStatus() == DeductStatus.RECORD_FAILED) {
                    failureAmount += (deductBill.getDeductAmount() - deductBill.getRealDeductAmount());
                    if (deductBill.getDeductBillExtInfo().getMessage() != null) {
                        message = deductBill.getDeductBillExtInfo().getMessage();
                    }
                    repayChannel = deductBill.getDeductBillExtInfo().getRepayChannel();
                } else {
                    throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR, deductBill.toString());
                }
                if(deductBill.getPayToolItem() != null && StringUtils.isNotBlank(deductBill.getPayToolItem().getPayInstrumentNo())){
                    payInstrumentNo =  deductBill.getPayToolItem().getPayInstrumentNo();
                }

            }
            payResultItem.setPayType(payType);
            payResultItem.setSuccessAmount(successAmount);
            payResultItem.setFailureAmount(failureAmount);
            payResultItem.setMessage(message);
            payResultItem.setRepayChannel(repayChannel);
            payResultItem.setPayInstrumentNo(payInstrumentNo);
            payResultItemList.add(payResultItem);
        });
        return payResultItemList;
    }

    /**
     * 合并多个对象相同Integer属性
     */
    public static <T> T mergeIntValue(T source, T addition) {
        Class<T> clazz = (Class<T>) source.getClass();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            try {
                field.setAccessible(true);
                if (field.getType() == Integer.class) {
                    Integer o1 = ObjectUtils.defaultIfNull((Integer) field.get(source), 0);
                    Integer o2 = ObjectUtils.defaultIfNull((Integer) field.get(addition), 0);
                    field.set(source, o1 + o2);
                }
            } catch (IllegalAccessException e) {
                log.error(e.getMessage(), e);
            }
        }
        return source;
    }

    private static List<PlanRepayDetail> buildPlanRepayDetails(Map<String, PlanRepayDetail> planDetailMap) {
        return planDetailMap.keySet().stream().map(planDetailMap::get).collect(Collectors.toList());
    }

}
