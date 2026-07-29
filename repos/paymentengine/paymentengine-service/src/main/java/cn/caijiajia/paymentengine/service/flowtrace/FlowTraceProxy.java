package cn.caijiajia.paymentengine.service.flowtrace;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.paymentengine.common.constant.PaymentengineConstant;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.domain.context.Context;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @description: 动态视图埋点代理类
 * @author: wuqingwu
 * @create: 2023/03/22 15:53
 */
@Service
public class FlowTraceProxy {

    /**
     * 发送协议支付动码
     */
    @FlowNode(nodeId = PaymentengineConstant.PAYMENTENGINE_FLOWTRANCE_CHANNEL_TRY_BIND_CARD_NODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void tryBindCardNode(@FlowNodeBizData(type = ContextBizDataType.PROXY) BindCardApplyContext context) {
        Map<String,String> bizData = Maps.newHashMap();
        bizData.put("sceneCode",context.getBindCardApplyBo().getSceneCode().name());
        FlowTraceContextThreadLocal.addBizData(bizData);
    }
    /**
     * 验证协议支付动码
     */
    @FlowNode(nodeId = PaymentengineConstant.PAYMENTENGINE_FLOWTRANCE_CHANNEL_CONFIRM_BIND_CARD_NODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void confirmBindCardNode(@FlowNodeBizData(type = ContextBizDataType.PROXY) Context context) {
        //  why this method is empty
    }
    /**
     * 执行协议签约主体策略
     */
    @FlowNode(nodeId = PaymentengineConstant.PAYMENTENGINE_FLOWTRANCE_CHANNEL_STRATEGY_NODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void channelStrategyNode(@FlowNodeBizData(type = ContextBizDataType.PROXY) BindCardApplyContext context) {
        Map<String,String> bizData = Maps.newHashMap();
        bizData.put("bizflowBizSerial",context.getBizControlSerial());
        FlowTraceContextThreadLocal.addBizData(bizData);
    }
}
