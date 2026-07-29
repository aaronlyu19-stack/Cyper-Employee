package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @description: 订单解锁
 * @author: wuqingwu
 * @create: 2023/09/08 11:36
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170090)
public class RepayApplyBizFlowPH170090ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;
    @Autowired
    private IRepayApplyService repayApplyService;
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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170090;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), false);
        repayContext.getBo().setRepayStatus(repayApply.getRepayStatus());
        repayContext.getBo().setRepayAmount(repayApply.getRepayAmount());
        repayContext.getBo().setRepaySuccessAmount(repayApply.getRepaySuccessAmount());
        repayContext.getBo().setRepayFailureAmount(repayApply.getRepayFailureAmount());

        if (!repayContext.getBo().getRepayStatus().isFinished()) {
            return createPausedProcessResult(
                    String.format(ErrorCode.STAGE_CAN_NOT_BE_UNLOCKED_DUE_TO_UNFINISHED_REPAY_STATUS.getMsg(),
                            repayContext.getBo().getRepayApplyNo()));
        }
        String repayLockSerial = repayApply.getRepayApplyNo();
        try{
            loanCoreRepayService.cancelRepayPlans(repayLockSerial);
        } catch (CjjClientException | CjjServerException | HttpClientException e) {
            return createPausedProcessResult(e.getMessage());
        }
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayLockSerial);
        // 更新还款入账成功时间，入账成功时间以解锁时间为准
        deductBillList.stream().forEach(deductBill -> {
            DeductBillExtInfo extInfo = deductBill.fetchExtInfo();
            extInfo.setRecordEndedAt(LocalDateTime.now());
            deductBill.setDeductBillExtInfo(extInfo);
            deductBillService.updateExtInfo(deductBill.getRepayApplyNo(), deductBill.getDeductBillNo(),
                    deductBill.getDeductBillExtInfo(), CommonConst.REPAY_ENGINE);

        });
        return createSuccessProcessResult();
    }
}
