package cn.caijiajia.repayengine.service.repay.process.impl;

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
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @desc：TODO @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070070S1ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private LoanCoreRepayService loanCoreRepayService;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070070S1;
    }

    @Override
    public void destroy() {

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
        String repayLockSerial = StringUtils.isEmpty(repayContext.getBo().getRepayLockSerial())
            ? repayContext.getBo().getRepayApplyNo() : repayContext.getBo().getRepayLockSerial();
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
