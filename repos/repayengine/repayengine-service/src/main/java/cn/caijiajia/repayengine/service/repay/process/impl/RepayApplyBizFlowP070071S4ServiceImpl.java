package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @desc：并发批量入账流程收尾，所有还款单均处理完成以后才可以执行后续流程
 * @date：2021-05-19 10:48:29
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070071S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private LoanClient loanClient;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070071S4;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_TRIAL_STRATEGY, CommonConst.FEE_CALCULATOR_REPAY_TRIAL_V2);
        if (repayContext instanceof RepayApplyContext && BooleanUtils.isTrue(((RepayApplyContext) repayContext).getRepayTrialV3StrategyUsedFlag())) {
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_TRIAL_STRATEGY, CommonConst.FEE_CALCULATOR_REPAY_TRIAL_V3);
        }
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //所有还款单均处理完成以后才可以执行后续流程
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        long handleFinishedCounter = deductBillList.stream()
                .filter(deductBill -> deductBill.fetchExtInfo().getHandleFinished() != null)
                .filter(deductBill -> deductBill.fetchExtInfo().getHandleFinished())
                .count();
        long unRepayFinishedDeductCounter = deductBillList.stream().filter(deductBill -> !deductBill.getDeductStatus().isRepayFinished()).count();

        if (unRepayFinishedDeductCounter > 0 || handleFinishedCounter != deductBillList.size()) {
            return createPausedProcessResult(ErrorCode.UNFINISHED_REPAY_OR_DEDUCT_STATUS.getMsg());
        }
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), false);
        if (handleFinishedCounter == deductBillList.size() && !repayApply.getRepayStatus().isFinished()) {
            Integer repaySuccessAmt = deductBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum();
            Integer repayFailureAmt = IntegerUtil.add(repayContext.getReq().getRepayAmount(), -1 * repaySuccessAmt);
            RepayStatus repayStatus = repaySuccessAmt == 0 ? RepayStatus.FAILURE : (repayFailureAmt == 0 ? RepayStatus.SUCCESS : RepayStatus.PART_SUCCESS);
            repayApplyService.updateRepayApplyAmountAndStatus(repayContext.getBo().getRepayApplyNo(), repayApply.getRepayAmount(), repaySuccessAmt, repayStatus);
        }
        RepayApply tRepayApply = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), false);
        if (!tRepayApply.getRepayStatus().isFinished()) {
            return createPausedProcessResult(ErrorCode.UNFINISHED_REPAY_OR_DEDUCT_STATUS.getMsg());
        }
        return createSuccessProcessResult();
    }
}
