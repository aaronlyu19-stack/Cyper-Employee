package cn.caijiajia.lendengine.service.lend.light.v2.p060vt;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 轻资产排序策略前置处理节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:10 上午
 */
@Service
public class LightVtPreProcessService extends AbstractBizFlowLendService {

    @Autowired
    LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @Override
    public String getBizNodeName() {
        return "轻资产对客话术策略前置处理节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        // 构建输入项
        Map<String, Object> inputs = lendRouteInputKeyV3Service.getLightRouteInputKeys(context, lendRouteInputKeyV3Service.getLightRouteVtInput());
        if (MapUtils.isNotEmpty(inputs)) {
            processContext.getFacts().putAll(inputs);
        }
        return createSuccessProcessResult();
    }
}
