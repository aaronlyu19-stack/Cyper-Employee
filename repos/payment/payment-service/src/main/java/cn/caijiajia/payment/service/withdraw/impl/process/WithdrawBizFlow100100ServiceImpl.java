package cn.caijiajia.payment.service.withdraw.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.withdraw.AbstractWithdrawBizFlowService;
import lombok.extern.slf4j.Slf4j;

/**PF-tradebiz_Payment_Withdraw_V1.0.0
 * 提现流程参数检查
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_WITHDRAW_PROCESS_NODE_100100)
public class WithdrawBizFlow100100ServiceImpl extends AbstractWithdrawBizFlowService {

    @Override
    protected ProcessResult process(WithdrawApplyContext withdrawApplyContext) {
        return createSuccessProcessResult();
    }
}
