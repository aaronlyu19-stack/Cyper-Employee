package cn.caijiajia.lendengine.service.lend.light.v2.p050sort;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Function;


/**
 * 轻资产排序策略前置处理节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:10 上午
 */
@Service
public class LightSortPreProcessService extends AbstractBizFlowLendService {

    @Autowired
    LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @Override
    public String getBizNodeName() {
        return "轻资产排序策略前置处理节点";
    }

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_SORT_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LightLendRouteContext context) {
        // 获取排序策略输入项获取方式集合
        Map<String, Function<LightLendRouteContext, Object>> inputFunctionMap = lendRouteInputKeyV3Service.getLightSortInputMapWithDynamicFeatures(processContext);

        // 获取排序策略输入项值信息
        Map<String, Object> inputs = lendRouteInputKeyV3Service.getLightRouteInputKeys(context, inputFunctionMap);

        // 放入排序策略输入项
        if (MapUtils.isNotEmpty(inputs)) {
            processContext.getFacts().putAll(inputs);
        }
        return createSuccessProcessResult();
    }

}
