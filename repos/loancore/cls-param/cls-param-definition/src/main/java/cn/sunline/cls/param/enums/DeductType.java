package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 账户类型
 */
@EnumInfo({"AUTO_DEDUCT|批扣", "MANUAL_REPAY|主动还款", "MANUAL_DEDUCT_ALL|催收全额补扣", "MANUAL_PARTIAL_DEDUCT|催收部分扣款",
	"OFFLINE_REPAY|缴款补入账", "REFUND|退货"})
public enum DeductType {
	MANUAL_REPAY("主动还款", true), AUTO_DEDUCT("约定批扣", true), MANUAL_DEDUCT_ALL("催收全额补扣", true), MANUAL_PARTIAL_DEDUCT("催收部分扣款",
				true), OFFLINE_REPAY("缴款补入账", false), REFUND("退货", false);

private String desc;
private boolean isRepay;

private DeductType(String desc, boolean isRepay) {
	this.desc = desc;
	this.isRepay = isRepay;
}

public String getDesc() {
	return this.desc;
}

public boolean isRepay() {
	return this.isRepay;
}
}

