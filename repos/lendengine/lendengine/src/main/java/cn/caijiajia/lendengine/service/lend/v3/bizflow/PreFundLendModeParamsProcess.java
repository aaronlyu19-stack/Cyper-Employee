package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LendNodeName;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.lendengine.service.lend.v3.bizflow
 * @BelongsProject: lendengine-boot
 * @Description：调用资方打标策略参数组装
 * @date 3/10/23 10:53 AM
 * @Version 1.0
 */
@Service
@Slf4j
public class PreFundLendModeParamsProcess extends BizFlowLendService {

    @Override
    public String getBizNodeName() {
        return "资方打标策略参数组装节点";
    }

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_DO_LOAN_MARK_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 lendRouteContextV3) {
        processContext.getFacts().put(BizFlowConstants.FACTS_BUSINESS_MODEL, lendRouteContextV3.getLendRouteV3Resp().getBusinessModel());
        processContext.getFacts().put(BizFlowConstants.FACTS_UID, lendRouteContextV3.getLendRouteBoV3().getUid());
        processContext.getFacts().put(BizFlowConstants.FACTS_LEND_ROUTE_PROCESS_HIT_LIST, lendRouteContextV3.getFundInfoV3().getProcessHitList());
        KafkaTrackUtil.startNode(lendRouteContextV3.getLendRouteBoV3().getCostTrackBizId(), LendNodeName.DO_MARKING_NODE);
        return createSuccessProcessResult();
    }
}
