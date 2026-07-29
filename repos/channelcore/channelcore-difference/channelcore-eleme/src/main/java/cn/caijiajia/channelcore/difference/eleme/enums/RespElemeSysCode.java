package cn.caijiajia.channelcore.difference.eleme.enums;

public enum RespElemeSysCode {

    SUCCESS("200", "响应成功"),
    FAIL("1001", "响应失败");


    /**
     * 响应码
     **/
    private String code;
    /**
     * 描述
     **/
    private String msg;

    private RespElemeSysCode(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

}
