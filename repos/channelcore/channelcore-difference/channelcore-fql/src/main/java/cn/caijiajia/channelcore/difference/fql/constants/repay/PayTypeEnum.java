package cn.caijiajia.channelcore.difference.fql.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/3/30 13:49
 */
@Getter
@AllArgsConstructor
public enum PayTypeEnum {
    MANUAL(1, "主动还款"),

    DEDUCT(2, "被动代扣"),

    OFFLINE(3, "线下还款"),

    ;
    private final Integer code;
    private final String msg;
}
