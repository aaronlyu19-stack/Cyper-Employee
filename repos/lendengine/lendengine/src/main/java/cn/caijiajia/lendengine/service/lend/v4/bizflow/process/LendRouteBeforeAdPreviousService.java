package cn.caijiajia.lendengine.service.lend.v4.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.LendNodeName;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 准入前筛策略预处理
 *
 * @author 付晓飞
 * @date 2023/7/12 2:48 下午
 */
@Service
public class LendRouteBeforeAdPreviousService extends BizFlowLendService {
    @Override
    public String getBizNodeName() {
        return "准入前筛策略预处理";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 lendRouteContextV3) {
        KafkaTrackUtil.startNode(lendRouteContextV3.getLendRouteBoV3().getCostTrackBizId(), LendNodeName.DO_ACCESS_NODE);
        Map<String, Object> map = LendRouteInputKeyV3Service.defaultFacts(lendRouteContextV3);
        processContext.addFacts(map);
        return createSuccessProcessResult();
    }
}
