package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.sunline.feignclient.model.tfc.repay.RepayIncomeV2RespFeign;
import cn.sunline.feignclient.model.tfc.repay.RepayLoanInfo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 客账入账
 * @author: wuqingwu
 * @create: 2024/04/12 10:24
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170036)
public class RepayApplyBizFlowPE170036ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    /**
     * 扣款结束状态
     */
    private static final Set<DeductStatus> DEDUCT_FINISH_SET = Sets.newHashSet(DeductStatus.DEDUCT_SUCCESS, DeductStatus.DEDUCT_FAILED, DeductStatus.ABORTED);

    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayDataService repayDataService;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private LoanCoreRepayService loanCoreRepayService;
    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170036;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            doIncome(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "账期制入账「PE170036」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }


    private void doIncome(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        // 所有未入账的扣款单列表
        List<DeductBill> unRecordDeductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo()).stream()
                .filter(item -> !item.getDeductStatus().isRepayFinished())
                .collect(Collectors.toList());

        // 账期制因多资方或者多账期均是一笔扣款，所以需要等所有扣款单都结束后一笔入账
        if (!unRecordDeductBillList.stream().allMatch(item -> DEDUCT_FINISH_SET.contains(item.getDeductStatus()))) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR.getMsg(), repayApplyBo.getRepayApplyNo()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR);
        }

        // 扣款失败的扣款单直接置为入账失败
        updateDeductFailedBill(unRecordDeductBillList);

        // 获取扣款成功需要入账的扣款单列表
        List<DeductBill> deductSuccessBillList = fetchDeductSuccessBillList(unRecordDeductBillList);

        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return;
        }

        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBillNo(),repayApplyBo.getRepaymentBillHandleForDcpList());
        List<RepayLoanInfo> repayLoanInfoList = Lists.newArrayList();
        RepayTrialPlanListComponent repayTrialPlanListComponent = repaymentBillHandleForDcp.getRepayTrialPlanListComponent();
        Map<String, List<StagePlanRepayComponent>> stagePlanByOrderNoMap = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo));

        Map<String, List<StagePlanRepayComponent>> repayComponetByOrderNoMap = CollectionUtils.isEmpty(repayApplyBo.getStagePlanRepayComponentList()) ? Maps.newHashMap()
                                                                    : repayApplyBo.getStagePlanRepayComponentList().stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo));
        stagePlanByOrderNoMap.forEach((orderNo, stagePlanList) -> {
            RepayLoanInfo repayLoanInfo = new RepayLoanInfo();
            repayLoanInfo.setBillNo(orderNo);
            repayLoanInfo.setRepayTermInfos(mergeRepayTermInfo(stagePlanList));
            repayLoanInfo.setRepaySceneExtInfoMap(buildExtInfoMap(repayComponetByOrderNoMap.get(orderNo),stagePlanList));
            repayLoanInfoList.add(repayLoanInfo);
        });
        List<String> billNoList = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getBillNo).distinct().collect(Collectors.toList());
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        RepayIncomeV2RespFeign incomeV2Resp = loanCoreRepayService.packageRepayIncome(repayApply, deductSuccessBillList, billNoList,
                repayLoanInfoList, repayApplyBo.getRepayApplyNo());
        // 结清订单状态更新
        Set<String> settleOrderSet = new HashSet<>(incomeV2Resp.getSettleLoanList());
        repayContext.getStageOrderWrapperList().forEach(stageOrderWrapper -> {
            if (settleOrderSet.contains(stageOrderWrapper.getStageOrderNo())) {
                stageOrderWrapper.setOrderStatus(StageOrderStatus.PAY_OFF.name());
            }
        });
        //更新入账成功
        deductSuccessBillList.forEach(deductBill -> {
            repayDataService.repayDeductBillSuccessful(deductBill);
        });
    }


    private Map<String, RepayLoanInfo.OrderExtInfoByScene> buildExtInfoMap(List<StagePlanRepayComponent> fundRepayComponentList,List<StagePlanRepayComponent> stagePlanRepayList) {
        if(CollectionUtils.isEmpty(fundRepayComponentList)){
            return Collections.emptyMap();
        }
        Map<String, RepayLoanInfo.OrderExtInfoByScene> extInfoBySceneMap = Maps.newHashMap();
        Map<String, List<StagePlanRepayComponent>> repaySceneMap = fundRepayComponentList.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getRepayScene));
        Map<String, List<StagePlanRepayComponent>> rechargeInfoMap = stagePlanRepayList.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getRepayScene));
        repaySceneMap.forEach((repayScene,repayComponentList) -> {
            extInfoBySceneMap.put(repayScene,buildOrderExt(repayComponentList,rechargeInfoMap.get(repayScene)));
        });

        return extInfoBySceneMap;
    }

    private RepayLoanInfo.OrderExtInfoByScene buildOrderExt(List<StagePlanRepayComponent> fundRepayComponentList,List<StagePlanRepayComponent> stagePlanRechargeList) {

        List<String> rechargeTypeList = stagePlanRechargeList.stream().map(StagePlanRepayComponent::getRechargeType).distinct().collect(Collectors.toList());
        if(CollectionUtils.isEmpty(rechargeTypeList) || rechargeTypeList.size() > 1){
            throw REExceptionUtils.newClientException(ErrorCode.RECHARGE_TYPE_STATUS_ERROR, JSON.toJSONString(rechargeTypeList));
        }
        RepayLoanInfo.OrderExtInfoByScene extInfoByScene = new RepayLoanInfo.OrderExtInfoByScene();
        extInfoByScene.setFundTag(fundRepayComponentList.get(0).getFundIncomeStatus());
        extInfoByScene.setRechargeTypeEnum(rechargeTypeList.get(0));
        List<StagePlanRepayComponent> planRepayComponentList = fundRepayComponentList.stream().filter(item -> CollectionUtils.isNotEmpty(item.getRepayComponentInfoList())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(planRepayComponentList)){
            extInfoByScene.setBankRepayPlans(repayTrialV3Tool.assembleBankStagePlansV3(planRepayComponentList));
        }
        return extInfoByScene;
    }

    //获取需要入账的扣款单列表
    private List<DeductBill> fetchDeductSuccessBillList(List<DeductBill> unRecordDeductBillList) {
        List<DeductBill> deductSuccessBillList = Lists.newArrayList();

        //获取所有扣款成功的扣款单分组（BY 还款单号分组）
        Map<String, List<DeductBill>> successDeductBillGroup = unRecordDeductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.groupingBy(DeductBill::getRepaymentBillNo));

        //如果当前入账分组中仅有优惠券类支付成功，其他支付方式失败时，则优惠券自动废弃
        successDeductBillGroup.forEach((repaymentBillNoItem, deductBillListItem) -> {
            if (deductBillListItem.stream().allMatch(item -> PayType.isCouponPay(item.getPayType()) || PayType.isDeductPay(item.getPayType()))) {
                deductBillListItem.forEach(deductBill -> {
                    deductBill.setRealDeductAmount(0);
                    repayDataService.repayDeductBillFailure(deductBill);
                });
            } else {
                deductSuccessBillList.addAll(deductBillListItem);
            }
        });
        return deductSuccessBillList;
    }


    private List<RepayLoanInfo.RepayTermInfo> mergeRepayTermInfo(List<StagePlanRepayComponent> stagePlanList) {
        List<RepayLoanInfo.RepayTermInfo> termInfoList = Lists.newArrayList();
        stagePlanList.forEach(stagePlan -> {
            RepayLoanInfo.RepayTermInfo termInfo = new RepayLoanInfo.RepayTermInfo();
            termInfo.setTermId(stagePlan.getStagePlanNo());
            termInfo.setTermNo(stagePlan.getStageNo());
            termInfoList.add(termInfo);
        });
        return termInfoList;
    }

    //将扣款结果失败的扣款单自动置换为入账失败状态
    private void updateDeductFailedBill(List<DeductBill> deductBillList) {
        deductBillList = deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
        for (DeductBill deductBill : deductBillList) {
            repayDataService.repayDeductBillFailure(deductBill);
        }
    }

    @Override
    public void postProcess(RepayContext repayContext) {
        if (repayContext instanceof RepayApplyContext) {
            RepayApplyContext repayApplyContext = (RepayApplyContext) repayContext;
            repayApplyContext.getBo().setStagePlanRepayComponentList(null);
        }
    }

}
