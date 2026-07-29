package cn.caijiajia.channelcore.difference.tckj.constants.access;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 撞库时用户授信状态
 * 1=简化流程（跳过授信） 0=正常流程（需要授信）
 * 存量用户返回1
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum AccessCreditStatus {

    /**
     * 简化流程（跳过授信）
     */
    SIMPLE(1),
    /**
     * 正常流程（需要授信）
     */
    NORMAL(0);

    private final Integer code;
}
