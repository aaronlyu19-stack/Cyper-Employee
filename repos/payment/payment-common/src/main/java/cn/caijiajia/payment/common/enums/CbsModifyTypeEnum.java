package cn.caijiajia.payment.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * CBS联行号变更类别枚举
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@AllArgsConstructor
public enum CbsModifyTypeEnum {

    /**
     * 新增
     */
    I("I", "新增"),

    /**
     * 更新
     */
    U("U", "更新"),

    /**
     * 作废
     */
    D("D", "作废");

    /**
     * 变更类别代码（I-新增，U-更新，D-作废）
     */
    private final String code;

    /**
     * 变更类别描述
     */
    private final String description;

    /**
     * 根据代码获取枚举
     *
     * @param code 变更类别代码（I-新增/U-更新/D-作废）
     * @return 对应的枚举值，如果代码为null或不匹配则返回null
     */
    public static CbsModifyTypeEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (CbsModifyTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
