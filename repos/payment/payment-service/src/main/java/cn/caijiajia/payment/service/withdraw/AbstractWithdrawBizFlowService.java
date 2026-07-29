package cn.caijiajia.payment.service.withdraw;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawContext;
import cn.caijiajia.payment.service.common.bizflow.impl.AbstractPaymentBizFlowService;

/**
 * 提现
 */
public abstract class AbstractWithdrawBizFlowService extends AbstractPaymentBizFlowService<WithdrawContext> {

    @Override
    public void initFacts(ProcessContext<WithdrawContext> processContext) {
        WithdrawContext withdrawContext = processContext.getRequestParam();

        if (withdrawContext instanceof WithdrawApplyContext) {
            initFacts((WithdrawApplyContext) withdrawContext, processContext);
            return;
        }

        throw new CjjServerException(ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getCode(), ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }

    protected void initFacts(WithdrawApplyContext withdrawApplyContext, ProcessContext<WithdrawContext> processContext) {

    }

    @Override
    public ProcessResult process(WithdrawContext withdrawContext) {
        if (withdrawContext instanceof WithdrawApplyContext) {
            return process((WithdrawApplyContext) withdrawContext);
        }

        return createErrorProcessResult(ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }

    /**
     * 代付主流程
     * @param withdrawApplyContext
     * @return
     */
    protected abstract ProcessResult process(WithdrawApplyContext withdrawApplyContext);

    @Override
    public void refreshFacts(ProcessContext<WithdrawContext> processContext) {
        WithdrawContext withdrawContext = processContext.getRequestParam();

        if (withdrawContext instanceof WithdrawContext) {
            refreshFacts((WithdrawApplyContext) withdrawContext, processContext);
            return;
        }

        throw new CjjServerException(ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getCode(), ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }

    protected void refreshFacts(WithdrawApplyContext withdrawApplyContext, ProcessContext<WithdrawContext> processContext) {

    }
}