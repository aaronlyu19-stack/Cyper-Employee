package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 银行流水备注类型枚举
 * create by fuxiaofei
 * at 2021/9/9 3:02 下午
 */
@Getter
@AllArgsConstructor
public enum MatchRemarkTypeEnum {

    PHONE("PHONE", "手机号"),
    UID("UID", "uid"),
    CUSTOMER_NO("CUSTOMER_NO", "客户号"),
    DEFAULT("DEFAULT", "初始化")
    ;
    /**
     * code
     */
    private String code;

    /**
     * 描述
     */
    private String des;

    public static MatchRemarkTypeEnum getByCode(String code) {
        for (MatchRemarkTypeEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }

}
