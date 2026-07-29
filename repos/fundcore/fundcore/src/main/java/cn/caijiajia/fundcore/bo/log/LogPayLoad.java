package cn.caijiajia.fundcore.bo.log;


import lombok.Data;

/**
 * @author zengxiaojie
 * 构造一个日志对象
 * msg：日志关键信息
 * parameter：补充信息
 */
@Data
public class LogPayLoad {

    /**
     * 日志描述
     */
    private String content;

    /**
     * 日志参数
     */
    private Object parameter;

    /**
     * 日志补充参数1
     */
    private Object parameter1;

    /**
     * 日志补充参数2
     */
    private Object parameter2;

    public static LogPayLoad builder(String msg, Object parameter) {
        LogPayLoad self = new LogPayLoad();
        self.content = msg;
        self.parameter = parameter;
        return self;
    }

    public static LogPayLoad builder(String msg, Object parameter, Object parameter1) {
        LogPayLoad self = LogPayLoad.builder(msg, parameter);
        self.parameter1 = parameter1;
        return self;
    }

    public static LogPayLoad builder(String msg, Object parameter, Object parameter1, Object parameter2) {
        LogPayLoad self = LogPayLoad.builder(msg, parameter, parameter1);
        self.parameter2 = parameter2;
        return self;
    }

}
