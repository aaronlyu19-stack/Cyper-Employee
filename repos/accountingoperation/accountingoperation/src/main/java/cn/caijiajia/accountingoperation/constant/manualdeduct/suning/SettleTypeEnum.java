package cn.caijiajia.accountingoperation.constant.manualdeduct.suning;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 人工扣款结果状态
 */
@Getter
@AllArgsConstructor
public enum SettleTypeEnum {
    EARLY_SETTLE("提前结清"),
    CURRENT_SETTLE("当期结清");

    private String desc;
}
