package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 绑卡场景
 *
 * @author 黄士民
 * @date 2025/1/18 15:29
 */
@Getter
@AllArgsConstructor
public enum BindCardScene {

    /**
     * 绑卡
     */
    BIND_CARD_AGREEMENT("绑卡协议"),
    BIND_CARD("绑卡"),
    LEND("借款"),
    PRE_LEND("预借款"),
    REPAY("还款"),

    ;

    private final String desc;

    /**
     * 是否是借款或还款
     *
     * @param bindScene 绑卡场景
     * @return boolean
     */
    public static boolean isLendOrRepay(BindCardScene bindScene) {
        return LEND.equals(bindScene) || REPAY.equals(bindScene);
    }
}
