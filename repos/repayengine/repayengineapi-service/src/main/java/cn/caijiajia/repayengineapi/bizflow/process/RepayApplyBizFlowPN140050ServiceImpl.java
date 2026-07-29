package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.service.repay.RepayDealService;
import cn.caijiajia.repayengineapi.service.repo.RepaymentBillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @description: 保存还款单
 * @author: wuqingwu
 * @create: 2024/09/14 17:08
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN140050)
public class RepayApplyBizFlowPN140050ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepaymentBillService repaymentBillService;
    @Autowired
    private RepayDealService repayDealService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN140050;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        repaymentBillService.batchSave(repayContext.getRepaymentBillList());
        return createSuccessProcessResult();
    }

    @Override
    protected void dealException(ProcessContext<RepayFlowContext> processContext, RepayFlowContext repayContext) {
        repayDealService.initAbortAndUnlock(repayContext.getRepayApply().getUid(),repayContext.getBizSerial(),repayContext.getMessage());
    }
}
