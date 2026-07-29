package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.config.LendEngineConfig;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

@Slf4j
@Service
public class FundRouterV3Service extends BizFlowLendService {

    public static final String SEAMLESS_LEND_ROUTER_KEY = "SEAMLESS_LEND_ROUTE_V3";

    @Autowired
    DecisionClientService decisionClientService;
    @Autowired
    LendengineFunctions lendengineFunctions;

    @Override
    public String getBizNodeName() {
        return "决策树";
    }

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_SORT_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 lendRouteContextV3) {
        invokeRouter(processContext);
        return createSuccessProcessResult();
    }

    private void invokeRouter(ProcessContext<LendRouteContextV3> processContext) {
        String result = Optional.ofNullable(router(processContext)).map(DecisionRouteResp::getRouteResult).orElse(LendRouteV3Constants.EMPTY);
        switch (result) {
            case LendRouteV3Constants.EMPTY:
            case LendRouteV3Constants.END:
            case LendRouteV3Constants.BLOCKED:
                mockYiDunResultReject(processContext);
                return;
            default:
        }
        mockYiDunResultAccept(processContext);
        mockYiDunResult(processContext, result);
    }

    private DecisionRouteResp router(ProcessContext<LendRouteContextV3> processContext) {
        DecisionRouteResp decisionRouteResp = null;
        try {
            decisionRouteResp = decisionClientService.doRouteWithPathInfo(DecisionRouteReq.builder()
                    .routeKey(Optional.ofNullable(configs.getLendEngineConfig()).map(LendEngineConfig::getV3RouterStrategyKeyValue).orElse(SEAMLESS_LEND_ROUTER_KEY))
                    .facts(processContext.getFacts())
                    .notMatchList(new ArrayList<>())
                    .build());
        } catch (Exception e) {
            log.warn("调用router异常", e);
        }
        return decisionRouteResp;
    }

    private void mockYiDunResultReject(ProcessContext<LendRouteContextV3> processContext) {
        // mock yiDun result for compatible the router model
        processContext.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_REJECT);
    }

    private void mockYiDunResultAccept(ProcessContext<LendRouteContextV3> processContext) {
        processContext.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT);
    }

    private void mockYiDunResult(ProcessContext<LendRouteContextV3> processContext, String result) {
        processContext.getFacts().put(LendRouteV3Constants.YI_DUN_ROUTE_RESULT, result);
    }


}
