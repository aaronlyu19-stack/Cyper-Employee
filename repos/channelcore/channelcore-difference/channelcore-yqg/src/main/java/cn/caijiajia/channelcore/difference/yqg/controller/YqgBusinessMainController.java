package cn.caijiajia.channelcore.difference.yqg.controller;

import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.InterfaceHandleService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgConstants;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.entity.ResponseJson;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgRequest;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_SERVICE_ID;

/**
 * <strong>业务主入口</strong>
 *
 * @author shaowei.duan
 */
public class YqgBusinessMainController extends BaseController {

    @Autowired
    private InterfaceHandleService interfaceHandleService;
    @Autowired
    private ConfigConvert configConvert;

    /**
     * 通用业务执行入口
     *
     * @param routeKey
     * @param request
     * @param headers
     * @return
     */
    public Object handle(String routeKey, Object request, HttpHeaders headers) {
        String routeName = SystemConstant.YQG_ROUTENAME;
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequestHeaders(headers);
        ParameterThreadLocal.setRequestChannel(routeName);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, routeName);
        Object requestBody = interfaceHandleService.preHandle(JSON.toJSONString(request), routeName, routeKey);
        logger.info(">>>渠道:{} , 路由名:{} , 路由接口:{} , 报文原本大小:{}", routeName, routeKey, routeKey, headers.getContentLength());
        String serviceId = (String) HttpReqContextLocal.getArgs().get(BIZ_REQUEST_SERVICE_ID);
        return interfaceHandleService.handleService(null, routeName, serviceId, requestBody, super.restFulHandlerMap);
    }

    @Override
    protected ResponseEntity<Object> handleException(Throwable throwable) {
        try {
            Object response = configConvert.exceptionConvert(throwable);
            if (response != null) {
                if(response instanceof YqgResponse){
                    return new ResponseEntity<>(JSON.toJSONString(response), HttpStatus.OK);
                }
                return new ResponseEntity<>(ResponseJson.ok(response), HttpStatus.OK);
            }
            if (throwable instanceof ParamCheckException) {
                ParamCheckException paramCheckException = (ParamCheckException) throwable;
                return new ResponseEntity<>(ResponseJson.error(YqgResponseEnum.ILLEGAL_ARGS_ERROR.getCode(),
                        StringUtils.defaultIfBlank(paramCheckException.getMessage(), YqgResponseEnum.ILLEGAL_ARGS_ERROR.getMessage()))
                        , HttpStatus.OK);
            }
            if (throwable instanceof ServiceException) {
                ServiceException serviceException = (ServiceException) throwable;
                return new ResponseEntity<>(ResponseJson.error(YqgResponseEnum.SYSTEM_ERROR.getCode(),
                        StringUtils.defaultIfBlank(serviceException.getMessage(), YqgResponseEnum.SYSTEM_ERROR.getMessage()))
                        , HttpStatus.OK);
            }
            if (throwable instanceof BizException) {
                BizException bizException = (BizException) throwable;
                return new ResponseEntity<>(ResponseJson.error(YqgResponseEnum.SYSTEM_ERROR.getCode(),
                        StringUtils.defaultIfBlank(bizException.getMessage(), YqgResponseEnum.SYSTEM_ERROR.getMessage()))
                        , HttpStatus.OK);
            }
            return new ResponseEntity<>(ResponseJson.error(YqgResponseEnum.SYSTEM_ERROR), HttpStatus.OK);
        } catch (Exception e) {
            this.logger.error("错误处理器竟然出错.", e);
            return new ResponseEntity<>(ResponseJson.error(YqgResponseEnum.SYSTEM_ERROR), HttpStatus.OK);
        }
    }

    /**
     * 从请求头中获取公共参数
     *
     * @param request
     */
    protected void setPublicParam(YqgRequest request) {
        request.setAppId(this.getHeadersInfo().get(YqgConstants.B_APP_ID));
        request.setSign(this.getHeadersInfo().get(YqgConstants.B_SIGNATURE));
        request.setTimestamp(this.getHeadersInfo().get(YqgConstants.B_TIMESTAMP));
        request.setProfile(this.getHeadersInfo().get(YqgConstants.B_PROFILE));
    }

    /**
     * 获取HttpServletRequest
     *
     * @return
     */
    private HttpServletRequest getRequest() {
        return ((ServletRequestAttributes) (RequestContextHolder.currentRequestAttributes())).getRequest();
    }

    /**
     * 构造请求头数据
     *
     * @return
     */
    private Map<String, String> getHeadersInfo() {
        HttpServletRequest request = getRequest();
        Map<String, String> map = new HashMap<>(32);
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String key = headerNames.nextElement();
            String value = request.getHeader(key);
            map.put(key, value);
        }
        return map;
    }
}
