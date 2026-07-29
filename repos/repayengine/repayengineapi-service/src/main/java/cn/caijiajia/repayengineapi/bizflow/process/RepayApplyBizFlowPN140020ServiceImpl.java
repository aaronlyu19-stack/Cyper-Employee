package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 锁单
 * @description: 锁单
 * @author: wuqingwu
 * @create: 2024/09/12 16:11
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN140020)
public class RepayApplyBizFlowPN140020ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private LoanCoreClientService loanCoreClientService;
    @Autowired
    private RepayApplyService repayApplyService;


    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN140020;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        loanCoreClientService.tryRepayPlans(repayContext.getRepayApply());
        repayApplyService.updateStatus(repayContext.getRepayApply().getRepayApplyNo(), RepayStatus.PRE_LOCK,RepayStatus.PRE_LOCK.getCaption());
        return createSuccessProcessResult();
    }

    @Override
    protected void dealException(ProcessContext<RepayFlowContext> processContext, RepayFlowContext repayContext) {
        repayApplyService.initAbortByBizSerial(repayContext.getBizSerial(),repayContext.getMessage());
    }

}
