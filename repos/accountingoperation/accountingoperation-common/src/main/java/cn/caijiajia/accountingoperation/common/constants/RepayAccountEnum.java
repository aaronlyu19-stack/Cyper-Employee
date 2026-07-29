package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : wangzhicheng
 * @create 2023/3/2 10:55 AM
 */

@AllArgsConstructor
@Getter
public enum RepayAccountEnum {
    SHUHE_CMB_ACCOUNT("招行(0402)_数禾"),
    SHUHE_CMB_0109("招行(0109)_数禾"),
    CMB_ACCOUNT("");

    private String desc;
}
