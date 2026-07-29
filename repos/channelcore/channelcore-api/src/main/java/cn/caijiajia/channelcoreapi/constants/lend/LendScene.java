package cn.caijiajia.channelcoreapi.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借款场景枚举
 *
 * @author liuchenglong
 * @date 2025-06-25 19:59
 */
@Getter
@AllArgsConstructor
public enum LendScene {
    /**
     * 正常借款
     */
    LEND,
    /**
     * 预借款
     */
    PRE_LEND
}
