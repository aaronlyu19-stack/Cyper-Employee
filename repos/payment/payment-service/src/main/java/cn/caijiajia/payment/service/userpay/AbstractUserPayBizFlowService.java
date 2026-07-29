package cn.caijiajia.payment.service.userpay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayChannelRouterContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import cn.caijiajia.payment.service.common.bizflow.impl.AbstractPaymentBizFlowService;

/**
 * @description: user pay 流程抽象类
 * @date 2021-08-31
 */
public abstract class AbstractUserPayBizFlowService extends AbstractPaymentBizFlowService<UserPayContext> {

    @Override
    public void initFacts(ProcessContext<UserPayContext> processContext) {
        UserPayContext userPayContext = processContext.getRequestParam();
        if (userPayContext instanceof UserPayApplyContext) {
            initFacts((UserPayApplyContext) userPayContext, processContext);
            return;
        }
        if (userPayContext instanceof UserPayAsyncTaskContext) {
            initFacts((UserPayAsyncTaskContext) userPayContext, processContext);
            return;
        }
        if (userPayContext instanceof UserPayChannelRouterContext) {
            initFacts((UserPayChannelRouterContext) userPayContext, processContext);
            return;
        }

        throw new CjjServerException(ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getCode(), ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }

    public void initFacts(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {

    }

    public void initFacts(UserPayAsyncTaskContext userPayAsyncTaskContext, ProcessContext<UserPayContext> processContext) {

    }

    public void initFacts(UserPayChannelRouterContext userPayChannelRouterContext, ProcessContext<UserPayContext> processContext) {

    }

    @Override
    public ProcessResult process(UserPayContext userPayContext) {
        if (userPayContext instanceof UserPayApplyContext) {
            return process((UserPayApplyContext) userPayContext);
        }

        if (userPayContext instanceof UserPayAsyncTaskContext) {
            return process((UserPayAsyncTaskContext) userPayContext);
        }

        if (userPayContext instanceof UserPayChannelRouterContext) {
            return process((UserPayChannelRouterContext) userPayContext);
        }

        return createErrorProcessResult(ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }

    /**
     * 代收申请
     */
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {
        return null;
    }

    /**
     * 代收异步流程
     */
    public ProcessResult process(UserPayAsyncTaskContext userPayAsyncTaskContext) {
        return null;
    }

    /**
     * 代收渠道路由流程v2
     * 目前使用于资金方扣款增加还款渠道策略，http://jira.caijj.net/browse/REQ-27155
     * @param userPayChannelRouterContext
     * @return
     */
    public ProcessResult process(UserPayChannelRouterContext userPayChannelRouterContext) {
        return null;
    }

    @Override
    public void refreshFacts(ProcessContext<UserPayContext> processContext) {
        UserPayContext userPayContext = processContext.getRequestParam();
        if (userPayContext instanceof UserPayApplyContext) {
            refreshFacts((UserPayApplyContext) userPayContext, processContext);
            return;
        }
        if (userPayContext instanceof UserPayAsyncTaskContext) {
            refreshFacts((UserPayAsyncTaskContext) userPayContext, processContext);
            return;
        }
        if (userPayContext instanceof UserPayChannelRouterContext) {
            refreshFacts((UserPayChannelRouterContext) userPayContext, processContext);
            return;
        }

        throw new CjjServerException(ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getCode(), ErrorRspCodeEnum.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }

    public void refreshFacts(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {

    }

    public void refreshFacts(UserPayAsyncTaskContext userPayAsyncTaskContext, ProcessContext<UserPayContext> processContext) {

    }

    public void refreshFacts(UserPayChannelRouterContext userPayChannelRouterContext, ProcessContext<UserPayContext> processContext) {

    }

}