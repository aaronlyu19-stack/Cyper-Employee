package cn.caijiajia.channelcore.web.interceptor;

import java.util.Date;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.HandlerInterceptor;

import com.alibaba.fastjson.JSON;

import brave.propagation.TraceContext;
import cn.caijiajia.channelcore.buffer.core.BufferPool;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.DaoException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.system.SyHttpinInvokDetailLogBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;

public class HttpInInvokDetailLogInterceptor implements HandlerInterceptor{
	protected final Logger log = LoggerFactory.getLogger(getClass());
	
	private final BufferPool bufferPool; ///缓存对象
	
	private final ConfigsUtil configsUtil; //系统开关
	
	private static final String CONTEXTCOSTTIME = "http-contxt-cost_time";
	
	public HttpInInvokDetailLogInterceptor(BufferPool bufferPool,ConfigsUtil configsUtil) {
		this.bufferPool = bufferPool;
		this.configsUtil = configsUtil;
	}
	
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		request.setAttribute(CONTEXTCOSTTIME, System.currentTimeMillis());
		return true;
	}
	
	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
			throws Exception {
		Long costTime = (Long)request.getAttribute(CONTEXTCOSTTIME);
		SyHttpinInvokDetailLogBo httpinvokDetail = new SyHttpinInvokDetailLogBo();
		httpinvokDetail.setCreatedAt(new Date(costTime));
		httpinvokDetail.setUpdatedAt(httpinvokDetail.getCreatedAt());
		Long cost = System.currentTimeMillis() - costTime ;
		httpinvokDetail.setInvokCost(cost.intValue());
		try {
			TraceContext traceContextObj = (TraceContext)request.getAttribute(TraceContext.class.getName());
			if ( traceContextObj != null ) {
			   httpinvokDetail.setTraceId(StringUtils.defaultIfBlank(traceContextObj.traceIdString(), ""));	
			}
		} catch (Exception e) {
			log.warn("基础架构 TraceContext 获取不到值",e);
		}
		httpinvokDetail.setRemoteAddr(ParameterThreadLocal.getRemoteAddr());
		httpinvokDetail.setChannel(ParameterThreadLocal.getRequestChannel());
		httpinvokDetail.setUserAgent(StringUtils.mid(StringUtils.defaultIfBlank(request.getHeader(HttpHeaders.USER_AGENT), ""), 0, 250));
		httpinvokDetail.setLabelHdExcep("S0000");
		Object execuIsExcep = request.getAttribute(RestFulHandlerConstantInfo.HANDLER_REQUEST_EXECUTE_ISEXCEPTION);
		Object routeKey = request.getAttribute(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY);
		Object handlerObjeDesc = request.getAttribute(RestFulHandlerConstantInfo.HANDLER_REQUESTOBJECT_DESC);
		Object handlerExecuteResult = request.getAttribute(RestFulHandlerConstantInfo.HANDLER_REQUEST_EXECUTE_RESULT);
		Object handlerTraceUser = request.getAttribute(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER);
		Object handlerExecuteLabel = request.getAttribute(RestFulHandlerConstantInfo.HANDLER_REQUEST_EXECUTE_LABEL);
		try {
			if (routeKey != null) httpinvokDetail.setRequri((String)routeKey);
			if (handlerObjeDesc != null) httpinvokDetail.setRequrides((String)handlerObjeDesc);
			if (handlerTraceUser != null) httpinvokDetail.setTraceUser((String)handlerTraceUser);//20220314添加
			if (handlerExecuteLabel != null) httpinvokDetail.setExepLabel((String)handlerExecuteLabel);//20220314添加
			if (execuIsExcep != null && !(execuIsExcep instanceof TerminationException)) {
				String labelHdExcep = (execuIsExcep instanceof BizException || execuIsExcep instanceof ServiceException
						|| execuIsExcep instanceof DaoException)?"F0100":"F0200";
				httpinvokDetail.setLabelHdExcep(labelHdExcep);
				if (handlerExecuteResult != null) {
					httpinvokDetail.setRespbody((handlerExecuteResult instanceof String)?(String)handlerExecuteResult:JSON.toJSONString(handlerExecuteResult));
				}
				/////// 提前异常 code 和 msg参数 20220314添加
				if (execuIsExcep instanceof ServiceException) {
					ServiceException serviceExce = (ServiceException)execuIsExcep;
					httpinvokDetail.setExcepCode(serviceExce.getErrorCode());
					httpinvokDetail.setExcepMsg(serviceExce.getErrorMessage());
				} else if (execuIsExcep instanceof BizException) {
					BizException serviceExce = (BizException)execuIsExcep;
					httpinvokDetail.setExcepCode(serviceExce.getErrorCode());
					httpinvokDetail.setExcepMsg(serviceExce.getErrorMessage());
				} else if (execuIsExcep instanceof DaoException) {
					DaoException serviceExce = (DaoException)execuIsExcep;
					httpinvokDetail.setExcepCode(serviceExce.getErrorCode());
					httpinvokDetail.setExcepMsg(serviceExce.getErrorMessage());
				}
			} 
			/////开关标记 true（关闭）直接返回
			if (configsUtil != null && configsUtil.getChannelcoreOnoffMap() != null 
					&& configsUtil.getChannelcoreOnoffMap().get("channelTwinsBufferPoolOff") != null
					&& configsUtil.getChannelcoreOnoffMap().get("channelTwinsBufferPoolOff").equals("true")) {
			   return ;
			}
			bufferPool.submit(httpinvokDetail);
		} catch (Exception e) {
			log.warn("提交缓存队列异常" , e);
		}
	}
}
