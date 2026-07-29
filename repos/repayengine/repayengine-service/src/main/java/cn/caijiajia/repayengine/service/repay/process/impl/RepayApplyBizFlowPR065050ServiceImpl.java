package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;

/**
 * @description: 限额拆单逻辑处理
 * @author: wuqingwu
 * @create: 2022/06/02 16:18
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR065050)
public class RepayApplyBizFlowPR065050ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR065050;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        //订单制（随借随还）暂不支持限额拆单，默认此逻辑处理。
        adjustDeductBillSeqNo(repayApplyBo.getCurrentDeductBillList());
        return createSuccessProcessResult();
    }




    private void adjustDeductBillSeqNo(List<DeductBill> deductBillList) {
        int num = 1;
        deductBillList.sort(Comparator.comparingInt(DeductBill::getDeductSeqNo));
        for (DeductBill deductBill : deductBillList) {
            deductBill.setDeductSeqNo(num++);
            deductBill.fetchExtInfo().setCanSplit(Boolean.FALSE);
            deductBill.fetchExtInfo().setSplitFinishedByAmountLimit(Boolean.TRUE);
        }
    }
}
