package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.LinkedList;

/**
 * 构建渠道业务流输出
 * 1.可用渠道列表刷新到上下文
 *
 * @date 2021-09-01 10:39
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400113)
public class UserPayBizFlow400113ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {

        refreshUserPayApplyContext(userPayApplyContext);

        return createSuccessProcessResult();
    }

    private void refreshUserPayApplyContext(UserPayApplyContext userPayApplyContext) {

        // 可轮询渠道列表
        userPayApplyContext.setLoopChannelLinkedListFullParam(buildLoopChannelLinkedList(userPayApplyContext));
    }

    /**
     * 可轮询列表
     *
     * @param userPayApplyContext
     * @return
     */
    private LinkedList<ThirdPartyChannel> buildLoopChannelLinkedList(UserPayApplyContext userPayApplyContext) {
        PayRouterResultBo payRouterResult = userPayApplyContext.getPayRouterResultFullParam();

        if (CollectionUtils.isEmpty(payRouterResult.getAvailableChannelList())) {
            payRouterResult.setAvailableChannelList(Lists.newArrayList());
        }
        LinkedList<ThirdPartyChannel> loopChannelLinkedList = Lists.newLinkedList(payRouterResult.getAvailableChannelList());

        return loopChannelLinkedList;
    }
}
