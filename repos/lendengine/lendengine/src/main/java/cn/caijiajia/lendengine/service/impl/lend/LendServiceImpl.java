package cn.caijiajia.lendengine.service.impl.lend;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.base.LeThreadLocal;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.service.impl.lend.resolver.LendResolverFactory;
import cn.caijiajia.lendengine.service.lend.ILendService;
import cn.caijiajia.lendengine.service.lend.bo.*;
import cn.caijiajia.lendengine.service.lend.resolver.ILendResolver;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.MonitorExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 18:28
 * @Description:
 */
@Slf4j
@Service
public class LendServiceImpl implements ILendService {

    @Autowired
    private LendResolverFactory resolverFactory;

    @Override
    public UserLendData getUserLendData(UserLendDataInput input) {
        ILendResolver resolver = resolverFactory.getResolver(input.getBizType(), null);
        return resolver.getUserLendData(input);
    }

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_SELECT_LEND_CARD, contextSourceType = ContextSourceType.METHOD_PARAM)
    public UserCardData getUserCardData(@FlowNodeBizData(type = ContextBizDataType.PROXY) UserCardDataInput input) {
        ILendResolver resolver = resolverFactory.getResolver(input.getBizType(), null);
        return resolver.getUserCardData(input);
    }

    @Override
    public LendApplyResult submitLendApply(LendApplyInput input) {
        try {
            try {
                Args.notNull(input, "input");
                Args.notNull(input.getBizType(), "input.bizType");
            } catch (CjjClientException e) {
                throw MonitorExceptionUtil.newClientException(e.getCode(), e.getMessage(), BlockedSenceConstants.LOAN_STEP_THREE_LEND_DATA_ERR);
            }

            ILendResolver resolver = resolverFactory.getResolver(input.getBizType(), input.getLendType());
            LeThreadLocal.setStageValidate(true);
            return resolver.submitLendApply(input);
        } finally {
            LeThreadLocal.removeStageValidate();
        }
    }
}
