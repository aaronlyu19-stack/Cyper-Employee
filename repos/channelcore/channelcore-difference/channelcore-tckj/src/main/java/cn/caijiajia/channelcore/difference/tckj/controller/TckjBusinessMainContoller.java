package cn.caijiajia.channelcore.difference.tckj.controller;

import cn.caijiajia.channelcore.difference.tckj.config.TckjServiceIdPropertiesConfig;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.rpc.HttpExceptionConvert;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <strong>业务主入口</strong>
 *
 * @author shaowei.duan
 */
@Controller
@RequestMapping(value = "/api_tckj")
public class TckjBusinessMainContoller extends BaseController {

    @Autowired
    private TckjServiceIdPropertiesConfig serviceIdPropertiesConfig;

    @RequestMapping(value = {"/{routeName}/{routeKey}", "/test/{routeName}/{routeKey}"}
            , method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public Response init(@PathVariable("routeName") String routeName, @PathVariable("routeKey") String routeKey,
                         @RequestBody String request, @RequestHeader HttpHeaders headers) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequestHeaders(headers);
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        logger.info(">>>渠道:{} , 路由名:{} , 路由接口:{} , 报文原本大小:{}", SystemChannel.TCKJ.getChannel(), routeName, routeKey, headers.getContentLength());
        // 接口映射
        String serviceId = serviceIdPropertiesConfig.getServiceId().get(routeKey);
        if (StringUtils.isBlank(serviceId)) {
            logger.error("服务未定义,检查下‘config_tckj-serviceId’配置文件 reqServiceId:{}", routeKey, new ServiceException("服务未定义"));
        }
        // 执行方法
        Response response = handle(null, routeName, serviceId, request);
        if (response instanceof TckjResponseWrapper) {
            return response;
        }
        return TckjResponseWrapper.builder()
                .data(JSON.toJSONString(response))
                .build();
    }

    @Override
    protected ResponseEntity<Object> handleException(Throwable e) {
        Map<String, Object> data = analysisServletPath();
        String routeName = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME),
                grouping = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTGROUPING),
                routeKey = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY);
        // 寻找HttpExceptionConvert处理异常
        String converKey = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r, RestFullHandlerService.CONVER_PREFIX, routeName, routeKey);
        if (groovyHttpConvertors.containsKey(converKey)) {
            HttpExceptionConvert httpExcep = groovyHttpConvertors.get(converKey);
            if (null != httpExcep) {
                Response resp = httpExcep.exceptionConvert(e);
                if (null != resp) {
                    HttpReqContextLocal.get().refreshArgument(RestFullHandlerService.HttpException_Conver_Response, resp);
                }
            }
        }

        // 寻找渠道通用异常处理器
        HttpExceptionHandler handler;
        do {
            String rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r, RestFullHandlerService.EXCEPTION_PREFIX, routeName, routeKey);
            handler = httpExceptionHandlers.get(rutePath);
            if (null != handler) {
                break;
            }
            rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r, RestFullHandlerService.EXCEPTION_PREFIX, routeName);
            handler = httpExceptionHandlers.get(rutePath);
            if (null != handler) {
                break;
            }
            rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_g, RestFullHandlerService.EXCEPTION_PREFIX, grouping);
            handler = httpExceptionHandlers.get(rutePath);
            if (null != handler) {
                break;
            }
        } while (false);
        if (null == handler) {
            logger.warn("警告! 渠道:{},接口:{}.未定义错误处理器.", routeName, routeKey);
            TckjResponseWrapper response = TckjResponseWrapper.builder().code(ResCode.SYSTEM_ERROR.getCode())
                    .msg(String.format("the system is wrong msg:%s", e.getMessage())).build();
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        try {
            return handler.handleException(e);
        } catch (Exception e2) {
            logger.error("错误处理器竟然出错.", e2);
            TckjResponseWrapper response = TckjResponseWrapper.builder().code(ResCode.SYSTEM_ERROR.getCode())
                    .msg(String.format("the system is wrong msg:%s", e.getMessage())).build();
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
    }
}
