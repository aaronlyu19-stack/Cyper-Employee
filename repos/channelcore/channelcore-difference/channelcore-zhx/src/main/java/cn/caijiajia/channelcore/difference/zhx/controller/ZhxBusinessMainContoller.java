package cn.caijiajia.channelcore.difference.zhx.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xiaoleilu.hutool.util.StrUtil;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.ZhxInDto;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.ZhxOutDto;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.configplus.ConfigPlus;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.filter.JopGroupFilterChain;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.rpc.HttpExceptionConvert;
import cn.caijiajia.channelcore.module.remoting.rpc.SuperRpcHandler;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.LoggerOutPutInfo;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;

@Controller
@RequestMapping(value = "/api_zhx")
public class ZhxBusinessMainContoller extends BaseController {

	protected final Logger logger = LoggerFactory.getLogger(getClass());
    
	@Autowired
    protected Map<String , RestFullHandlerService> restFulHandlerMap = new HashMap<String , RestFullHandlerService>();	
    @Autowired(required = false)
    protected Map<String, GroovyHttpConvertor> groovyHttpConvertors = new HashMap<>();
    @Autowired
    private JopGroupFilterChain jopGroupFilterChain;
    @Value("#{${system.groupling}}")
    private Map<String,String> systemGroup ;
    @Autowired
    private LoggerOutPutInfo loggerOutPutInfo;
    @Autowired
    private ConfigPlus configPlus;
	
	@RequestMapping(value = { "/{routeName}/{routeKey}", "/test/{routeName}/{routeKey}" }, method = { RequestMethod.GET,
			RequestMethod.POST })
	@ResponseBody
	public Response init(HttpServletRequest httpServletRequest, @PathVariable("routeName") String routeName,
			@PathVariable("routeKey") String routeKey, @RequestBody String jsonBody,
			@RequestHeader HttpHeaders headers) {
		HttpReqContextLocal.creation();
		HttpReqContextLocal.get().refreshRequestHeaders(headers);
		logger.info(">>>服务组:{} , 路由名:{} , 路由接口:{} , 报文原本大小:{}", "Null", routeName, routeKey,
				headers.getContentLength());
		JSONObject jsonObject = null;
		try {
			ZhxInDto request = JSON.parseObject(jsonBody, ZhxInDto.class);
            HttpReqContextLocal.get().refreshRequest(request);
			jsonObject = JSON.parseObject(jsonBody);
			String bizContent = jsonObject.getString("bizContent");
			if (StringUtils.isNotBlank(bizContent)) {
				jsonBody = bizContent;
			} else
				logger.info("收到请求实际报文大小:{}", jsonBody.getBytes().length);
		} catch (Exception e) {
			this.setContextArgum(null,routeName,routeKey,jsonBody);
			throw new BizException(String.valueOf(RespChannelCoreCode.STATUS_400.getCode()), "参数格式json不合法.", e);
		} finally {
			if (jsonObject == null || 
					StringUtils.isBlank(jsonObject.getString("bizContent"))) {
				ZhxInDto inDto = ZhxInDto.builder().bizContent(jsonBody).partner(routeName)
				.requestNo(UUID.randomUUID().toString())
				.requestTime(String.valueOf(System.currentTimeMillis()))
				.build() ;
				HttpReqContextLocal.get().refreshRequest(inDto);
			} ;
		}
		ParameterThreadLocal.setRequestChannel(routeName);
		ZhxInDto inDto = (ZhxInDto)HttpReqContextLocal.get().getRequest() ;
		Response response = this.handle (null ,routeName,routeKey,jsonBody);
		return ZhxOutDto.builder()
				.partner(inDto.getPartner())
				.responseNo(inDto.getRequestNo())
				.responseTime(String.valueOf(System.currentTimeMillis()))
				.bizContent(response).build();
	}

	@Override
	protected Response handle(String grouping, String routeName, String routeKey, String jsonBody) {
		if (StringUtils.isBlank(grouping)) {
			grouping = StringUtils.defaultIfBlank(systemGroup.get(ZhxSystemConstant.ROUTENAME_CODE_PREFIX), systemGroup.get("default"));
		}
		RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
		try {
			setContextArgum(grouping,routeName,routeKey,jsonBody);
			logger.info("寻找处理器 routeKey:{}"  , routeKey);
			String channelRpcVer = configPlus.getChannelcoreSystemRpcVerSwit().getString(StrUtil.format("{}_{}", routeName,routeKey));
			RestFullHandlerService handler = null;
			do {
				if (StringUtils.isNotBlank(channelRpcVer)) handler = 
						restFulHandlerMap.get(StrUtil.format("{}{}", routeKey,channelRpcVer));
				if (handler != null) break ;
				handler = restFulHandlerMap.get(routeKey);
			} while (false);
			
			if (null == handler) {
				logger.error("警告.没有找到这个服务 routeKey:{}",routeKey);
				throw new RuntimeException("非法的请求,此请求没有权限");
			} 
			RestFulHandler annotHandler = AnnotationUtils.getAnnotation(handler.getClass(), RestFulHandler.class);
			if (null == annotHandler) {
				logger.error("警告.使用不规范,要添加‘@RestFulHandler’:{}",routeKey);
				throw new RuntimeException("使用不规范,要添加‘@RestFulHandler’");
			}
			if(requestAttributes != null)requestAttributes.setAttribute(RestFulHandlerConstantInfo.HANDLER_REQUESTOBJECT_DESC, 
					annotHandler.describe(), 0);
			loggerOutPutInfo.outInfoLog(logger, " 接收 {} 渠道的 {} 报文:{} ", routeName,routeKey,
					StringUtils.defaultIfBlank(jsonBody.length()>5000?null:jsonBody, "<Content Too Long, Omitted in Log>"));
			String converKey = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r,
					RestFullHandlerService.CONVER_PREFIX,ZhxSystemConstant.ROUTENAME_CODE_PREFIX,routeKey) ;
			// 获取服务的装换器
			GroovyHttpConvertor groovyConvertor = null ;
			groovyConvertor = groovyHttpConvertors.get(converKey) ;
			if (null == groovyConvertor) {
				converKey = StrUtil.format(RestFullHandlerService.NamingScheme_p_r,
						RestFullHandlerService.CONVER_PREFIX,routeKey) ;
			}
			// 获取服务的装换器
			groovyConvertor = groovyHttpConvertors.get(converKey); 
			groovyConvertor = ( null == groovyConvertor) ? groovyHttpConvertors.get(RestFullHandlerService.DEAULT_CONVER)
					:groovyConvertor;
			// 处理转换器
			Request request = groovyConvertor.convertorToRequest(jsonBody);
			SuperRpcHandler<?,?> rpcService = (SuperRpcHandler<?,?>)handler;
			Assert.notNull(request, "convertor request must not be null");
			if (!request.getClass().getSimpleName()
					.equals(rpcService.getReqObjectType().getSimpleName()) && 
					!rpcService.getReqObjectType().isAssignableFrom(request.getClass())) { // 继承关系
				logger.info("转换器返回Request:{} 与服务处理器接收的{}不一致.",request.getClass().getSimpleName(),
						rpcService.getReqObjectType().getSimpleName());
				request = JSON.parseObject(jsonBody, rpcService.getReqObjectType()) ;
			}
			// 处理拦截器
	        request = jopGroupFilterChain.doFilter(grouping,request);
			HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_BIZ_CONTEXT,request);
			Response resp = rpcService   .remoting(request) ;
			         resp = groovyConvertor.convertToDto(resp) ;
			////成功赋值
			if (resp instanceof cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody) {
				cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody fuzhi = (cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody)resp;
				fuzhi.setReasonCode(StringUtils.defaultString(fuzhi.getReasonCode(), RespChannelCoreCode.SUCCESS.getCode()));
				fuzhi.setReasonMsg(StringUtils.defaultString(fuzhi.getReasonMsg(), RespChannelCoreCode.SUCCESS.getMsg()));
				fuzhi.setResult(StringUtils.defaultString(fuzhi.getResult(), RespChannelCoreCode.STATUS_S.getCode()));
			}
			if(requestAttributes != null)
				requestAttributes.setAttribute(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, 
						HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER), 0);
			if (HttpReqContextLocal.get() != null) HttpReqContextLocal.clear() ;
			return  resp;
		} catch (Exception e) {
			///// 只做标记输出
			if (requestAttributes != null) {
				requestAttributes.setAttribute(RestFulHandlerConstantInfo.HANDLER_REQUEST_EXECUTE_ISEXCEPTION,e,0);
				requestAttributes.setAttribute(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, HttpReqContextLocal.getArgs()
						.get(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER), 0);
			}
			throw e ;
		} finally {
			if (requestAttributes != null) {
				requestAttributes.setAttribute(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, routeKey, 0);
				requestAttributes.setAttribute(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, routeName, 0);
			}
		}
	}
	
	private void setContextArgum (String grouping , String routeName , String routeKey , String jsonBody) {
		HttpReqContextLocal.creation() ;
		HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTGROUPING,grouping);
		HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,routeName);
		HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,routeKey);
		HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTJSON,jsonBody);
	} ;
	
	
	@Override
	protected ResponseEntity<Object> handleException(Throwable e) {
		Map<String, Object> data = analysisServletPath();
		String routeName = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME),
				grouping = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTGROUPING),
				routeKey = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY);
		HttpExceptionConvert httpExcep = null;
		do {
			String converKey = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r,
					RestFullHandlerService.CONVER_PREFIX, ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey);
			httpExcep = groovyHttpConvertors.get(converKey);
		} while (false);
		if (null != httpExcep) {
			Response resp = httpExcep.exceptionConvert(e);
			if (null != resp)
				HttpReqContextLocal.get().refreshArgument(RestFullHandlerService.HttpException_Conver_Response, resp);
			;
		}
		HttpExceptionHandler handler = null;
		do {
			String rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r,
					RestFullHandlerService.EXCEPTION_PREFIX, ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey);
			handler = httpExceptionHandlers.get(rutePath);
			if (null != handler) {
				break;
			}
			rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r, RestFullHandlerService.EXCEPTION_PREFIX,
					ZhxSystemConstant.ROUTENAME_CODE_PREFIX);
			handler = httpExceptionHandlers.get(rutePath);
			if (null != handler) {
				break;
			}
			rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_g, RestFullHandlerService.EXCEPTION_PREFIX,
					grouping);
			handler = httpExceptionHandlers.get(rutePath);
			if (null != handler) {
				break;
			}
		} while (false);

		ResponseEntity<Object> responseEntity = null;
		if (null == handler) {
			logger.warn("警告! 渠道:{},接口:{}.未定义错误处理器.", ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey);
			responseEntity = new ResponseEntity<Object>(
					String.format("{\"msg\":\"the system is wrong msg:%s\"}", e.getMessage()), HttpStatus.OK);
			return responseEntity;
		}
		try {
			responseEntity = handler.handleException(e);
		} catch (Exception e2) {
			logger.error("错误处理器竟然出错.", e2);
			responseEntity = new ResponseEntity<Object>(
					String.format("{\"msg\":\"the system is wrong msg:%s\"}", e.getMessage()), HttpStatus.OK);
		}
		return responseEntity;
	}
}
