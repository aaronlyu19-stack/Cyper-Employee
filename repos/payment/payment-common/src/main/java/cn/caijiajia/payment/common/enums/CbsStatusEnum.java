package cn.caijiajia.payment.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * CBS联行号状态枚举
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@AllArgsConstructor
public enum CbsStatusEnum {

    /**
     * 正常
     */
    A("A", "正常"),

    /**
     * 异常
     */
    I("I", "异常");

    /**
     * 状态代码（A-正常，I-异常）
     */
    private final String code;

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 根据代码获取枚举
     *
     * @param code 状态代码（A-正常，其他-异常）
     * @return 对应的枚举值，如果代码为null则返回null，默认A为正常，其他都是异常
     */
    public static CbsStatusEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (CbsStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        // 默认A为正常，其他都是异常
        return "A".equals(code) ? A : I;
    }
}
