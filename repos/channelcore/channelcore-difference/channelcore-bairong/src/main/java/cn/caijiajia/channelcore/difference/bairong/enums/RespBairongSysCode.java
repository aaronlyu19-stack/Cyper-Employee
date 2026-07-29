package cn.caijiajia.channelcore.difference.bairong.enums;

public enum RespBairongSysCode {

    SUCCESS(0, "调用成功"),
    ERROR_API(10001, "内部错误，接口调用失败"),
    ERROR_PARAM(10003, "参数错误"),
    ERROR_SIGN(10004, "签名错误"),

    BIND_CARD_STATUS_SUCCESS(3001,"绑卡成功"),
    BIND_CARD_STATUS_SEND_SUCCESS(3002,"验证码发送成功"),
    BIND_CARD_STATUS_FAILURED(3003,"绑卡失败");



    /**
     * 响应码
     **/
    private Integer code;
    /**
     * 描述
     **/
    private String msg;

    private RespBairongSysCode(Integer code, String msg) {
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
