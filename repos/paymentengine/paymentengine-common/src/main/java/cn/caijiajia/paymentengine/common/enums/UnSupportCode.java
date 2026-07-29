package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/17 11:17
 */
public enum UnSupportCode {

    BANK_NOT_SUPPORT("资方不支持"),
    NON_PERSONAL_CARD("非本人卡");

    @Getter
    private String caption;

    UnSupportCode(String caption) {
        this.caption = caption;
    }
}
