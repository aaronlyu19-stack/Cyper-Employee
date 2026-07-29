package cn.caijiajia.channelcore.difference.bairong.enums;

public enum BairongLoanPurposeEnum {

	CODE_70001("70001","购买原材料"),CODE_70002("70002","进货"),CODE_70003("70003","购买设备"),CODE_70004("70004","购买家具或家电"),
	CODE_70005("70005","教育学习"),CODE_70006("70006","个人或家庭消费"),CODE_70007("70007","资金周转"),CODE_70010("70010","其他"),
	CODE_70011("70011","装修"),CODE_70012("70012","旅游"),CODE_70013("70013","婚庆"),CODE_70014("70014","健康医疗")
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



	private BairongLoanPurposeEnum(String code, String desc) {
		this.code = code;
		this.desc = desc;
	}
}
