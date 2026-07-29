package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.performer.impl.BankGateWayRepayPerformerImpl;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 资方扣款指令
 * @author: wuqingwu
 * @create: 2023/09/08 15:56
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170018)
public class RepayApplyBizFlowPH170018ServiceImpl extends AbstractRepayBizFlowServiceImpl {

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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170018;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        DeductBill deductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);
        if(BooleanUtils.isNotTrue(deductBill.fetchExtInfo().getNeedFundCheckDeduct())){
            return createSuccessProcessResult();
        }
        if(!deductBill.getPayChannel().isPayment()){
            return createPausedProcessResult("渠道错误,请排查");
        }
        //扣款前调用资方扣款确认，此逻辑资方只是需要一次调用链路，不执行扣款。无需关注结果。
        bankGateWayRepayPerformer.checkFundDeduct(deductBill, repayContext.getBo().getRepayWay());
        return createSuccessProcessResult();
    }

}
