package cn.caijiajia.accountingoperation.constant.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 人工扣款结果状态
 */
@Getter
@AllArgsConstructor
public enum DeductTagEnum {
    A("结清查询"),
    O("逾期查询");

    private String desc;
}
