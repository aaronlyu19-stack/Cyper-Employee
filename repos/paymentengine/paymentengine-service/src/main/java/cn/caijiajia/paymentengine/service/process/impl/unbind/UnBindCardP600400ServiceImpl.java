package cn.caijiajia.paymentengine.service.process.impl.unbind;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;

/**
 * 条件处理前置
 *
 * @author: wuqingwu
 * @create: 2024/12/21 11:11
 */
@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600400)
public class UnBindCardP600400ServiceImpl extends AbstractBizFlowServiceImpl {

    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600400;
    }

    /**
     * 条件处理
     * @param processContext 上下文
     */
    @Override
    public void initFacts(ProcessContext<Context> processContext) {
        UnBindCardContext unBindCardContext = (UnBindCardContext) processContext.getRequestParam();
        UnBindCardBo unBindCardBo = unBindCardContext.getUnBindCardBo();
        if(unBindCardBo.getTransStatus().isCompleteStatus()){
            processContext.getFacts().put(CommonConst.UN_BIND_CARD_STATUS,unBindCardBo.getTransStatus().name());
            return;
        }
        processContext.getFacts().put(CommonConst.UN_BIND_CARD_STATUS, TransStatus.INIT.name());
    }

    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        return createSuccessProcessResult();
    }
}
