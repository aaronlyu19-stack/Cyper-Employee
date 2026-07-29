package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @description: 入账单类型
 * @author: wuqingwu
 * @create: 2024/04/09 19:33
 */
public enum IncomeBillTypeEnum {
    TO_FUND("资账"),
    TO_LOAN("客账");

    @Getter
    private String caption;

    IncomeBillTypeEnum (String caption) {
        this.caption = caption;
    }
}
