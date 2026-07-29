package cn.caijiajia.channelcore.difference.jingdong.controller;

import cn.caijiajia.channelcore.difference.jingdong.config.JingdongSerivceIdPropertiesConfig;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongSysInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.*;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.rpc.HttpExceptionConvert;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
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
import java.util.Date;
import java.util.Map;

/**
 * <strong>业务主入口</strong>
 */
@Controller
@RequestMapping(value = "/api_jdjq")
public class JingdongBusinessMainContoller extends BaseController {

    @Autowired
    private JingdongSerivceIdPropertiesConfig jingdongSerivceIdPropertiesConfig;

    /**
     * 京东入口
     * @param httpServletRequest httpServletRequest
     * @param routeName routeName
     * @param routeKey routeKey
     * @param jsonBody jsonBody
     * @param headers headers
     * @return Response
     */
    @HttpLogControlConfig(excludesFromAll = {HttpLogItem.requestBody,HttpLogItem.responseBody})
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
        JSONObject commonHeader = null ;
        String commonMsg = null;
        JSONObject commonBody = null;
        try {
            jsonObject = JSON.parseObject(jsonBody);
            ///////////京东 不支持多接口地址  约定：/channelcore/api_jdjq/JDJQ/gateway?r_c=JDJQ
            if (StringUtils.isNotBlank(routeKey) && routeKey.equals("gateway")) {
                String reqServiceId = jsonObject.getString("interfaceId");
                if (reqServiceId == null) {
                	reqServiceId = jsonObject.getObject("commonHeader", JingdongCommonHeader.class).getInterfaceId();
                }
                String serviceId = jingdongSerivceIdPropertiesConfig.getServiceId().get(reqServiceId);
                if (StringUtils.isBlank(serviceId)) {
                    logger.error("参数未定义,检查下‘config_jingdong-serviceId’配置文件 reqServiceId:{}",
                            reqServiceId, new RuntimeException("参数未定义"));
                } else {
                    routeKey = serviceId;
                }
            }
            commonMsg = jsonObject.getString("commonMsg");
            if (commonMsg != null) {
            	JSONObject commonMsgObject = JSON.parseObject(commonMsg);
            	commonHeader = commonMsgObject.getJSONObject("commonHeader");
            	commonBody = commonMsgObject.getJSONObject("commonBody");
            }
            if (commonBody != null ) {
                jsonBody = commonBody.toString(); // 提起data变量
            } else {
                logger.info("收到请求实际报文大小:{}", jsonBody.getBytes().length);
            }
        } catch (Exception e) {
            throw new BizException(RespChannelCoreCode.STATUS_400.getCode(), "参数格式json不合法.", e);
        } finally {
            if (jsonObject == null ||
                    StringUtils.isBlank(jsonObject.getString("commonMsg"))) {
            	JingdongCommonMsg<JingdongRequestBody> builderComMsg = new JingdongCommonMsg<>();
            	JSONObject commonMsgJsonObj = (JSONObject)JSON.toJSON(builderComMsg);
            	commonMsgJsonObj.put("commonBody", JSON.parseObject(jsonBody));
                JingdongInDTO inDto = JingdongInDTO.builder().commonMsg(commonMsgJsonObj.toJSONString()).build();
                HttpReqContextLocal.get().refreshRequest(inDto);
            }
        }
        ParameterThreadLocal.setRequestChannel(JingdongSystemConstant.RouteName_Code);
        Response response = handle(null, routeName, routeKey, jsonBody);
        String serialNo = (commonHeader != null) ? commonHeader.getString("serialNo"):null;
        JingdongResponseBody<JingdongBizInfo> jingdongResponseBody=new JingdongResponseBody();
        jingdongResponseBody.setBizInfo((JingdongBizInfo)response);
        jingdongResponseBody.setSysInfo(JingdongSysInfo.builder().build());
        JingdongCommonMsg<JingdongResponseBody<JingdongBizInfo>> jingdongCommonMsg=new JingdongCommonMsg();
        jingdongCommonMsg.setCommonBody(jingdongResponseBody);
        jingdongCommonMsg.setCommonHeader(JingdongCommonHeader.builder().interfaceId(jsonObject.getString("interfaceId"))
                .serialNo(serialNo).sendTime(DateUtil.convertSimpleTimeString(new Date()))
                .build());
        return JingdongOutDTO.builder().lenderId(jsonObject.getString("lenderId")).interfaceId(jsonObject.getString("interfaceId"))
                .commonMsg(JSON.toJSONString(jingdongCommonMsg)).build();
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
}
