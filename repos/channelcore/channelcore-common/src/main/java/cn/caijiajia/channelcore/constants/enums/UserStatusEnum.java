package cn.caijiajia.channelcore.constants.enums;

/**
 * <strong>用户中心状态枚举值</strong>
 * 
 */
public enum UserStatusEnum {

	CLOSED("注销") , CHANGE_MOBILE("变更手机号") , BLOCKED("管制") , AUDITING("审核中")
	;
	
	private String desc ;
	
	private UserStatusEnum(String desc) {
		this.desc = desc;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}
}
