package cn.caijiajia.accountingoperation.common.constants.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : wangzhicheng
 * @create 2023/2/3 11:30 AM
 */
@Getter
@AllArgsConstructor
public enum ManualDeductTypeEnum {

    MANUAL_DEDUCT("人工扣款"),

    BATCH_MANUAL_DEDUCT("批量扣款");

    private String desc;
}
