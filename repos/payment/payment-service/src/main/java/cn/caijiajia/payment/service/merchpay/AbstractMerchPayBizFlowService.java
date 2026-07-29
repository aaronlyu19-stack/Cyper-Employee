package cn.caijiajia.payment.service.merchpay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayContext;
import cn.caijiajia.payment.service.common.bizflow.impl.AbstractPaymentBizFlowService;

/**
 * @description: user pay 流程抽象类
 * @date 2021-08-31
 */
public abstract class AbstractMerchPayBizFlowService extends AbstractPaymentBizFlowService<MerchPayContext> {

    @Override
    public void initFacts(ProcessContext<MerchPayContext> processContext) {
        MerchPayContext merchPayContext = processContext.getRequestParam();

        if (merchPayContext instanceof MerchPayApplyContext) {
            initFacts((MerchPayApplyContext) merchPayContext, processContext);
            return;
        }

        throw new CjjServerException(ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getCode(), ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }

    protected void initFacts(MerchPayApplyContext merchPayApplyContext, ProcessContext<MerchPayContext> processContext) {

    }

    @Override
    public ProcessResult process(MerchPayContext merchPayContext) {
        if (merchPayContext instanceof MerchPayApplyContext) {
            return process((MerchPayApplyContext) merchPayContext);
        }

        return createErrorProcessResult(ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }

    /**
     * 代付主流程
     * @param merchPayApplyContext
     * @return
     */
    protected abstract ProcessResult process(MerchPayApplyContext merchPayApplyContext);

    @Override
    public void refreshFacts(ProcessContext<MerchPayContext> processContext) {
        MerchPayContext merchPayContext = processContext.getRequestParam();

        if (merchPayContext instanceof MerchPayApplyContext) {
            refreshFacts((MerchPayApplyContext) merchPayContext, processContext);
            return;
        }

        throw new CjjServerException(ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getCode(), ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }
    protected void refreshFacts(MerchPayApplyContext merchPayApplyContext, ProcessContext<MerchPayContext> processContext) {

    }
}