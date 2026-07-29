package cn.caijiajia.paymentengine.service.process.impl.card;

/**
 * @description: 渠道确认绑卡
 * @author: wuqingwu
 * @create: 2021/12/06 14:10
 */

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.service.card.ICommonChannelBindCardService;
import cn.caijiajia.paymentengine.service.flowtrace.FlowTraceProxy;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P220010)
public class CommonBindCardP220010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private FlowTraceProxy flowTraceProxy;
    @Autowired
    private ICommonChannelBindCardService commonChannelBindCardService;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P220010;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        //埋点
        flowTraceProxy.confirmBindCardNode(bindCardConfirmContext);
        BindCardConfirmBo bindCardConfirmBo = bindCardConfirmContext.getBindCardConfirmBo();
        try {
            commonChannelBindCardService.confirmBindCard(bindCardConfirmBo);
        } catch (CjjServerException e){
            bindCardConfirmContext.setHbCode(e.getCode());
            throw e;
        }
        return createSuccessProcessResult();
    }
}
