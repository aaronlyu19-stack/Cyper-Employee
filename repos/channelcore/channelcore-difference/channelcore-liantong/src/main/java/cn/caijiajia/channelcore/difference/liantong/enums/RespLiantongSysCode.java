package cn.caijiajia.channelcore.difference.liantong.enums;

public enum RespLiantongSysCode {

    SUCCESS("0000", "响应成功"),
    FAIL("9999", "响应失败");


    /**
     * 响应码
     **/
    private String code;
    /**
     * 描述
     **/
    private String msg;

    private RespLiantongSysCode(String code, String msg) {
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
