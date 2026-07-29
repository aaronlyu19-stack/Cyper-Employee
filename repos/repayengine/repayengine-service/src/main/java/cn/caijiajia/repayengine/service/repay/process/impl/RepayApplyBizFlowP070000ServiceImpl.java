package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.performer.impl.CouponRepayPerformerImpl;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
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
public class RepayApplyBizFlowP070000ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private CouponRepayPerformerImpl couponRepayPerformer;
    @Autowired
    private DeductService deductService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070000;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());

        //优惠券或折扣券拆分出的扣款单,锁定优惠券，状态更新为DEDUCT_SUCCESS/DEDUCT_FAILED
        deductBillList.stream().filter(deductBill -> PayType.isCouponPay(deductBill.getPayType()) || PayType.isDeductPay(deductBill.getPayType()))
                .sorted(Comparator.comparingInt(DeductBill::getDeductSeqNo))
                .forEach(deductBill -> {
                    deductBillService.updateStatusAndExtInfo(deductBill.getDeductBillNo()
                            , DeductStatus.PRE_DEDUCT, deductBill.getDeductBillExtInfo(),
                            CommonConst.REPAY_ENGINE);
                    deductService.doDeducting(deductBill);
                });
        return createSuccessProcessResult();
    }
}
