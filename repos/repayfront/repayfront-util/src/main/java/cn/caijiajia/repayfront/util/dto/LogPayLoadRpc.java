package cn.caijiajia.repayfront.util.dto;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020-05-06
 */
@Data
public class LogPayLoadRpc {

    /**
     * 简短描述
     */
    private String msg;

    /**
     * 请求
     */
    private Object req;

    /**
     * 请求
     */
    private Object resp;

    public static LogPayLoadRpc of(String msg, Object req, Object resp) {
        LogPayLoadRpc self = new LogPayLoadRpc();
        self.msg = msg;
        self.req = req;
        self.resp = resp;
        return self;
    }
}
