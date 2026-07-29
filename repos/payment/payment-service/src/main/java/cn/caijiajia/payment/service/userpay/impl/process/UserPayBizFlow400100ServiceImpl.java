package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;

/**
 * 渠道熔断
 * 后续可根据渠道交易积压量，成功率等指标进行熔断
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400100)
public class UserPayBizFlow400100ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {
        return createSuccessProcessResult();
    }

}
