package cn.caijiajia.payment.service.userpay.impl.process.ledgeraccount;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;

/**
 *代收分账结果查询前置
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_400101)
public class UserPayLedgerAccountBizFlow400101ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public ProcessResult process(UserPayAsyncTaskContext userPayAsyncTaskContext) {
        return createSuccessProcessResult();
    }

}
