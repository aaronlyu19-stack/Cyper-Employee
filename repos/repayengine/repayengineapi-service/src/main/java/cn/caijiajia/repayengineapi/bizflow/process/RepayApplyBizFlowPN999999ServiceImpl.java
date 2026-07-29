package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @description: 结束处理
 * @author: wuqingwu
 * @create: 2024/09/23 11:25
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN999999)
public class RepayApplyBizFlowPN999999ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN999999;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        repayContext.setRepayIncomeDetailList(null);
        repayContext.setRepaymentBillList(null);
        repayContext.setDeductBillList(null);
        repayContext.setRepayOrderBoList(null);
        repayContext.setRepayApply(null);
        return createSuccessProcessResult();
    }

}