package cn.caijiajia.payment.service.withdraw.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.withdraw.AbstractWithdrawBizFlowService;
import lombok.extern.slf4j.Slf4j;

/**
 * 预留节点
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_WITHDRAW_PROCESS_NODE_400130)
public class WithdrawBizFlow400130ServiceImpl extends AbstractWithdrawBizFlowService {

    @Override
    protected ProcessResult process(WithdrawApplyContext withdrawApplyContext) {
        return createSuccessProcessResult();
    }
}
