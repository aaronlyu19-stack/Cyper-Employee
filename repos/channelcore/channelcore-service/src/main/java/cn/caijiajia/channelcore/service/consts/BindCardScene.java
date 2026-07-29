package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 绑卡场景
 * 二次绑卡时使用
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/5
 */
@Getter
@AllArgsConstructor
public enum BindCardScene {

    /**
     * 借款绑卡
     */
    LEND_BIND_CARD(false),
    /**
     * 借款绑卡签约
     */
    LEND_CARD_SIGN(true),
    /**
     * 还款绑卡
     */
    REPAY_BIND_CARD(false),
    /**
     * 还款绑卡签约
     */
    REPAY_CARD_SIGN(true),
    ;

    private final boolean isSign;

    public static BindCardScene valueFrom(String scene) {
        return Arrays.stream(BindCardScene.values())
                .filter(bindCardScene -> bindCardScene.name().equals(scene))
                .findFirst()
                .orElse(null);
    }
}
