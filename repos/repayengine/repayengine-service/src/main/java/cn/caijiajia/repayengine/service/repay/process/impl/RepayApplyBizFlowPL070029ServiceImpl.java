package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 轻资产等待扣款结果
 * @author: wuqingwu
 * @create: 2021/07/30 20:16
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL070029ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070029;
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
