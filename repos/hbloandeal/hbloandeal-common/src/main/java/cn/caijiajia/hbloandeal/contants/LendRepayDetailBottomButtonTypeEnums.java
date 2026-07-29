package cn.caijiajia.hbloandeal.contants;

import lombok.Getter;

/**
 * 借款详情页底部按钮枚举
 *
 * @author hh～～
 * @date 2024-02-01 14:56
 */
public enum LendRepayDetailBottomButtonTypeEnums {
    EARLY_REPAY("提前还款"),
    CUSTOMER("联系客服"),
    REPAY_PROCESSING("还款处理中"),
    NEGOTIATE_REPAY("查看协商还款计划"),
    SOLD_REPAY("前往合作机构处理"),
    SOLD_QUERY("前往合作机构查询");

    @Getter
    private String buttonName;

    LendRepayDetailBottomButtonTypeEnums(String buttonName) {
        this.buttonName = buttonName;
    }
}
