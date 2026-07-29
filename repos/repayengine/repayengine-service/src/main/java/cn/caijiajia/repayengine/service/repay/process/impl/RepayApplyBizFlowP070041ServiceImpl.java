package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.monitor.incomeresulttoas.IncomeResultToAsService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070041ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private ConfigFunctions configFunction;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private IncomeResultToAsService incomeResultToAsService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070041;

    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        if (repayContext.getSubBizSerial() != null) {
            deductBillList = deductBillList.stream().filter(deductBill -> deductBill.getRepaymentBillNo().equals(repayContext.getSubBizSerial())).collect(Collectors.toList());
        }
        deductBillList = deductBillList.stream()
                .filter(item -> item.getDeductStatus() == DeductStatus.RECORD_SUCCESS)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(deductBillList)) {
            return createSuccessProcessResult();
        }
        if (repayContext.getBo().getStagePlanItemList().stream()
                .noneMatch(plan -> configFunction.pushIncomeResultToAs(plan.getAssetBank(), plan.getAssetId()))) {
            return createSuccessProcessResult();
        }
        pushIncomeToAs(repayContext.getBo(), repayContext.getStageOrderContextMap(), deductBillList);
        return createSuccessProcessResult();
    }

    private void pushIncomeToAs(RepayApplyBo bo, Map<String, StageOrderContext> stageOrderContextMap, List<DeductBill> deductBillList) {
        if (CollectionUtils.isEmpty(deductBillList)) {
            return;
        }
        List<String> orderList = bo.getStagePlanItemList().stream().map(StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orderList)) {
            RE_LOG.warn(null, "将入账结果推送到结算系统数据准备时，数据有误:" + "orderList:" + CollectionUtils.size(orderList));
            return;
        }
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailByConditions(bo.getUid(), null, orderList, null);
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(bo.getRepayApplyNo(), false);
        incomeResultToAsService.pushIncomeResultToAs(bo, stageOrderContextMap, deductBillList, repayApply, stageOrderWrapperList);
    }
}
