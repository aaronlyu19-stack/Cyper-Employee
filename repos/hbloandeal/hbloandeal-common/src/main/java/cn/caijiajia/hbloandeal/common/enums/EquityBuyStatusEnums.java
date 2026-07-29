package cn.caijiajia.hbloandeal.common.enums;

import lombok.Getter;

/**
 * 权益购买状态枚举
 *
 * @author: 黄昊
 * @date: 2025/7/16 6:43 PM
 */
@Getter
public enum EquityBuyStatusEnums {

    ALLOW_BUY("允许购买"), CANT_BUY("不能购买");

    private final String desc;

    EquityBuyStatusEnums(String desc) {
        this.desc = desc;
    }
}
