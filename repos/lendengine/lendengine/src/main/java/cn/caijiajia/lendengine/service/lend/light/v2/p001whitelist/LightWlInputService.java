package cn.caijiajia.lendengine.service.lend.light.v2.p001whitelist;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 轻资产路由白名单输入项
 *
 * @author 付晓飞
 * @date 2022/10/10 10:11 上午
 */
@Service
public class LightWlInputService extends AbstractBizFlowLendService {

    @Autowired
    LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @Override
    public String getBizNodeName() {
        return "轻资产路由白名单输入项节点";
    }

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_WHITE_LIST_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LightLendRouteContext context) {
        FlowTraceContextThreadLocal.addBizData(LendEngineServiceMapConstant.BIZ_FLOW_BIZ_SERIAL, processContext.getBizSerial());
        processContext.getFacts().putAll(LendRouteInputKeyV3Service.defaultFactsLight(context));
        Map<String, Object> inputs = lendRouteInputKeyV3Service.getLightRouteInputKeys(context, lendRouteInputKeyV3Service.getLightRouteInput());
        if (MapUtils.isNotEmpty(inputs)) {
            processContext.getFacts().putAll(inputs);
        }
        return createSuccessProcessResult();
    }
}
