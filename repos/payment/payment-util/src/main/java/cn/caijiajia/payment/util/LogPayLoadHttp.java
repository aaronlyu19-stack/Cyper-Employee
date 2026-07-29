package cn.caijiajia.payment.util;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-09-11
 */
@Data
public class LogPayLoadHttp {

    /**
     * 请求URL
     */
    private String url;

    /**
     * 简短描述
     */
    private String msg;

    /**
     * 请求
     */
    private Object request;

    /**
     * 响应
     */
    private Object response;

    public static LogPayLoadHttp of(String msg, Object request, Object response) {
        return LogPayLoadHttp.of(msg, null, request, response);
    }

    public static LogPayLoadHttp of(String msg, String url, Object request, Object response) {
        LogPayLoadHttp self = new LogPayLoadHttp();
        self.url = url;
        self.request = request;
        self.response = response;
        self.msg = msg;
        return self;
    }
}
