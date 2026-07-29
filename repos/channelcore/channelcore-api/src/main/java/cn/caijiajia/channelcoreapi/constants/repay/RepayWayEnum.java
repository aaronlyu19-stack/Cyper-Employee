package cn.caijiajia.channelcoreapi.constants.repay;

import lombok.Getter;

/**
 * 还款校验场景
 *
 * @author: wuqingwu
 * @create: 2025/02/11 16:35
 */
public enum RepayWayEnum {


    AUTO_DEDUCT("自动批扣"),
    MANUAL_REPAY("主动还款"),
    MANUAL_DEDUCT("人工扣款"),
    AO_OFFLINE("(数禾对公)线下还款");

    @Getter
    private String caption;

    RepayWayEnum(String caption) {
        this.caption = caption;
    }
}
