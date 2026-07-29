package cn.caijiajia.channelcore.difference.zhongan.enums;

public enum RespZhonganSysCode {

    SUCCESS("0000", "响应成功"),
    FAIL(null, "响应失败"),
    SERVICE_FAIL("0001", "业务处理失败");


    /**
     * 响应码
     **/
    private String code;
    /**
     * 描述
     **/
    private String msg;

    private RespZhonganSysCode(String code, String msg) {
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
