package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FundStInputV3Service extends BizFlowLendService {

    @Autowired
    LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @Override
    public String getBizNodeName() {
        return "策略输入项节点";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, Object> inputs = lendRouteInputKeyV3Service.getRouteInputKeys(context, lendRouteInputKeyV3Service.getStrategyInput());
        if (MapUtils.isNotEmpty(inputs)) {
            processContext.getFacts().putAll(inputs);
        }
        LendRouteV3Utils.assembleLeReqFacts(context.getLendRouteBoV3().getLeReqFacts(), processContext.getFacts());
        // 构建 HEngine 排序策略的灰度
        processContext.getFacts().put(LendRouteInputKeyV3Service.InputKey.HENGINE_ROUTER_GRAY, true);
        return createSuccessProcessResult();
    }
}
