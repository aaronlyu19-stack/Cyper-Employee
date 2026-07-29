package cn.caijiajia.channelcore.constants.enums;

public enum TradeBatchProcessStatusEnum {

	R("R","初始化"),P("P","处理中"),S("S","处理成功"),F("F","处理失败");
	
	private String code ;
	
	private String msg ;

	TradeBatchProcessStatusEnum(String code , String msg) {
		this.code = code ;
		this.msg = msg ;
	} ;
	
	public String getCode() {
		return code;
	}


	public String getMsg() {
		return msg;
	}

	
	
}
