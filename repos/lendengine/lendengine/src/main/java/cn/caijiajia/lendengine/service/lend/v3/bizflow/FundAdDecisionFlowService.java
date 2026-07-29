package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.LendConcurrentService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@Service
public class FundAdDecisionFlowService extends BizFlowLendService {

    @Autowired
    private DecisionClientService decisionClientService;

    @Autowired
    private LendConcurrentService lendConcurrentService;

    @Autowired
    @Qualifier("asyncEventThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public String getBizNodeName() {
        return "准入decisionflow节点";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Object preAdmissionList = processContext.getFacts().get(BizFlowConstants.FACTS_ADMISSION_LIST);
        if (preAdmissionList == null) {
            return createSuccessProcessResult();
        }

        List<Map<String, Object>> admissionList = (List<Map<String, Object>>) preAdmissionList;

        // 并行过准入
        Map<String, Function<Map<String, String>, ?>> functions = Maps.newHashMap();
        admissionList.stream().forEach(map -> {
            functions.put(map.get(BizFlowConstants.FACTS_ASSET_ID).toString(),
                    t -> fundAccess(map.get(BizFlowConstants.FACTS_ASSET_ID).toString(),
                            map.get(BizFlowConstants.FACTS_DECISION_ROUTE_KEY).toString(),
                            processContext.getFacts()));
        });

        List<String> fundAccessPassAssetIds = new ArrayList<>();
        Map<String, Object> resultMap = lendConcurrentService.executeTask(null, functions, threadPoolTaskExecutor);
        Optional.ofNullable(resultMap).ifPresent(result -> {
            result.forEach((key, value) -> {
                if (value != null) {
                    fundAccessPassAssetIds.add(key);
                }
            });
        });

        if (ObjectUtils.isEmpty(fundAccessPassAssetIds)) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_AD_V3, ErrorRspCode.ADMISSION_RESULT_EMPTY.getMsg(), context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.ADMISSION_RESULT_EMPTY);
        }
        context.getFundInfoV3().setProcessAfterAdmission(fundAccessPassAssetIds);

        return createSuccessProcessResult();
    }


    public Map<String, String> fundAccess(String assetId, String routeKey, Map<String, Object> facts) {
        // 执行路由
        String routeResult = null;
        DecisionRouteResp decisionRouteResp = decisionClientService.doRouteWithPathInfo(DecisionRouteReq.builder()
                .routeKey(routeKey)
                .facts(facts)
                .notMatchList(new ArrayList<>())
                .build());
        if (decisionRouteResp != null) {
            routeResult = decisionRouteResp.getRouteResult();
        }

        return ImmutableMap.<String, String>builder()
                .put(assetId, ("END".equals(routeResult) || StringUtils.isBlank(routeResult) || "F".equals(routeResult)) ? null : routeResult)
                .build();
    }

}
