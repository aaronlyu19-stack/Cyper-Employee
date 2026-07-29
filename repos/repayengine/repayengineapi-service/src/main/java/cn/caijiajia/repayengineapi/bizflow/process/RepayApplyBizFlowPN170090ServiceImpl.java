package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 订单解锁
 * @description: 订单解锁
 * @author: wuqingwu
 * @create: 2024/09/23 11:23
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170090)
public class RepayApplyBizFlowPN170090ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanCoreClientService loanCoreClientService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170090;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        loanCoreClientService.cancelRepayPlans(repayContext.getRepayApply().getUid(),repayContext.getBizSerial());
        return createSuccessProcessResult();
    }


}