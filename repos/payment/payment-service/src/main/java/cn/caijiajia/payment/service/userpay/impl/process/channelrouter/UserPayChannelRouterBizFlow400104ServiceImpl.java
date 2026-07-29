package cn.caijiajia.payment.service.userpay.impl.process.channelrouter;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayChannelRouterContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;

/**
 * 构建流程出参
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USERPAY_CHANNELROUTER_PROCESS_NODE_400104)
public class UserPayChannelRouterBizFlow400104ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public ProcessResult process(UserPayChannelRouterContext userPayChannelRouterContext) {
        return createSuccessProcessResult();
    }

}
