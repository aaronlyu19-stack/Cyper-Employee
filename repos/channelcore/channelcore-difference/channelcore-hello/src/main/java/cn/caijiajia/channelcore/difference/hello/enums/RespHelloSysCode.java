package cn.caijiajia.channelcore.difference.hello.enums;

public enum RespHelloSysCode {
	SUCCESS                             	(0,"成功") ,
	ERROR_1                                 (1,"客户端参数异常") ,
	ERROR_2                                 (2,"服务端异常") ,

	;
	
	/** 响应码 **/
    private int code;
    /** 描述 **/
    private String msg;
    
    private RespHelloSysCode(int code, String msg) {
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
