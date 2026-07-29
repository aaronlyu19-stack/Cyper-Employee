package cn.caijiajia.channelcoreapi.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借款校验状态
 *
 * @author liuchenglong
 * @date 2025-02-14 16:57
 */
@Getter
@AllArgsConstructor
public enum LendCheckStatus {
    /**
     * 检查通过
     */
    P("检查通过"),
    /**
     * 检查拒绝
     */
    R("检查拒绝"),
    ;

    /**
     * 秒速
     */
    private final String message;
}
