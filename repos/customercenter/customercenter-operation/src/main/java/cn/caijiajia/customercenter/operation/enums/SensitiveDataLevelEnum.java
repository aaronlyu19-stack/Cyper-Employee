package cn.caijiajia.customercenter.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：敏感数据分级枚举
 *
 * @author 刘豪
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum SensitiveDataLevelEnum {
    /**
     * 敏感数据分级枚举
     */
    SENSITIVE_LEVEL_L3("L3", "L3"),

    SENSITIVE_LEVEL_L4("L4", "L4"),
    ;


    private final String code;
    private final String desc;


}
