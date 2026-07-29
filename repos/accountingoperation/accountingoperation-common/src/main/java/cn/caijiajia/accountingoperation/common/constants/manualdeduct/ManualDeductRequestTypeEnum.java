package cn.caijiajia.accountingoperation.common.constants.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/3 11:45
 */
@Getter
@AllArgsConstructor
public enum ManualDeductRequestTypeEnum {

    MANUAL_DEDUCT("人工扣款"),

    BATCH_MANUAL_DEDUCT("批量扣款");

    private String desc;

}
