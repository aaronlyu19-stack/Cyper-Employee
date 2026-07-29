package cn.caijiajia.lendengine.service.prelend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

public abstract class BizFlowPreLendService extends BaseBizFlowProcess<PreLoanProcessContext> {

    @Autowired
    protected Configs configs;
    Logger logger = LoggerFactory.getLogger(BizFlowPreLendService.class);

    @Override
    protected ProcessResult doProcess(ProcessContext<PreLoanProcessContext> processContext, PreLoanProcessContext context) {
        long start = System.currentTimeMillis();
        try {
            return dealProcess(processContext);
        } catch (Exception e) {
            logger.warn("预借款放款工作流程出错节点:" + getName(), e);
            exceptionProcess(processContext, context, e);
            return createErrorProcessResult(e.getMessage());
        } finally {
            String spendTime = (System.currentTimeMillis() - start) + "ms";
            logger.info("{}-{}消耗:{}", MDC.get(LFConstants.TRACE_ID), getName(), spendTime);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    public ProcessResult dealProcess(ProcessContext<PreLoanProcessContext> processContext) {
        return null;
    }

    /**
     * 异常后处理
     *
     * @param processContext
     * @param context
     * @param e
     */
    public void exceptionProcess(ProcessContext<PreLoanProcessContext> processContext, PreLoanProcessContext context, Exception e) {
        // 如果是策略子流程抛出的异常，需要做重资产策略无结果标识
        String className = this.getClass().getSimpleName();
        // 遍历主流程节点中的所有子节点，获取流程key，如果是策略子流程，就做重资产路由策略无结果标识
        switch (className) {
            case "FundRouterV3Service":
                processContext.addFact(LendRouteV3Constants.HEAVY_ROUTE_STAGE_RESULT_EMPTY, Boolean.TRUE);
                break;
            default:
                break;
        }
    }

    protected void logWarn(String type, String desc, LendRouteContextV3 context) {
        LogMonitorUtil.log(LendRouteV3Constants.LOG_V3_WARN_V3_BIZ_KEY, () -> {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("bizType", context.getLendRouteBoV3().getBizType());
            jsonMap.put("desc", desc);
            jsonMap.put("type", type);
            jsonMap.put("times", 1);
            jsonMap.put("uid", context.getLendRouteBoV3().getUid());
            return jsonMap;
        });
    }

    public boolean isAsyProcess(ProcessContext<PreLoanProcessContext> processContext) {
        return processContext.getRequestParam().getPreLendExecutionReq().isAsyProcessFlag();
    }


}