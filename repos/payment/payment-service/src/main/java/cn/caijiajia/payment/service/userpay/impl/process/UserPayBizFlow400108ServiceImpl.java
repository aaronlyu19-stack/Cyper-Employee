package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;

/**
 * 渠道代收结果查询前置处理
 *
 * @date 2021-08-31 11:18
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400108)
public class UserPayBizFlow400108ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {

        return createSuccessProcessResult();
    }

}
