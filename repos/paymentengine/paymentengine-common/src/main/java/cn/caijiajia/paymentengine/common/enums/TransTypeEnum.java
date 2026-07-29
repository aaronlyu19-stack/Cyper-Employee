package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/03 09:39
 */
public enum TransTypeEnum {

    /**
     * TransTypeEnum
     */
    BIND_CARD("绑卡"),
    UNBIND_CARD("解绑"),
    DEFAULT_CARD("设置默认卡"),
    PARTNER_BIND_CARD("合作方绑卡"),
    ;

    @Getter
    private String caption;

    TransTypeEnum(String caption) {
        this.caption = caption;
    }
}
