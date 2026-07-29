package cn.caijiajia.lendengine.lendfront.service.bizflow.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.IBizFlowService;
import cn.caijiajia.lendengine.lendfront.util.LFExceptionUtils;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 借款第一步抽象类
 *
 * @author caochen
 */
public abstract class AbstractLendRouteBizFlowService extends BaseBizFlowProcess<LendRouteContext>
		implements IBizFlowService<LendRouteContext> {

	Logger logger = LoggerFactory.getLogger(AbstractLendRouteBizFlowService.class);

	/**
	 * 返回节点名称
	 *
	 * @return
	 */
	public abstract String getBizNodeName();

	/**
	 * 核心处理逻辑
	 *
	 * @param processContext
	 * @param lendContext
	 * @return
	 */
	@Override
	public ProcessResult doProcess(ProcessContext<LendRouteContext> processContext, LendRouteContext lendContext) {
		try {
			long start = System.currentTimeMillis();
			//初始化非业务变量
			initFacts(processContext);
			//初始化业务变量
			initContext(lendContext);
			//预处理
			preProcess(lendContext);
			//业务处理节点
			ProcessResult successResult = process(processContext, lendContext);
			//后处理注意吃掉 不要影响结果
			postProcess(lendContext);
			logger.info(MDC.get(LFConstants.TRACE_ID) + "-" + getBizNodeName() + "消耗:" + (System.currentTimeMillis() - start) + "ms");
			return successResult;
		} catch (Exception e) {
			logger.warn("路由工作流程出错节点:" + getBizNodeName(), e);
			return createErrorProcessResult(e.getMessage());
		}
	}


	/**
	 * 工作流返回节点名称
	 *
	 * @return
	 */
	@Override
	public String getName() {
		return getBizNodeName();
	}

	@Override
	public void initFacts(ProcessContext<LendRouteContext> processContext) {

	}

	@Override
	public void initContext(LendRouteContext context) {

	}

	@Override
	public void preProcess(LendRouteContext context) {

	}

	@Override
	public void postProcess(LendRouteContext context) {

	}

	/**
	 * 异常跳出
	 *
	 * @param context
	 * @param errorRspCode
	 */
	protected void throwErrorException(LendRouteContext context, ErrorRspCode errorRspCode) {
		throwErrorException(context, errorRspCode.getCode(), errorRspCode.getMsg());
	}


	protected void throwErrorException(LendRouteContext context, int code, String message) {
		LendRouteV2Resp lendRouteV2Resp;
		if (ObjectUtils.isEmpty(context.getLendRouteResp())) {
			lendRouteV2Resp = new LendRouteV2Resp();
			context.setLendRouteResp(lendRouteV2Resp);
		}
		context.getLendRouteResp().setRespCode(code);
		context.getLendRouteResp().setRespMsg(message);
		context.getLendRouteResp().setStageList(null);
		context.getLendRouteResp().setRepayTypList(null);
		throw LFExceptionUtils.newClientException(code, message);
	}

	/**
	 * 日志监控告警
	 */
	protected <T> void logWarn(String warnKey, Supplier<T> supplier) {
		try {
			MetricsLogger.logJson(warnKey, supplier.get());
		} catch (Exception e) {
			logger.warn("日志监控异常!", e);
		}
	}

}
