package cn.caijiajia.channelcore.constants.enums;

public enum TradeBatchFileTransfer {

	I("I","输入"),O("O","输出");
	
	private String code ;
	
	private String msg ;

	TradeBatchFileTransfer(String code , String msg) {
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
