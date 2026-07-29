package cn.caijiajia.channelcore.service.consts;

public enum  SubmitStatusEnum {

	INIT       ("提交初始化"),
	SUBMITING       ("提交处理中"),
    SUBMIT_SUCCESS  ("提交成功"),
    SUBMIT_FAIL     ("提交失败");

    private String desc;

	public String getDesc() {
		return desc;
	}
	
	public void setDesc(String desc) {
		this.desc = desc;
	}

	private SubmitStatusEnum(String desc) {
		this.desc = desc;
	}
	
}
