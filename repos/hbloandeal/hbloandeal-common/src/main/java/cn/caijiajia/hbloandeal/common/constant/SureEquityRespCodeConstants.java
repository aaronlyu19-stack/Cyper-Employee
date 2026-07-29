package cn.caijiajia.hbloandeal.common.constant;

/**
 * 权益购买返回code码
 *
 * @author: 黄昊
 * @date: 2025/6/9 10:38 AM
 */
public class SureEquityRespCodeConstants {

    public static final int SUCCESS_CODE = 200;
    public static final String SUCCESS_MSG = "请求成功";

    /**
     * 系统异常，前端可以重试
     */
    public static final int SURE_EQUITY_SYSTEM_ERR_CODE = 100500;


    /**
     * 提交le,le校验拦截，不可重试
     */
    public static final int SURE_EQUITY_SUBMIT_ERR_CODE = 100501;

    /**
     * 召回后，权益不可购买code码
     */
    public static final int EQUITY_CANT_BUY_ERR_CODE = 100502;
}
