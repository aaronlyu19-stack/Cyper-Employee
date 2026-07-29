package cn.caijiajia.channelcore.difference.ppd.enums;

public enum RespPPdSysCode {

	SUCCESS                             	(200,"成功") ,
	
	ERROR_500                               (500,"服务端异常") ,
	
	ERROR_400                               (400,"客户端异常") ,
	
	;
	
	/** 响应码 **/
    private int code;
    /** 描述 **/
    private String msg;
    
    private RespPPdSysCode (int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

	public int getCode() {
		return code;
	}

	public String getMsg() {
		return msg;
	}

}
