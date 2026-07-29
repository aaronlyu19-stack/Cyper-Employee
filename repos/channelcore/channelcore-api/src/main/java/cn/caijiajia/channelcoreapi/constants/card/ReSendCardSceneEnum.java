package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 重新发验证码场景
 *
 * @author liuchenglong
 * @date 2025-04-15 11:50
 */
@Getter
@AllArgsConstructor
public enum ReSendCardSceneEnum {
    /**
     * 借款
     */
    LEND,
    /**
     * 还款
     */
    REPAY
}
