package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public abstract class BizFlowLendService extends BaseBizFlowProcess<LendRouteContextV3> implements IBizFlowLendService<LendRouteContextV3> {

    @Autowired
    protected Configs configs;
    Logger logger = LoggerFactory.getLogger(BizFlowLendService.class);
    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        long start = System.currentTimeMillis();
        try {
            beforeProcess(processContext, context);
            ProcessResult result = flowTraceProxyUtil.getBean(this.getClass()).doProcessAction(processContext, context);
            afterProcess(processContext, context);
            return result;
        } catch (Exception e) {
            logger.warn("路由工作流程出错节点:" + getBizNodeName(), e);
            exceptionProcess(processContext, context, e);
            return createErrorProcessResult(e.getMessage());
        } finally {
            String spendTime = (System.currentTimeMillis() - start) + "ms";
            logger.info("{}-{}消耗:{}", MDC.get(LFConstants.TRACE_ID), getName(), spendTime);
            context.getInvokeSeq().put(getName() + "-" + System.currentTimeMillis(), spendTime);
        }
    }

    @Override
    public String getName() {
        return getBizNodeName();
    }

    public void afterProcess(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        String className = this.getClass().getSimpleName();
        switch (className) {
            case "PreFundStV3Service":
            case "PreFundStPollV3Service":
                setStExecutorWay(processContext, context);
                processContext.getFacts().put(LendRouteV3Constants.YI_DUN_ST_PROCESS_START_TIME, System.currentTimeMillis());
                break;
            case "PreFundAdV3Service":
                processContext.getFacts().put(LendRouteV3Constants.YI_DUN_AD_PROCESS_START_TIME, System.currentTimeMillis());
                break;
            default:
                break;

        }
    }

    /**
     * 异常后处理
     *
     * @param processContext
     * @param context
     * @param e
     */
    public void exceptionProcess(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context, Exception e) {
        // 如果是策略子流程抛出的异常，需要做重资产策略无结果标识
        String className = this.getClass().getSimpleName();
        // 遍历主流程节点中的所有子节点，获取流程key，如果是策略子流程，就做重资产路由策略无结果标识
        switch (className) {
            case "PreFundStV3Service":
            case "PreFundStPollV3Service":
            case "FundStWrapperV3Service":
            case "FundRouterV3Service":
                processContext.addFact(LendRouteV3Constants.HEAVY_ROUTE_STAGE_RESULT_EMPTY, Boolean.TRUE);
                break;
            default:
                break;
        }
    }

    public void beforeProcess(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        String className = this.getClass().getSimpleName();
        long start;
        switch (className) {
            case "FundAdWrapperV3Service":
                start = Long.parseLong(String.valueOf(processContext.getFacts().get(LendRouteV3Constants.YI_DUN_AD_PROCESS_START_TIME)));
                long preInputCost = LendRouteV3Utils.getPreInputCost(processContext.getFacts(), LendRouteV3Constants.GET_INPUT_TIME_COST);
                context.getInvokeSeq().put("预加载输入项(bizFLow)" + "-" + System.currentTimeMillis(), preInputCost + "ms");
                context.getInvokeSeq().put("蚁盾准入(bizFLow)" + "-" + System.currentTimeMillis(), (System.currentTimeMillis() - start - preInputCost) + "ms");
                break;
            case "PostSparkingV3Service":
                if (StringUtils.equals(MapUtils.getString(processContext.getFacts(), LendRouteV3Constants.ST_PROCESS_STRATEGY_WAY), LendRouteV3Constants.ST_PROCESS_STRATEGY_WAY_YI_DUN)) {
                    start = Long.parseLong(String.valueOf(processContext.getFacts().get(LendRouteV3Constants.YI_DUN_ST_PROCESS_START_TIME)));
                    context.getInvokeSeq().put("AI_SPARKING(bizFLow)" + "-" + System.currentTimeMillis(), (System.currentTimeMillis() - start) + "ms");
                }
                break;
            default:
        }
    }


    protected void setStExecutorWay(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        String way = Optional.ofNullable(processContext.getFacts())
                .map(m -> String.valueOf(m.get(LendRouteInputKeyV3Service.InputKey.AI_ROUTE_WAY))).orElse(LendRouteV3Constants.ROUTER_WAY_RO);
        if (LendRouteV3Constants.ROUTER_WAY_AI.equals(way)) {
            processContext.getFacts().put(LendRouteV3Constants.ST_PROCESS_STRATEGY_WAY, LendRouteV3Constants.ST_PROCESS_STRATEGY_WAY_YI_DUN);
        } else {
            processContext.getFacts().put(LendRouteV3Constants.ST_PROCESS_STRATEGY_WAY, LendRouteV3Constants.ST_PROCESS_STRATEGY_WAY_ROUTER);
            processContext.getFacts().put(LendengineConstants.DECISIONFLOW_BIZSERIAL, context.getLendRouteBoV3().getBizSerial());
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

	/**
	 * 打印兜底资方监控日志
	 *
	 * @param type 流程类型
	 * @param context 资金路由上下文
	 * @return 资金包列表
	 */
	protected void logWarnDefaultAsset(String type, LendRouteContextV3 context) {
		LogMonitorUtil.log(LendRouteV3Constants.LOG_MONITOR_DEFAULT_ASSET_BIZ_KEY, () -> {
			Map<String, Object> jsonMap = new HashMap<>();
			jsonMap.put("bizType", context.getLendRouteBoV3().getBizType());
			jsonMap.put("desc", ErrorRspCode.STRATEGY_RESULT_DEFAULT_ASSET);
			jsonMap.put("type", type);
			jsonMap.put("times", 1);
			jsonMap.put("uid", context.getLendRouteBoV3().getUid());
			return jsonMap;
		});
	}

}