package cn.caijiajia.fundcore.bo.log;

import lombok.Data;

/**
 * @author zengxiaojie
 */
@Data
public class LogPayLoadInvoke {

    /**
     * 简短描述
     */
    private String content;

    /**
     * 请求
     */
    private Object req;

    /**
     * 响应
     */
    private Object resp;

    public static LogPayLoadInvoke builder(String content, Object req, Object resp) {
        LogPayLoadInvoke self = new LogPayLoadInvoke();
        self.content = content;
        self.req = req;
        self.resp = resp;
        return self;
    }

}
