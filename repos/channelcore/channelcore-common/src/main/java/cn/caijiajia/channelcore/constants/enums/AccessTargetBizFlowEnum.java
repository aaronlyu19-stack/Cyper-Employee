package cn.caijiajia.channelcore.constants.enums;

public enum AccessTargetBizFlowEnum {

	
	ACC_RULE_NOT_REAL ("RULE_NOT_REAL_001" ,"用户未实名") ,
	
	ACC_RULE_NOT_REPEAT_APPLY_MOBILE ("RULE_NOT_REPEAT_APPLY_MOBILE","用户未更换手机号进件") , //已实名用户更换手机号重复进件
	
	ACC_RULE_NOT_REPEAT_APPLY_IDCARD ("RULE_NOT_REPEAT_APPLY_IDCARD","用户未更换身份证进件") , //已实名用户更换身份证重复进件
	
	ACC_RULE_NOT_REGISTER ("RULE_NOT_REGISTER_001","用户未注册") ,
	
	ACC_RULE_NOT_API_LOCAL_APPLY ("RULE_NOT_API_LOCAL_APPLY","API本地未进件"),

	ACC_RULE_NOT_USER_CONTROL_CODE("RULE_NOT_USER_CONTROL_CODE" ,"用户未被管制") ,

	ACC_RULE_NOT_USER_FREEZE ("RULE_NOT_USER_FREEZE","用户未冻结") ,

	ACC_RULE_NOT_USER_LOGOUT ("RULE_NOT_USER_LOGOUT","用户未注销"),

	ACC_RULE_NOT_USER_ORDER_OVERDUE ("RULE_NOT_USER_ORDER_OVERDUE","用户未有逾期订单"),

	;
	
	AccessTargetBizFlowEnum (String targetKey, String targetMsg) {
        this.targetKey = targetKey;
        this.targetMsg = targetMsg;
    }

	/** 撞库标签Key **/
	private String targetKey ;
	/** 撞库标签描述 **/
	private String targetMsg ;

	public String getTargetKey() {
		return targetKey;
	}

	public String getTargetMsg() {
		return targetMsg;
	}

	
	
}
