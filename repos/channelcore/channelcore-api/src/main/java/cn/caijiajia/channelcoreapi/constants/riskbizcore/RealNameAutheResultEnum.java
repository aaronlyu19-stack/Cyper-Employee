package cn.caijiajia.channelcoreapi.constants.riskbizcore;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 实名认证结果枚举
 *
 * @author liuchenglong
 * @date 2025-08-13 16:23
 */
@Getter
@AllArgsConstructor
public enum RealNameAutheResultEnum {

    /**
     * 审核中
     */
    AUDIT,

    /**
     * 通过
     */
    PASS,

    /**
     * 拒绝
     */
    REJECT,

    /**
     * 进入人工
     */
    MANUAL
}
