package cn.caijiajia.lendfacade.common.constans;

import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;

public enum ErrorCode implements IErrorRepCode {

    /**
     * errorCode
     */
    SYSTEM_ERROR(99999, "系统异常"),
    REQUEST_PARAMS_ERROR(900001, "传入参数异常"),
    GET_ACCOUNT_TYPE_BY_PRODUCTCD(900002, "根据productCd获取账户出错"),
    QUERY_ACCOUNT_LIMIT_ERROR(900003, "用户没有对应额度账户"),
    USER_AVAILABLE_NOT_ENOUGH(900004, "用户可用额度不足"),
    USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT(900005, "用户可用额度小于最小借款额且有非API_ASSET再借订单"),
    USER_AVAILABLE_LESS_MIN_AMOUNT_NO_LENDING_ORDERS(900006, "用户可用额度小于最小借款额"),
    CUSTOMER_STRATEGY_NO_CONFIG(900007, "没有找到借款营销方案的配置"),
    USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT_AND_CUSTOMER_MORE_MIN_LOAN_HAVE_API(102014085, "用户可用额度小于最小借款额且有非API_ASSET再借订单且对客可用额度大于等于借款方案最小借款额度"),
    USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT_AND_CUSTOMER_MORE_MIN_LOAN(102014086, "用户可用额度小于最小借款额且对客可用额度大于等于借款方案最小借款额度"),
    LIMIT_ACCOUNT_REVIEW_ERROR(900008, "额度重审被拒")
    ;

    private int code;
    private String msg;

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }

    ErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

}
