package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 扣款结果查询
 *
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070025S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private DeductService deductService;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070025S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        DeductBill currentDeductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);
        if (!currentDeductBill.getDeductStatus().isFinishedStatus()) {
            currentDeductBill.fetchExtInfo().setStageOrderWrapperList(repayContext.getStageOrderWrapperList());
            deductService.doQueryDeductResult(currentDeductBill);
        }
        if (!currentDeductBill.getDeductStatus().isFinishedStatus()) {
            return createPausedProcessResult("扣款结果确认中");
        }
        return createSuccessProcessResult();
    }
}
