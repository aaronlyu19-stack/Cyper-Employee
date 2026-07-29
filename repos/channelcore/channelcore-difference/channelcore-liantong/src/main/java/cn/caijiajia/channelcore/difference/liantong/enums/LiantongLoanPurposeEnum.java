package cn.caijiajia.channelcore.difference.liantong.enums;

public enum LiantongLoanPurposeEnum {

	CODE_1("1","日常消费"),CODE_2("2","装修"),CODE_3("3","旅游"),CODE_4("4","教育"),
	CODE_5("5","医疗")
	;
	private String code ;
	
	private String desc ;

	public String getCode() {
		return code;
	}

	void setCode(String code) {
		this.code = code;
	}

	public String getDesc() {
		return desc;
	}

	void setDesc(String desc) {
		this.desc = desc;
	}

	private LiantongLoanPurposeEnum(String code, String desc) {
		this.code = code;
		this.desc = desc;
	}
}