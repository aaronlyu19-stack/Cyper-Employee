package cn.caijiajia.customercenter.customer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 补件数据是否隔离枚举
 *
 * @author 黄士民
 * @date 2024/7/3 14:24
 */
@Getter
@AllArgsConstructor
public enum DataIsolationFlagEnum {

    /**
     * 不隔离
     */
    NO_ISOLATION("不隔离"),

    /**
     * 隔离
     */
    ISOLATION("隔离");

    private String desc;
}
