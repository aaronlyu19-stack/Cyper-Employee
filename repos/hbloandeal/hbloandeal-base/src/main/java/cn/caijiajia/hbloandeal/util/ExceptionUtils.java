package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.loanproduct.common.constants.ErrorCodes;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.hbloandeal.common.constant.LoanProductConstants.LEND_TIMEOUT_SECURITY_WORD;

/**
 * @author liMingLiang
 * @date 2018/9/20
 * @description
 */
@Slf4j
@Service
public class ExceptionUtils {

    /**
     * 搜索CjjException中是否有clientException
     *
     * @param e
     * @return
     */
    public boolean isClientException(Exception e) {
        int count = 0;
        Throwable throwable = e;
        while (throwable.getCause() != null) {
            if (throwable instanceof HttpClientException || throwable instanceof CjjClientException) {
                break;
            }
            if (count > 10) {
                return false;
            }
            throwable = throwable.getCause();
            count++;
        }
        if (throwable instanceof HttpClientException) {
            HttpClientException clientException = (HttpClientException) throwable;
            ErrorResponse errorResponse = clientException.getErrorResponse();
            if (errorResponse != null && errorResponse.getStatus() == HttpStatus.UNPROCESSABLE_ENTITY.value()) {
                return true;
            }
            if (errorResponse != null && errorResponse.getCode() == ErrorCodes.BANK_ERROR){
                return true;
            }
        }
        if (throwable instanceof CjjClientException) {
            return true;
        }
        return false;
    }

    public static RuntimeException getNormalizeException(Exception e) {
        if(e instanceof RuntimeException){
            return  (RuntimeException)e;
        } else {
            Throwable cause = e;
            HttpClientException httpClientException = null;
            CjjClientException cjjClientException = null;
            while (cause != null) {
                if (cause instanceof HttpClientException) {
                    httpClientException = (HttpClientException)cause;
                    break;
                }
                if (cause instanceof CjjClientException) {
                    cjjClientException = (CjjClientException) e.getCause();
                    break;
                }

                cause = cause.getCause();
            }

            if (httpClientException != null) {
                ErrorResponse errorResponse = httpClientException.getErrorResponse();
                String message = errorResponse != null ? errorResponse.getMessage() : httpClientException.getMessage();
                if (httpClientException.getHttpStatusCode() < 500) {
                    return new CjjClientException(httpClientException.getHttpStatusCode(), 0, message, e);
                } else {
                    return new CjjServerException(0, message, e);
                }
            } else if (cjjClientException != null) {
                return new CjjClientException(cjjClientException.getCode(),cjjClientException.getMessage());
            } else {
                return new CjjServerException(0, e.getMessage(), e);
            }
        }
    }

    public static CjjClientException newClientException(ErrorRspCode errorRspCode, Object... arguments) {
        if (errorRspCode != null)
            return new CjjClientException(errorRspCode.getCode(), String.format(errorRspCode.getMsg(), arguments));
        return new CjjClientException();
    }

    /**
     * 解析HttpClientException，获取message
     *
     * @param message 下游返回的异常信息 是map
     *
     */
    public static String analysisHttpClientExceptionMessage(String message,Exception e){
        if(e instanceof HttpClientException){
            if (StringUtil.isNotEmpty(message)){
                Map<String, Object> messageMap = JSON.parseObject(message,Map.class);
                String clientMessage = StringUtil.isNotEmptyToString(messageMap.get("message"));
                if (StringUtil.isNotEmpty(clientMessage) && clientMessage.contains("message")){
                    JSONObject jsonObject = JSON.parseObject(clientMessage);
                    clientMessage = (String)jsonObject.get("message");
                }
                message = StringUtil.isNotEmpty(clientMessage) ? clientMessage : message;
            }
        }else if(e instanceof NullPointerException){
            message = LEND_TIMEOUT_SECURITY_WORD;
        }
        return message;
    }
}
