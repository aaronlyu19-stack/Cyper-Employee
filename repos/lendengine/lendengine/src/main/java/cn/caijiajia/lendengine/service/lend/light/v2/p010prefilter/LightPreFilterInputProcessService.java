package cn.caijiajia.lendengine.service.lend.light.v2.p010prefilter;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 前筛策略调用输入处理
 *
 * @author: 黄昊
 * @date: 2025/5/20 3:03 PM
 */
@Slf4j
@Service
public class LightPreFilterInputProcessService extends AbstractBizFlowLendService {

    @Autowired
    private LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @Override
    public String getBizNodeName() {
        return "前筛策略调用输入处理";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext,
                                         @FlowNodeBizData(type = ContextBizDataType.PROXY) LightLendRouteContext context) {

        // 通过 LendRouteInputKeyV3Service 获取前筛策略输入项(包含特征数据)
        Map<String, Object> inputs = lendRouteInputKeyV3Service.getLightRouteInputKeys(context, lendRouteInputKeyV3Service.getLightRoutePreFilterInput());
        // 将输入项放入 processContext.facts 供策略使用
        if (MapUtils.isNotEmpty(inputs)) {
            processContext.getFacts().putAll(inputs);
            log.info("前筛策略输入处理成功: 流水-{}, 输入项数量-{}",
                    context.getLendRouteReq().getBizSerial(), inputs.size());
        }

        return createSuccessProcessResult();
    }
}
