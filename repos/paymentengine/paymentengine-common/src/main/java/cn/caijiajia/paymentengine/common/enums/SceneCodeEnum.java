package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description: 场景类型
 * @author: wuqingwu
 * @create: 2021/11/05 16:15
 */
public enum SceneCodeEnum {

    HB_OPEN("HB开户"),
    DCP_OPEN("DCP 开户"),
    APPLY("进件"),
    CREDIT("授信"),
    LEND("借款"),
    REPAY("还款"),
    RAISE_LIMIT("提额"),
    WALLET("我的银行卡"),
    DCP_STORY("DCP商城");

    @Getter
    private String caption;

    SceneCodeEnum(String caption) {
        this.caption = caption;
    }
}
