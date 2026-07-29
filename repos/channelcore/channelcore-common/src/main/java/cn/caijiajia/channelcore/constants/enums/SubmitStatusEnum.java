package cn.caijiajia.channelcore.constants.enums;

import org.assertj.core.util.Lists;

import java.util.List;

public enum SubmitStatusEnum {

	INIT       ("提交成功"),
	PROCESSING       ("提交处理中"),
	FAIL     ("处理失败"),
	SUBMIT_SUCCESS       ("提交审核成功"),
	SUBMIT_FAILURE       ("提交审核失败"),
	AUDITING       ("审核中"),
	ACCEPTED  ("审核通过"),
	DENIED  ("审核拒绝"),
	SYNC_SUCCESS("同步开户结果成功"),
	SYNC_FAILURE("同步开户结果失败"),

	EXCEPTION("异常");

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

	public static List<String> getHandlingStatus() {
		return Lists.newArrayList(INIT.name(), PROCESSING.name(), SUBMIT_SUCCESS.name(), AUDITING.name(), ACCEPTED.name());
	}

	public static boolean isAuditingFinalStatus(SubmitStatusEnum submitStatusEnum) {
		return submitStatusEnum == ACCEPTED || submitStatusEnum == DENIED;
	}


	public static List<SubmitStatusEnum> beforeAuditingStatus() {
		return Lists.newArrayList(INIT, PROCESSING, SUBMIT_SUCCESS);
	}
	
}
