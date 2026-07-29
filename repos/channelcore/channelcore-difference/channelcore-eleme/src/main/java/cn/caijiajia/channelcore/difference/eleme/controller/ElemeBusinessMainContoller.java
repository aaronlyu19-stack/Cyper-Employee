package cn.caijiajia.channelcore.difference.eleme.controller;

import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.difference.eleme.entity.webvo.ElemeInDTO;
import cn.caijiajia.channelcore.difference.eleme.entity.webvo.ElemeOutDTO;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.TerminationException;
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
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * <strong>业务主入口</strong>
 */
@Controller
@RequestMapping(value = "/api_elm")
public class ElemeBusinessMainContoller extends BaseController {

    @RequestMapping(value = {"/{routeName}/{routeKey}", "/test/{routeName}/{routeKey}",
    		    "/gateway/{routeName}/{routeKey}","/gateway/test/{routeName}/{routeKey}"}
            , method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public Response init(HttpServletRequest httpServletRequest,
                         @PathVariable("routeName") String routeName, @PathVariable("routeKey") String routeKey,
                         @RequestBody(required=false) String jsonBody, @RequestHeader HttpHeaders headers) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequestHeaders(headers);
        logger.info(">>>服务组:{} , 路由名:{} , 路由接口:{} , 报文原本大小:{}", "Null", routeName, routeKey,
                headers.getContentLength());
        JSONObject jsonObject = null;
        try {
        	if (StringUtils.isBlank(jsonBody) && httpServletRequest.getMethod()
        			.equals(RequestMethod.GET.name()) && routeKey.equals("init")) {
        		String queryString = httpServletRequest.getQueryString();
                HttpReqContextLocal.get().getArguments().put("queryString", queryString);
        		Map<String,Object> paramters = this.getHttpRequestParameter(httpServletRequest);
        		jsonObject = new JSONObject(paramters);
        		jsonBody = jsonObject.toJSONString();
        	} else {
                jsonObject = JSON.parseObject(jsonBody);
        	}
            String data = jsonObject.getString("data");
            if (StringUtils.isNotBlank(data)) {
                jsonBody = data; // 提起data变量
            } else {
                logger.info("收到请求实际报文大小:{}", jsonBody.getBytes().length);
            }
        } catch (Exception e) {
            throw new BizException(RespChannelCoreCode.STATUS_400.getCode(), "参数格式json不合法.", e);
        } finally {
            if (jsonObject == null ||
                    StringUtils.isBlank(jsonObject.getString("data"))) {
                ElemeInDTO inDto = ElemeInDTO.builder().data(jsonBody).build();
                HttpReqContextLocal.get().refreshRequest(inDto);
            }
        }
        ParameterThreadLocal.setRequestChannel(ElemeSystemConstant.ROUTENAME_CODE);
        Response response = handle(null, routeName, routeKey, jsonBody);
        if (response instanceof ElemeOutDTO) return response;
        return ElemeOutDTO.builder()
                .data(JSON.toJSONString(response)).build();
    }

    @Override
    protected ResponseEntity<Object> handleException(Throwable e) {
        Map<String, Object> data = analysisServletPath();
        String routeName = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME),
                grouping = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTGROUPING),
                routeKey = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY);
        /////// 
        ServletRequestAttributes requestAttributer = null ;
		try {
			requestAttributer = (ServletRequestAttributes)
					           RequestContextHolder.currentRequestAttributes();
		} catch (Exception exc) {
			logger.warn("获取上下文ServletRequest对象异常" , exc);
		}
		if ( null != requestAttributer) {
			HttpServletRequest servletRequest = requestAttributer.getRequest() ;
			if (servletRequest.getMethod()
        			.equals(RequestMethod.GET.name()) && routeKey.equals("init") &&
        			e instanceof TerminationException) {
				TerminationException termination = (TerminationException)e;
				return new ResponseEntity<>(termination.getResponse(),HttpReqContextLocal.get().getResponseHeaders(),
	                    HttpReqContextLocal.get().getResponseHttpStatus());
			}
		}
        
        HttpExceptionConvert httpExcep = null;
        do {
            String converKey = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r,
                    RestFullHandlerService.CONVER_PREFIX, routeName, routeKey);
            httpExcep = groovyHttpConvertors.get(converKey);
        } while (false);
        if (null != httpExcep) {
            Response resp = httpExcep.exceptionConvert(e);
            if (null != resp)
                HttpReqContextLocal.get().refreshArgument(RestFullHandlerService.HttpException_Conver_Response, resp);
        }

        HttpExceptionHandler handler = null;
        do {
            String rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r,
                    RestFullHandlerService.EXCEPTION_PREFIX, routeName, routeKey);
            handler = httpExceptionHandlers
                    .get(rutePath);
            if (null != handler) {
                break;
            }
            rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r,
                    RestFullHandlerService.EXCEPTION_PREFIX, routeName);
            handler = httpExceptionHandlers
                    .get(rutePath);
            if (null != handler) {
                break;
            }
            rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_g,
                    RestFullHandlerService.EXCEPTION_PREFIX, grouping);
            handler = httpExceptionHandlers
                    .get(rutePath);
            if (null != handler) {
                break;
            }
        } while (false);

        ResponseEntity<Object> responseEntity = null;
        if (null == handler) {
            logger.warn("警告! 渠道:{},接口:{}未定义错误处理器.", routeName, routeKey);
            responseEntity = new ResponseEntity<Object>(String.format("{\"msg\":\"the system is wrong msg:%s\"}",
                    e.getMessage()),
                    HttpStatus.OK);
            return responseEntity;
        }
        try {
            responseEntity = handler.handleException(e);
        } catch (Exception e2) {
            logger.error("错误处理器竟然出错.", e2);
            responseEntity = new ResponseEntity<Object>(String.format("{\"msg\":\"the system is wrong msg:%s\"}",
                    e.getMessage()),
                    HttpStatus.OK);
        }
        return responseEntity;
    }
    
    private Map<String , Object> getHttpRequestParameter (HttpServletRequest httpServletRequest) {
    	HashMap<String, Object> requestParameter = new HashMap<String, Object>();
    	Enumeration<String> names = httpServletRequest.getParameterNames();
    	while (names.hasMoreElements()) {
			String key = (String) names.nextElement();
			String value = httpServletRequest.getParameter(key);
			requestParameter.put(key, value);
		}
    	return requestParameter ;
    }
}
