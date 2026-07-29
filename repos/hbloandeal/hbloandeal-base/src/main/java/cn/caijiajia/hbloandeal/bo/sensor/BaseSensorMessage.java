package cn.caijiajia.hbloandeal.bo.sensor;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Created by Terry on 2019/10/25.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BaseSensorMessage {
    private static final String HANDLER_SYSTEM = "hbloandeal";

    private String uid; // uid
    private String cjjId; // cjjId
    private String fromApp; // 哪个app,hb -> 还呗, hb_pay -> 还享花, hb_cash -> 还享借
    private Integer innerAppVersion; // app内部版本号
    private String osType; // 操作系统类型, i: iOS, a: Android
    private String handlerSystem = HANDLER_SYSTEM; // 处理系统

    private boolean hasError;
    private boolean clientError;
    private int httpStatus = 200;
    private int errorCode;
    private String errorMessage;
    private String developMessage;
    private String requestId;

    public void fillBaseParams() {
        uid = ParameterThreadLocal.getUid();
        cjjId = ParameterThreadLocal.getCjjId();
        fromApp = ParameterThreadLocal.getRequestChannel();
        innerAppVersion = ParameterThreadLocal.getIv();
        osType = ParameterThreadLocal.getOs();
        requestId = ParameterThreadLocal.getRequestId();
    }

    public void fillExceptionInfo(CjjException e) {
        if (e != null) {
            hasError = true;
            clientError = (e instanceof CjjClientException);
            httpStatus = e.getHttpStatus();
            errorCode = e.getCode();
            errorMessage = e.getMessage();
            developMessage = e.getDeveloperMessage();
        }
    }
}