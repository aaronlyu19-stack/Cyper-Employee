package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.performer.impl.BankGateWayRepayPerformerImpl;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 发起资方扣款确认
 * @author: wuqingwu
 * @create: 2023/04/03 18:52
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPH070018ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private BankGateWayRepayPerformerImpl bankGateWayRepayPerformer;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070018;
    }

    @Override
    public void destroy() {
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
