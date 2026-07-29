package cn.caijiajia.channelcore.difference.tckj.constants.contract;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 是否强制阅读
 * 0：默认不强制；1:强制用户阅读
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum ContractForceRead {
    /**
     * 强制用户阅读
     */
    FORCE(1),
    /**
     * 默认不强制
     */
    NOT_FORCE(0),

    ;
    private final Integer code;
}
