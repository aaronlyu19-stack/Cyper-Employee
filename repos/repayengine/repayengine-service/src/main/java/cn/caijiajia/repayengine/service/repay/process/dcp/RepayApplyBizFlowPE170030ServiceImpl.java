package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 查询扣款结果
 * @author: wuqingwu
 * @create: 2024/04/09 15:59
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170030)
public class RepayApplyBizFlowPE170030ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductService deductService;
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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170030;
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
