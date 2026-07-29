package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 等待子流程结束
 * @author: wuqingwu
 * @create: 2023/09/08 11:30
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170080)
public class RepayApplyBizFlowPH170080ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170080;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //校验所有还款单状态是否为终态
        List<RepaymentBill> repaymentBillList = repaymentBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), false);
        if(CollectionUtils.isNotEmpty(repaymentBillList) && repaymentBillList.stream().anyMatch(repaymentBill -> !repaymentBill.getRepayStatus().isFinished())){
            return createPausedProcessResult(ErrorCode.UNFINISHED_REPAY_OR_DEDUCT_STATUS.getMsg());
        }
        //所有还款单均处理完成以后才可以执行后续流程
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        if(CollectionUtils.isEmpty(deductBillList)){
            return createPausedProcessResult(ErrorCode.UNFINISHED_REPAY_OR_DEDUCT_STATUS.getMsg());
        }
        long handleFinishedCounter = deductBillList.stream()
                .filter(deductBill -> deductBill.fetchExtInfo().getHandleFinished() != null)
                .filter(deductBill -> deductBill.fetchExtInfo().getHandleFinished())
                .count();
        long unRepayFinishedDeductCounter = deductBillList.stream().filter(deductBill -> !deductBill.getDeductStatus().isRepayFinished()).count();

        if (unRepayFinishedDeductCounter > 0 || handleFinishedCounter != deductBillList.size()) {
            return createPausedProcessResult(ErrorCode.UNFINISHED_REPAY_OR_DEDUCT_STATUS.getMsg());
        }
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), false);
        if (!repayApply.getRepayStatus().isFinished()) {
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
