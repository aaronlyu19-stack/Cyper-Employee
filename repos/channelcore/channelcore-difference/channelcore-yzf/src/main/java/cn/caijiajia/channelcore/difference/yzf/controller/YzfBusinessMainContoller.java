package cn.caijiajia.channelcore.difference.yzf.controller;

import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.entity.InDTO;
import cn.caijiajia.channelcore.entity.OutDTO;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.rpc.HttpExceptionConvert;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;

/**
 * <strong>业务主入口</strong>
 */
@Controller
@RequestMapping(value = "/api_tcjr")
public class YzfBusinessMainContoller extends BaseController{

	@RequestMapping( value = {"/{routeName}/{routeKey}","/test/{routeName}/{routeKey}"}
			,method = { RequestMethod.GET, RequestMethod.POST })
	@ResponseBody
	public Response init(HttpServletRequest httpServletRequest,
						 @PathVariable("routeName") String routeName , @PathVariable("routeKey") String routeKey ,
						 @RequestBody String jsonBody, @RequestHeader HttpHeaders headers)
	{
		HttpReqContextLocal.creation() ;
		HttpReqContextLocal.get().refreshRequestHeaders(headers);
		logger.info(">>>服务组:{} , 路由名:{} , 路由接口:{} , 报文原本大小:{}",new Object[] {"Null",routeName,routeKey,
				headers.getContentLength()});
		JSONObject jsonObject = null ;
		try {
			jsonObject = JSON.parseObject(jsonBody);
			String bizContent = jsonObject.getString("bizContent");
			if (StringUtils.isNotBlank(bizContent)) {
				jsonBody = bizContent ; // 提起bizContent变量
			} else logger.info("收到请求实际报文大小:{}",new Object[] {jsonBody.getBytes().length});
		} catch (Exception e) {
			throw new BizException(RespChannelCoreCode.STATUS_400.getCode(),"参数格式json不合法.",e);
		} finally {
			if (jsonObject == null ||
					StringUtils.isBlank(jsonObject.getString("bizContent"))) {
				InDTO inDto = InDTO.builder().bizContent(jsonBody).partner(routeName)
						.requestNo(UUID.randomUUID().toString())
						.requestTime(String.valueOf(System.currentTimeMillis()))
						.build() ;
				HttpReqContextLocal.get().refreshRequest(inDto);
			} ;
		} ;
		ParameterThreadLocal.setRequestChannel(YzfSystemConstant.RouteName_Code);
		InDTO inDto = (InDTO)HttpReqContextLocal.get().getRequest() ;
		Response response = handle (null ,routeName,routeKey,jsonBody);
		return OutDTO.builder()
				.partner(inDto.getPartner())
				.responseNo(inDto.getRequestNo())
				.responseTime(String.valueOf(System.currentTimeMillis()))
				.bizContent(response).build();
	} ;

	@Override
	protected ResponseEntity<Object> handleException(Throwable e) {
		Map<String,Object>  data = analysisServletPath ();
		String routeName = (String)data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME),
				grouping = (String)data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTGROUPING),
				routeKey = (String)data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY)
						;
		HttpExceptionConvert httpExcep = null ;
		do {
			String converKey = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r,
					new Object[] {RestFullHandlerService.CONVER_PREFIX,routeName,routeKey}) ;
			httpExcep = groovyHttpConvertors.get(converKey)  ;
		} while (false);
		if (null != httpExcep) {
			Response resp = httpExcep.exceptionConvert(e);
			if (null != resp) HttpReqContextLocal.get().refreshArgument(RestFullHandlerService.HttpException_Conver_Response, resp); ;
		} ;

		HttpExceptionHandler handler = null;
		do {
			String rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r,
					new Object[] {RestFullHandlerService.EXCEPTION_PREFIX,routeName,routeKey}) ;
			handler = httpExceptionHandlers
					.get(rutePath);
			if (null != handler) {
				break ;
			} ;
			rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r,
					new Object[] {RestFullHandlerService.EXCEPTION_PREFIX,routeName}) ;
			handler = httpExceptionHandlers
					.get(rutePath);
			if (null != handler) {
				break ;
			} ;
			rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_g,
					new Object[] {RestFullHandlerService.EXCEPTION_PREFIX,grouping}) ;
			handler = httpExceptionHandlers
					.get(rutePath);
			if (null != handler) {
				break ;
			} ;
		} while (false);

		ResponseEntity<Object> responseEntity = null ;
		if ( null == handler ) {
			logger.warn("警告! 渠道:"+routeName+",接口:"+routeKey+"未定义错误处理器.");
			responseEntity = new ResponseEntity<Object>(String.format("{\"msg\":\"the system is wrong msg:%s\"}",
					new Object[] {e.getMessage()}),
					HttpStatus.OK);
			return responseEntity ;
		} ;
		try {
			responseEntity = handler.handleException(e) ;
		} catch (Exception e2) {
			logger.error("错误处理器竟然出错.",e2);
			responseEntity = new ResponseEntity<Object>(String.format("{\"msg\":\"the system is wrong msg:%s\"}",
					new Object[] {e.getMessage()}),
					HttpStatus.OK);
		} ;
		return responseEntity;
	} ;
}
