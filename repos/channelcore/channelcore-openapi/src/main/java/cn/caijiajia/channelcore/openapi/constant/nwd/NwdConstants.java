package cn.caijiajia.channelcore.openapi.constant.nwd;

/**
 * 你我贷常量
 */
public class NwdConstants {

    /**
     * 银行code
     */
    public static final String CONFIG_BANK_CODE = "code";
    /**
     * 银行名称
     */
    public static final String CONFIG_BANK_NAME = "name";
    /**
     * 银行映射map配置key
     */
    public static final String CONFIG_BANK_MAP = "bankCodeConvertMap";


    /**
     * 请求参数json_path_code
     */
    public static final String BIND_CARD_REQUEST_PATH_CODE = "$.data.code";
    /**
     * 请求参数json_path_orderId
     */
    public static final String QUERY_BANK_REQUEST_ORDERID = "$.data.orderId";
    /**
     * 还款计划返回参数json_path_orderId
     */
    public static final String REPAY_PLAN_RESPONSE_ORDERID = "$.payload.orderId";


}
