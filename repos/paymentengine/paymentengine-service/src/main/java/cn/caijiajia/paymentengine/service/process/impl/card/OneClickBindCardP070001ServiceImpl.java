package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/02/20 15:57
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070001)
public class OneClickBindCardP070001ServiceImpl extends AbstractBizFlowServiceImpl {

    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070001;
    }

    @Override
    public void initFacts(ProcessContext<Context> processContext) {
        Map<String, Object> facts = processContext.getFacts();
        OneClickBindCardApplyBo oneClickBindCardApplyBo = ((OneClickBindCardContext) processContext.getRequestParam()).getOneClickBindCardApplyBo();
        facts.put(CommonConst.TRANS_TYPE,oneClickBindCardApplyBo.getTransType().name());
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        return createSuccessProcessResult();
    }

}