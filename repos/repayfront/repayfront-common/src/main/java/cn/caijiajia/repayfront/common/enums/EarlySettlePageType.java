package cn.caijiajia.repayfront.common.enums;

import lombok.Getter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/20 14:08
 */
public enum EarlySettlePageType {
    NONE_SHOW("不展示结清挽留页"),
    NONE_REBATE_SHOW("展示无优惠结清挽留页"),
    ORDER_REBATE_SHOW("展示整笔订单优惠失效金额结清挽留页"),
    ACTUAL_REBATE_SHOW("展示实际优惠失效金额结清挽留页");

    @Getter
    private String caption;

    EarlySettlePageType(String caption) {
        this.caption = caption;
    }

}
