package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.RepaymentBill;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import cn.caijiajia.repayengineapi.service.split.RepaymentBillSplitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 拆还款单
 * @description: 拆还款单
 * @author: wuqingwu
 * @create: 2024/09/12 16:10
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN140010)
public class RepayApplyBizFlowPN140010ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private RepaymentBillSplitService repaymentBillSplitService;
    @Autowired
    private RepayApplyService repayApplyService;


    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN140010;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        List<RepaymentBill> repaymentBillList = repaymentBillSplitService.createRepaymentBill(repayContext.getRepayApply(),repayContext.getRepayOrderBoList());
        repayContext.setRepaymentBillList(repaymentBillList);
        return createSuccessProcessResult();
    }


    @Override
    protected void dealException(ProcessContext<RepayFlowContext> processContext, RepayFlowContext repayContext) {
        repayApplyService.initAbortByBizSerial(repayContext.getBizSerial(),repayContext.getMessage());
    }
}
