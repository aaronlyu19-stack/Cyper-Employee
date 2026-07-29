package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.performer.impl.BankGateWayRepayPerformerImpl;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 执行资方入账
 * @author: wuqingwu
 * @create: 2023/09/11 14:28
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170031)
public class RepayApplyBizFlowPH170031ServiceImpl extends AbstractRepayBizFlowServiceImpl {



    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private BankGateWayRepayPerformerImpl bankGateWayRepayPerformer;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170031;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        DeductBill deductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);
        if(deductBill.getDeductStatus() != DeductStatus.DEDUCT_SUCCESS || PayChannel.PAYMENT != deductBill.getPayChannel()){
            return createSuccessProcessResult();
        }
        // docking的还款接口，此处仅用于资方入账，此处无还款功能
        RepayQueryResult result = bankGateWayRepayPerformer.doFundIncome(deductBill, repayContext.getBo().getRepayWay());
        if (result.getResult() != RepayQueryResult.RepayResult.SUCCESS) {
            return createPausedProcessResult("资方入账状态异常:" + result.getResult());
        }
        return createSuccessProcessResult();
    }
}
