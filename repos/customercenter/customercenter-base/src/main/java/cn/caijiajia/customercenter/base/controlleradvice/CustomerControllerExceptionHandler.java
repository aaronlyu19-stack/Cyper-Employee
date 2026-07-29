package cn.caijiajia.customercenter.base.controlleradvice;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.framework.threadlocal.StatisticsThreadLocal;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;

import java.util.Map;

/**
 * 异常捕获进行封装并返回
 *
 * @author 付晓飞
 * @date 2024/5/20 3:55 下午
 */
@Slf4j
@Order(1)
@RestControllerAdvice(basePackages = {"cn.caijiajia.customercenter.customer.controller"})
public class CustomerControllerExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public Object handleCodeEnum(RuntimeException e, HandlerMethod handlerMethod) {
        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.BAD_REQUEST.value(),
                GlobalErrorResponseConstants.REQUEST_ERROR_CODE, GlobalErrorResponseConstants.REQUEST_ERROR_MESSAGE,
                e.getMessage());
        log.error("[BadRequest error]: {}", combineRequestMetaAndResponse(errorResponse), e);
        if (handlerMethod.getMethod().getReturnType().equals(ResponseData.class)) {
            return getResponseData(e);
        }
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    private String combineRequestMetaAndResponse(ErrorResponse errorResponse) {
        Map<String, Object> requestMeta = Maps.newHashMap();
        requestMeta.put("requestApi", StatisticsThreadLocal.getApiName());
        requestMeta.put("requestId", ParameterThreadLocal.getRequestId());
        requestMeta.putAll(errorResponse.toMap());
        return JSON.toJSONString(requestMeta);
    }

    /**
     * 获取ResponseData
     *
     * @param e 抛出的异常
     * @return 返回ResponseData
     */
    private ResponseData<Object> getResponseData(RuntimeException e) {
        if (e instanceof CjjClientException) {
            return ResponseUtil.fail(((CjjClientException) e).getCode(), e.getMessage());
        }
        String message = e.getMessage();
        if (StringUtils.isBlank(message)) {
            message = CodeEnum.ERROR.getDesc();
        }
        if (message.length() > 200) {
            message = message.substring(0, 200);
        }
        return ResponseUtil.fail(CodeEnum.ERROR.getCode(), message);
    }

}
