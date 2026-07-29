package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.dcp.service.DcpLoanCoreService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.monitor.incomeresulttoas.IncomeResultToAsService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD070041ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private ConfigFunctions configFunction;

    @Autowired
    private IncomeResultToAsService incomeResultToAsService;

    @Autowired
    private DcpLoanCoreService dcpLoanCoreService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D070041;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        if (repayApplyBo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::fetchUnmergeRepayTrialPlanListComponentList)
                .flatMap(Collection::stream)
                .noneMatch(repayTrialPlanListComponent ->
                        configFunction.pushIncomeResultToAs(repayTrialPlanListComponent.getAssetBank(), repayTrialPlanListComponent.getAssetId()))) {
            return createSuccessProcessResult();
        }

        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        deductBillList = deductBillList.stream()
                .filter(item -> item.getDeductStatus() == DeductStatus.RECORD_SUCCESS)
                .filter(item -> item.getPayType() != PayType.DEDUCT_PAY && item.getPayType() != PayType.COUPON_PAY)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(deductBillList)) {
            return createSuccessProcessResult();
        }

        List<StageOrderWrapper> stageOrderWrapperList = fetchFullStageOrderWrapperList(repayApplyBo);
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        incomeResultToAsService.pushIncomeResultToAs(repayApplyBo, repayContext.getStageOrderContextMap(), deductBillList, repayApply, stageOrderWrapperList);
        return createSuccessProcessResult();
    }

    /**
     * 获取订单全量分期，客户账还款计划
     */
    private List<StageOrderWrapper> fetchFullStageOrderWrapperList(RepayApplyBo repayApplyBo) {
        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = repayApplyBo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::fetchUnmergeRepayTrialPlanListComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        return dcpLoanCoreService.simpleFetchStageOrderWrapperList(repayApplyBo.getUid(), repayTrialPlanListComponentList.stream()
                        .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                        .flatMap(Collection::stream)
                        .map(StagePlanRepayComponent::getStageOrderNo)
                        .distinct()
                        .collect(Collectors.toList()),
                null, null);
    }
}
