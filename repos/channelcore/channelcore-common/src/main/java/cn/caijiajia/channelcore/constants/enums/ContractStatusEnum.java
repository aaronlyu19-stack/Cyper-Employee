package cn.caijiajia.channelcore.constants.enums;

import lombok.Getter;

/**
 * @author xiayu
 */

@Getter
public enum ContractStatusEnum {

	NOT_SUBMIT        ("未提交"),
	PROCESSING       ("提交处理中"),
	SYNC_SUCCESS       ("协议同步成功"),
	SYNC_FAILURE       ("协议同步失败");

    private String desc;

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	ContractStatusEnum(String desc) {
		this.desc = desc;
	}

	public static boolean isLendFinalStatus(ContractStatusEnum contractStatusEnum) {
		return contractStatusEnum == SYNC_SUCCESS || contractStatusEnum == SYNC_FAILURE;
	}

	
}
