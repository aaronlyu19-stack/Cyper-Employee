package cn.caijiajia.channelcore.constants.channelfront;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 绑卡场景
 * @author wuxiaoxing
 * @date 2024/6/3 18:19
 */
@Getter
@AllArgsConstructor
public enum BindCardScene {
    CARD("绑卡"),
    LEND("借款"),
    REPAY("还款"),
    ;

    private String msg;
}
