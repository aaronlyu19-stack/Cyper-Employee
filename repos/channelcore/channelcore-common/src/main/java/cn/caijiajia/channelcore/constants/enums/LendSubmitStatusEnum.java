package cn.caijiajia.channelcore.constants.enums;

import java.util.List;
import org.assertj.core.util.Lists;
import lombok.Getter;

@Getter
public enum LendSubmitStatusEnum {

	INIT       ("提交成功"),
	PROCESSING       ("提交处理中"),
	FAIL     ("处理失败"),
	SUBMIT_SUCCESS       ("提交审核成功"),
	SUBMIT_FAILURE       ("提交审核失败"),


	AUDITING       ("审核中"),
	ACCEPTED  ("审核通过"),
	DENIED  ("审核拒绝"),

	LENDING("放款中"),
	LEND_FAILED("放款失败"),
	LEND_SUCCESS("放款成功"),
	EXCEPTION("下游异常");

    private String desc;

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	private LendSubmitStatusEnum(String desc) {
		this.desc = desc;
	}

	public static List<String> getHandlingStatus() {
		return Lists.newArrayList(INIT.name(), PROCESSING.name(), SUBMIT_SUCCESS.name(), AUDITING.name(), ACCEPTED.name(), LENDING.name());
	}

	public static boolean isAuditingFinalStatus(LendSubmitStatusEnum lendSubmitStatusEnum) {
		return lendSubmitStatusEnum == DENIED;
	}

	public static boolean isLendFinalStatus(LendSubmitStatusEnum lendSubmitStatusEnum) {
		return lendSubmitStatusEnum == LEND_SUCCESS || lendSubmitStatusEnum == LEND_FAILED;
	}

	public static boolean needRetry(LendSubmitStatusEnum lendSubmitStatusEnum) {
		return lendSubmitStatusEnum == LendSubmitStatusEnum.SUBMIT_SUCCESS;
	}

	public static List<LendSubmitStatusEnum> beforeAuditingStatus() {
		return Lists.newArrayList(INIT, PROCESSING, SUBMIT_SUCCESS);
	}

	public static List<LendSubmitStatusEnum> lendFailStatus() {
		return Lists.newArrayList(FAIL, SUBMIT_FAILURE, DENIED, LEND_FAILED);
	}
	public static List<LendSubmitStatusEnum> auditingStatus() {
		return Lists.newArrayList(AUDITING, ACCEPTED, DENIED);
	}
}
