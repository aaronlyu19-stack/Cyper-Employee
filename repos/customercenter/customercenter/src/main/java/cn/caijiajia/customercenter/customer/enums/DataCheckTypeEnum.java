package cn.caijiajia.customercenter.customer.enums;

import lombok.Getter;

/**
 * 数据校验类型
 *
 * @author 付晓飞
 * @date 2025/3/31 14:58
 */
@Getter
public enum DataCheckTypeEnum {

    // 主数据
    MAIN("main","主数据"),
    ;

    DataCheckTypeEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    /**
     * 校验类型
     */
    private final String type;

    /**
     * 校验类型描述
     */
    private final String desc;
}
