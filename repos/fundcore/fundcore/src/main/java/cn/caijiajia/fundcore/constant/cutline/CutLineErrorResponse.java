package cn.caijiajia.fundcore.constant.cutline;

/**
 * 断直连业务错误描述
 *
 * @Author cheneyting
 * @Date 2022-11-26 17:36
 **/
public class CutLineErrorResponse {


    public static final int CUT_LINE_NOT_SUPPORTED_CODE = 100001;
    public static final String CUT_LINE_NOT_SUPPORTED_MSG = "不支持此断直连模式";

    /**
     * 授信申请
     */
    public static final String ERROR_MSG_BY_APPLY_CREDIT_RESP_EMPTY = "申请授信时小贷系统返回结果为空!";
    public static final String ERROR_MSG_BY_QUERY_CREDIT_PARAMS = "申请授信时params参数为空!";
    public static final String ERROR_MSG_BY_APPLY_CREDIT_LIMIT_RESP_EMPTY = "申请授信时小贷系统返回策略结果中额度为空!";


    /**
     * 授信查询
     */
    public static final String ERROR_MSG_BY_QUERY_CREDIT_RESP_EMPTY = "查询授信结果时小贷系统返回结果为空!";
    public static final String EXCEPTION_MSG_BY_QUERY_CREDIT_RESULT = "查询授信结果异常";
    public static final String FAILED_MSG_BY_QUERY_CREDIT_RESULT = "查询授信结果时小贷系统返回结果失败";

    /**
     * 借款申请
     */
    public static final String EXCEPTION_MSG_BY_CREDIT_FRONT = "调用征信前置放款申请异常";
    public static final String ERROR_MSG_BY_CREDIT_FRONT = "调用征信前置放款申请返回失败";
    public static final String ERROR_MSG_BY_APPLY_LEND_CREDIT_FRONT_EMPTY = "借款申请请求扩展字段缺失";
    public static final String EXCEPTION_MSG_BY_QUERY_LEND_RESULT = "查询借款结果异常,业务模式为%s";
    public static final String EXCEPTION_MSG_BY_QUERY_LEND_RESULT_EMPTY = "查询借款小贷系统返回结果为空";

    /**
     * 查询放款结果
     */
    public static final String ERROR_MSG_BY_QUERY_LEND_RESP_EMPTY = "放款结果查询征信前置返回结果为空!";
    public static final String ERROR_MSG_BY_QUERY_LEND_RESP_FAILD = "放款结果查询征信前置返回失败!";
    public static final String ERROR_MSG_BY_QUERY_LEND_RESP_UNKNOWN = "放款结果未知";
    public static final String ERROR_MSG_BY_NOT_FOUND_ORDER = "未找到订单";

}
