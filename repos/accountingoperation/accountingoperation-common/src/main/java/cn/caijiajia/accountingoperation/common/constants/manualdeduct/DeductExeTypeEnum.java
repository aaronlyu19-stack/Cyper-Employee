package cn.caijiajia.accountingoperation.common.constants.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/12 14:56
 */
@AllArgsConstructor
@Getter
public enum DeductExeTypeEnum {
    DEDUCT_ALL("1","全部扣款"),
    STOP_ON_DEDUCT_SUCCESS("2","成功停止"),
    STOP_ON_DEDUCT_FAIL("3","失败停止");


    private String code;
    private String desc;
}
