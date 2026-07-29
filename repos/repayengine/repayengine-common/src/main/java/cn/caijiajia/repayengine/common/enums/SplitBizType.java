package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * 分账业务类型
 *
 * @author: wuqingwu
 * @create: 2026/01/28
 */
public enum SplitBizType {
    /**
     * 默认算法
     */
    DEFAULT("DEFAULT", "默认算法"),
    /**
     * AMC算法
     */
    AMC("AMC", "AMC算法");

    @Getter
    private final String code;

    @Getter
    private final String desc;

    SplitBizType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
