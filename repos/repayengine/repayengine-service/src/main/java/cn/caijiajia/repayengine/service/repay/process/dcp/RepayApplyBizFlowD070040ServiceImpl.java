package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.dcp.service.DcpLoanCoreService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/10/28
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD070040ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private DcpLoanCoreService dcpLoanCoreService;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D070040;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo bo = repayContext.getBo();
        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = bo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::fetchUnmergeRepayTrialPlanListComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        if (repayTrialPlanListComponentList.stream().noneMatch(component -> configFunctions.incomeNotify(component.getAssetBank(), component.getAssetId()))) {
            return createSuccessProcessResult();
        }

        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(bo.getRepayApplyNo());
        if (deductBillList.stream().noneMatch(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS)) {
            return createSuccessProcessResult();
        }

        RepayApply repayApply = repayApplyService.getByRepayApplyNo(bo.getRepayApplyNo(), false);
        try {
            doIncomeNotify(repayContext, repayTrialPlanListComponentList, repayApply, deductBillList);
        } catch (Exception e) {
            RE_LOG.warn(e, "「D070040」incomeNotifyList处理出现异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void doIncomeNotify(RepayApplyContext repayContext, List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, RepayApply repayApply, List<DeductBill> deductBillList) {
        List<StageOrderWrapper> stageOrderWrapperList = dcpLoanCoreService.fetchStageOrderWrapperList(repayContext.getBo().getUid(), repayTrialPlanListComponentList, null);
        for (StageOrderWrapper stageOrderWrapper : stageOrderWrapperList) {
            for (StageOrderWrapper.StagePlan stagePlan : stageOrderWrapper.getStagePlanList()) {
                stagePlan.setStageOrderNo(stageOrderWrapper.getStageOrderNo());
            }
        }
        Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        Map<String, List<RepayDetailBo.RepayDetailPlan>> repayDetailBoByStagePlanNoMap = classifyRepayDetailBoByStagePlanNo(deductBillList);
        List<IncomeNotify.NotifyPlan> notifyPlanList = buildNotifyPlans(repayDetailBoByStagePlanNoMap, stagePlanMap);
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = classifyNotifyPlanListByStageOrderNo(notifyPlanList);

        List<IncomeNotify> incomeNotifyList = buildIncomeNotifyList(repayTrialPlanListComponentList, stageOrderWrapperByOrderNoMap, repayApply, notifyPlanListByOrderNoMap);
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

    private List<IncomeNotify> buildIncomeNotifyList(List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap, RepayApply repayApply, Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap) {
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
                incomeNotify.setExt(buildExt(stageOrderWrapperByOrderNoMap.get(stageOrderNo)));
                incomeNotifyList.add(incomeNotify);
            });
        }
        return incomeNotifyList;
    }

    private String buildExt(StageOrderWrapper stageOrderWrapper) {
        JSONObject ext = new JSONObject();
        ext.put("orderStatus", calcOrderStatusForIncomeNotify(stageOrderWrapper.getOrderStatus()));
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

    private List<IncomeNotify.NotifyPlan> buildNotifyPlans(Map<String, List<RepayDetailBo.RepayDetailPlan>> repayDetailBoByStagePlanNoMap, Map<String, StageOrderWrapper.StagePlan> stagePlanMap) {
        List<IncomeNotify.NotifyPlan> notifyPlanList = Lists.newArrayList();
        repayDetailBoByStagePlanNoMap.forEach((stagePlanNo, repayDetailPlanList) -> {
            StageOrderWrapper.StagePlan stagePlan = stagePlanMap.get(stagePlanNo);
            IncomeNotify.NotifyPlan notifyPlan = IncomeNotify.NotifyPlan.builder()
                    .stageOrderNo(stagePlan.getStageOrderNo())
                    .leftAmount(stagePlan.getLeftAmount())
                    .status(stagePlan.getLendStatus())
                    .stageNo(stagePlan.getStageNo())
                    .realRepayAmount(repayDetailPlanList.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getRealRepayAmount).sum())
                    .totalAmount(repayDetailPlanList.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getRepayAmount).sum())
                    .principle(repayDetailPlanList.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getPrinciple).sum())
                    .fee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getFee(), 0)).sum())
                    .interest(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getInterest(), 0)).sum())
                    .lateFee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getLateFee(), 0)).sum())
                    .warrantyFee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getWarrantyFee(), 0)).sum())
                    .merchantFee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getMerchantFee(), 0)).sum())
                    .prepaymentFee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getPrepaymentFee(), 0)).sum())
                    .build();
            notifyPlanList.add(notifyPlan);
        });
        return notifyPlanList;
    }


    private Map<String, List<RepayDetailBo.RepayDetailPlan>> classifyRepayDetailBoByStagePlanNo(List<DeductBill> deductBillList) {
        List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList = deductBillList.stream()
                .map(DeductBill::fetchExtInfo)
                .map(DeductBillExtInfo::getRepayDetailList)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        Map<String, List<RepayDetailBo.RepayDetailPlan>> repayPlanMap = Maps.newHashMap();
        repayDetailPlanList.forEach(item -> {
            repayPlanMap.computeIfAbsent(item.getStagePlanNo(), stagePlanList -> Lists.newArrayList());
            repayPlanMap.get(item.getStagePlanNo()).add(item);
        });
        return repayPlanMap;
    }
}
