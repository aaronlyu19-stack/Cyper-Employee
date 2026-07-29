package cn.caijiajia.channelcore.openapi.controller;

import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.service.InterfaceHandleService;
import cn.caijiajia.channelcore.config.service.difference.IExceptionHandleService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.migrate.ApiMigrateService;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.config.constants.Constants.*;


/**
 * 通用渠道业务主入口
 *
 * @author wangtaotao
 */
@Controller
@ResponseBody
@RequestMapping(value = "/openapi")
public class OpenApiBusinessMainController extends BaseController {

    @Autowired
    private ConfigConvert configConvert;
    @Autowired
    private InterfaceHandleService interfaceHandleService;
    @Resource(name = "exceptionHandleServiceMap")
    protected Map<String, IExceptionHandleService> exceptionHandleServiceMap;
    @Autowired
    private Configs configs;
    @Autowired
    private ApiMigrateService apiMigrateService;

    /**
     *通用接口
     * @param routeName routeName
     * @param routeKey routeKey
     * @param request request
     * @param headers headers
     * @return Object
     */
    @HttpLogControlConfig(excludesFromAll = {HttpLogItem.requestBody,HttpLogItem.responseBody})
    @PostMapping(value = "/{routeName}/{routeKey}")
    public Object handle(@PathVariable("routeName") String routeName, @PathVariable("routeKey") String routeKey, @RequestBody Object request, @RequestHeader HttpHeaders headers) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequestHeaders(headers);
        ParameterThreadLocal.setRequestChannel(routeName);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, routeName);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTJSON, JSON.toJSONString(request));
        if (apiMigrateService.completeMigrate(routeName)) {
            // 完成迁移，走全量
            interfaceHandleService.setInterfaceInfo(JSON.toJSONString(request), routeName, routeKey);
            return apiMigrateService.invokeChannelGw(routeName, JSON.toJSONString(request));
        }
        Object requestBody = interfaceHandleService.preHandle(JSON.toJSONString(request), routeName, routeKey);
        if (apiMigrateService.inGray(routeName, requestBody.toString())) {
            // 命中迁移灰度
            return apiMigrateService.invokeChannelGw(routeName, JSON.toJSONString(request));
        }
        String env = (String) JSONPath.read(JSON.toJSONString(request), BIZ_REQUEST_PROFILE_PATH);
        logger.info(">>>渠道:{} , 路由名:{} , 路由接口:{} , 报文原本大小:{}", routeName, routeKey, routeKey, headers.getContentLength());
        String serviceId = (String) HttpReqContextLocal.getArgs().get(BIZ_REQUEST_SERVICE_ID);
        Object response = interfaceHandleService.handleService(null, routeName, serviceId, requestBody, super.restFulHandlerMap);
        if (StringUtils.isNotBlank(env)) {
            return JSON.toJSONString(response);
        }
        return interfaceHandleService.postHandle(response, routeName, routeKey);
    }

    @PostMapping(value = "/test/{routeName}/{routeKey}")
    public Object test(@PathVariable("routeName") String routeName, @PathVariable("routeKey") String routeKey, @RequestBody JSONObject request, @RequestHeader HttpHeaders headers) {
        request.put("profile", "test");
        return this.handle(routeName, routeKey, request, headers);
    }

    /**
     * 通用接口
     * @param routeName routeName
     * @param routeKey routeKey
     * @param request request
     * @param headers headers
     * @return Object
     */
    @HttpLogControlConfig(excludesFromAll = {HttpLogItem.requestBody,HttpLogItem.responseBody})
    @PostMapping(value = "/form/{routeName}/{routeKey}")
    public Object handleForm(@PathVariable("routeName") String routeName, @PathVariable("routeKey") String routeKey, @RequestParam Map<String, String> request, @RequestHeader HttpHeaders headers) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequestHeaders(headers);
        ParameterThreadLocal.setRequestChannel(routeName);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, routeName);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTJSON, JSON.toJSONString(request));
        Object requestBody = interfaceHandleService.preHandle(JSON.toJSONString(request), routeName, routeKey);
        String env = (String) JSONPath.read(JSON.toJSONString(request), BIZ_REQUEST_PROFILE_PATH);
        logger.info(">>>渠道:{} , 路由名:{} , 路由接口:{} , 报文原本大小:{}", routeName, routeKey, routeKey, headers.getContentLength());
        String serviceId = (String) HttpReqContextLocal.getArgs().get(BIZ_REQUEST_SERVICE_ID);
        Object response = interfaceHandleService.handleService(null, routeName, serviceId, requestBody, super.restFulHandlerMap);
        if (StringUtils.isNotBlank(env)) {
            return response;
        }
        return interfaceHandleService.postHandle(response, routeName,routeKey);
    }

    @Override
    protected ResponseEntity<Object> handleException(Throwable throwable) {
        try {

            String channel = ParameterThreadLocal.getRequestChannel();
            String request = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTJSON);

            List<String> paramsConvertV2 = configs.getParamsConfigReform().getParamsConvertV2();
            Object response = null;
            if (paramsConvertV2.contains(channel)) {
                response = exceptionConvertV2(throwable, request);
            } else {
                response = configConvert.exceptionConvert(throwable);
            }

            if (response == null) {
                final IExceptionHandleService exceptionHandleService = exceptionHandleServiceMap.get(channel);
                if (exceptionHandleService != null) {
                    response = exceptionHandleService.handle(throwable, request);
                }
            }
            if (response != null) {
                final boolean containEnv = HttpReqContextLocal.getArgs().containsKey(BIZ_REQUEST_PROFILE);
                if (!containEnv) {
                    String method = (String) HttpReqContextLocal.getArgs().get(BIZ_REQUEST_SERVICE_ID);
                    response = interfaceHandleService.postHandle(response, channel,method);
                    return new ResponseEntity<>(response, HttpStatus.OK);
                } else {
                    return new ResponseEntity<>(JSON.toJSONString(response), HttpStatus.OK);
                }
            }
            return new ResponseEntity<>(String.format("{\"msg\":\"the system is wrong msg:%s\"}", throwable.getMessage()), HttpStatus.OK);
        } catch (Exception e) {
            this.logger.error("错误处理器竟然出错.", e);
            return new ResponseEntity<>(String.format("{\"msg\":\"the system is wrong msg:%s\"}", e.getMessage()), HttpStatus.OK);
        }
    }

    private Object exceptionConvertV2(Throwable throwable, String request) {
        String errorCode = null;
        String errorMessage;
        if (throwable instanceof ServiceException) {
            ServiceException serviceException = (ServiceException) throwable;
            errorCode = serviceException.getErrorCode();
            errorMessage = serviceException.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException bizException = (BizException) throwable;
            errorCode = bizException.getErrorCode();
            errorMessage = bizException.getErrorMessage();
        } else {
            errorMessage = throwable.getMessage();
        }
        ConfigRespVo.ConfigExceptionResp configExceptionResp = new ConfigRespVo.ConfigExceptionResp();
        configExceptionResp.setCode(errorCode);
        configExceptionResp.setMessage(errorMessage);
        return configConvert.exceptionConvertV2(ConfigRespVo.builder()
                .req(JSON.parseObject(request))
                .exceptionResp(configExceptionResp)
                .resp(new JSONObject()).build());
    }
}
