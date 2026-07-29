package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070001ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private DeductService deductService;
    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070001;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo((repayContext).getBo().getRepayApplyNo());
        deductBillList.stream()
                .filter(deductBill -> DeductStatus.DEDUCT_SUCCESS.equals(deductBill.getDeductStatus()) || DeductStatus.DEDUCT_FAILED.equals(deductBill.getDeductStatus()))
                .filter(deductBill -> PayType.COUPON_PAY.equals(deductBill.getPayType()) || PayType.DEDUCT_PAY.equals(deductBill.getPayType()))
                .forEach(deductBill -> {
                    updateDeduct4DeductFailure(deductBill);
                });

        return createSuccessProcessResult();
    }


    private void updateDeduct4DeductFailure(DeductBill couponDeductBill) {
        if (DeductStatus.DEDUCT_SUCCESS.equals(couponDeductBill.getDeductStatus()) || DeductStatus.DEDUCT_FAILED.equals(couponDeductBill.getDeductStatus())) {
            couponDeductBill.setRealDeductAmount(0);
            couponDeductBill.setDeductStatus(DeductStatus.RECORD_FAILED);
            deductBillService.updateSuccessAmountAndStatusAndExtInfo(couponDeductBill.getDeductBillNo(), couponDeductBill.getDeductAmount(), couponDeductBill.getRealDeductAmount(), couponDeductBill.getDeductStatus(), couponDeductBill.fetchExtInfo());
        }
    }
}
