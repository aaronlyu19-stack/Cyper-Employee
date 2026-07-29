package cn.caijiajia.channelcore.difference.didi.enums;

public enum RespDidiSysCode {

    SUCCESS(10000, "成功"),
    ERROR(20000, "系统异常"),

    CREDIT_APPLY_FAIL(20351, "授信申请失败"),
    CREDIT_QUERY_FAIL(20312, "业务请求号不存在或请求未成功"),
    ORDER_NOT_EXIST(21501, "该身份信息下的贷款ID不存在")







    ;

    /**
     * 响应码
     **/
    private Integer code;
    /**
     * 描述
     **/
    private String msg;

    private RespDidiSysCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

}
