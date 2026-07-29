package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.service.repay.RepayIncomeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 入账后更新还款状态
 * @description: 入账后更新还款状态
 * @author: wuqingwu
 * @create: 2024/09/23 11:23
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170040)
public class RepayApplyBizFlowPN170040ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayIncomeService repayIncomeService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170040;
    }

    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        RepayStatus repayStatus = repayIncomeService.dealRepayStatusAfterIncome(repayContext.getRepayApply().getRepayApplyNo());
        repayContext.getRepayApply().setRepayStatus(repayStatus);
        return createSuccessProcessResult();
    }


}