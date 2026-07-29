package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.RepaySceneEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.IncomeBillSynchStatusEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillTypeEnum;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillOrderInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentIncomeBillUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 生成入账单
 * @author: wuqingwu
 * @create: 2024/04/09 16:31
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170120)
public class RepayApplyBizFlowPE170120ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;

    @Autowired
    private IDeductBillService deductBillService;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170120;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());

        // 所有扣款单列表
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repaymentBill.getRepaymentBillNo());

        // 账期制因多资方或者多账期均是一笔扣款，所以需要等所有扣款单都结束后一笔入账
        if (!deductBillList.stream().allMatch(item -> item.getDeductStatus().isDeductFinished())) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR.getMsg(), repayApplyBo.getRepayApplyNo()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR);
        }


        // 获取扣款成功扣款单列表
        List<DeductBill> deductSuccessBillList = deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus())).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return createSuccessProcessResult();
        }

        List<RepaymentIncomeBill> repaymentIncomeBillList = Lists.newArrayList();
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillHandleForDcpList());
        for(RepayTrialPlanListComponent repayTrialPlanListComponent : repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList()){
            Map<String, List<StagePlanRepayComponent>> repayPlanByRepaySceneMap = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getRepayScene));
            repayPlanByRepaySceneMap.forEach((repayScene,stagePlanRepayComponentList) -> {
                repaymentIncomeBillList.add(RepaymentIncomeBill.builder()
                        .uid(repayApplyBo.getUid())
                        .incomeBillNo(IDUtils.genUUID())
                        .repayApplyNo(repayApplyBo.getRepayApplyNo())
                        .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                        .incomeSeqNo(RepaySceneEnum.valueOf(repayScene).getOrder())
                        .incomeType(IncomeBillTypeEnum.TO_FUND)
                        .synchStatus(IncomeBillSynchStatusEnum.INIT)
                        .incomeStatus(RepaymentIncomeBillUtils.getIncomeStatus(repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getRechargeType).distinct().collect(Collectors.toList())))
                        .assetBank(repayTrialPlanListComponent.getAssetBank())
                        .assetId(repayTrialPlanListComponent.getAssetId())
                        .incomeOrderList(buildIncomeOrderList(stagePlanRepayComponentList))
                        .repayScene(repayScene)
                        .build());
            });
        }
        refreshIncomeBillSeq(repaymentIncomeBillList);
        repaymentIncomeBillService.batchSaveIncomeBill(repaymentIncomeBillList);
        return createSuccessProcessResult();
    }

    private void refreshIncomeBillSeq(List<RepaymentIncomeBill> repaymentIncomeBillList) {
        int num = 1;
        repaymentIncomeBillList.sort(Comparator.comparingInt(RepaymentIncomeBill::getIncomeSeqNo));
        for (RepaymentIncomeBill repaymentIncomeBill : repaymentIncomeBillList) {
            repaymentIncomeBill.setIncomeSeqNo(num++);
        }
    }

    private List<IncomeBillOrderInfo> buildIncomeOrderList(List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        Map<String, List<StagePlanRepayComponent>> planListByOrderNoMap = stagePlanRepayComponentList.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo));
        List<IncomeBillOrderInfo> incomeBillOrderInfoList = Lists.newArrayList();
        planListByOrderNoMap.forEach((orderNo,planRepayComponentList) -> {
            incomeBillOrderInfoList.add(IncomeBillOrderInfo.builder()
                    .orderNo(orderNo)
                    .planInfoList(planRepayComponentList.stream().map(this::buildPlanList).collect(Collectors.toList()))
                    .build());
        });
        return incomeBillOrderInfoList;
    }

    private IncomeBillOrderInfo.IncomeBillPlanInfo buildPlanList(StagePlanRepayComponent planRepayComponent) {
        return IncomeBillOrderInfo.IncomeBillPlanInfo.builder().planNo(planRepayComponent.getStagePlanNo()).build();
    }


}
