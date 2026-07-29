package cn.caijiajia.channelcore.difference.zhongan.controller;

import cn.caijiajia.channelcore.difference.zhongan.config.ZhonganSerivceIdPropertiesConfig;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganInDTO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganOutDTO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.rpc.HttpExceptionConvert;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * <strong>业务主入口</strong>
 */
@Controller
@RequestMapping(value = "/api_zaxd")
public class ZhonganBusinessMainContoller extends BaseController {

    @Autowired
    private ZhonganSerivceIdPropertiesConfig zhonganSerivceIdPropertiesConfig;
    @Autowired
    private ConfigsUtil configsUtil;

    @RequestMapping(value = {"/{routeName}/{routeKey}", "/test/{routeName}/{routeKey}"}
            , method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public Response init(HttpServletRequest httpServletRequest,
                         @PathVariable("routeName") String routeName, @PathVariable("routeKey") String routeKey,
                         @RequestBody String jsonBody, @RequestHeader HttpHeaders headers) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequestHeaders(headers);
        logger.info(">>>服务组:{} , 路由名:{} , 路由接口:{} , 报文原本大小:{}", "Null", routeName, routeKey,
                headers.getContentLength());
        JSONObject jsonObject = null;
        try {
            jsonObject = JSON.parseObject(jsonBody);
            String data = jsonObject.getString("bizContent");
            if (StringUtils.isNotBlank(data)) {
                jsonBody = data; // 提起data变量
            } else {
                logger.info("收到请求实际报文大小:{}", jsonBody.getBytes().length);
            }
            ///////////众安 不支持多接口地址  约定：/channelcore/api_zaxd/ZAXD/gateway?r_c=ZAXD
            if (StringUtils.isNotBlank(routeKey) && routeKey.equals("gateway")) {
                ZhonganRequestBody zhonganRequestBody = JSONObject.parseObject(jsonBody, ZhonganRequestBody.class);
                String reqServiceId = zhonganRequestBody.getApiName();
                //将reqNo放入threadLocal方便响应取值
                HttpReqContextLocal.get().getArguments().put("reqNo", zhonganRequestBody.getReqNo());
                String serviceId = zhonganSerivceIdPropertiesConfig.getServiceId().get(reqServiceId);
                if (StringUtils.isBlank(serviceId)) {
                    logger.error("参数未定义,检查下‘config_zhongan-serviceId’配置文件 reqServiceId:{}",
                            reqServiceId, new RuntimeException("参数未定义"));
                } else {
                    routeKey = serviceId;
                }
            }

            // 服务降级配置
            boolean degradation = configsUtil.isDegradation(ZhonganSystemConstant.RouteName_Code, routeKey);
            if (degradation) {
                return ZhonganOutDTO.builder().errorCode(RespChannelCoreCode.STATUS_500.getCode())
                        .errorMsg("服务降级").build();
            }


        } catch (Exception e) {
            throw new BizException(RespChannelCoreCode.STATUS_400.getCode(), "参数格式json不合法.", e);
        } finally {
            if (jsonObject == null ||
                    StringUtils.isBlank(jsonObject.getString("bizContent"))) {
                ZhonganInDTO inDto = ZhonganInDTO.builder().bizContent(jsonBody).build();
                HttpReqContextLocal.get().refreshRequest(inDto);
            }
        }
        ParameterThreadLocal.setRequestChannel(ZhonganSystemConstant.RouteName_Code);
        Response response = handle(null, routeName, routeKey, jsonBody);
        if (response instanceof ZhonganOutDTO) {
            return response;
        }
        //如果底层返回ZhonganResponseBody
        else if (response instanceof ZhonganResponseBody) {
            return ZhonganOutDTO.builder()
                    .bizContent(JSON.toJSONString(response)).build();
        } else {
            ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
            zhonganResponseBody.setResult(response);
            return ZhonganOutDTO.builder()
                    .bizContent(JSON.toJSONString(zhonganResponseBody)).build();
        }

    }

    @Override
    protected ResponseEntity<Object> handleException(Throwable e) {
        Map<String, Object> data = analysisServletPath();
        String routeName = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME),
                grouping = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTGROUPING),
                routeKey = (String) data.get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY);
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
            ;
        }
        ;

        HttpExceptionHandler handler = null;
        do {
            String rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r_r,
                    RestFullHandlerService.EXCEPTION_PREFIX, routeName, routeKey);
            handler = httpExceptionHandlers
                    .get(rutePath);
            if (null != handler) {
                break;
            }
            ;
            rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_r,
                    RestFullHandlerService.EXCEPTION_PREFIX, routeName);
            handler = httpExceptionHandlers
                    .get(rutePath);
            if (null != handler) {
                break;
            }
            ;
            rutePath = StrUtil.format(RestFullHandlerService.NamingScheme_p_g,
                    RestFullHandlerService.EXCEPTION_PREFIX, grouping);
            handler = httpExceptionHandlers
                    .get(rutePath);
            if (null != handler) {
                break;
            }
            ;
        } while (false);

        ResponseEntity<Object> responseEntity = null;
        if (null == handler) {
            logger.warn("警告! 渠道:{},接口:{}未定义错误处理器.", routeName, routeKey);
            responseEntity = new ResponseEntity<Object>(String.format("{\"msg\":\"the system is wrong msg:%s\"}",
                    e.getMessage()),
                    HttpStatus.OK);
            return responseEntity;
        }
        ;
        try {
            responseEntity = handler.handleException(e);
        } catch (Exception e2) {
            logger.error("错误处理器竟然出错.", e2);
            responseEntity = new ResponseEntity<Object>(String.format("{\"msg\":\"the system is wrong msg:%s\"}",
                    e.getMessage()),
                    HttpStatus.OK);
        }
        ;
        return responseEntity;
    }

    ;
}
