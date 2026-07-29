package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设置默认卡的类型
 *
 * @author 黄士民
 * @date 2025/2/24 14:22
 */
@Getter
@AllArgsConstructor
public enum DefaultCardType {

    LEND("默认借款卡"),
    REPAY("默认还款卡"),

    ;

    private String desc;
}
