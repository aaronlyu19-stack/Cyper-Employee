package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * 是否标识
 *
 * @author: wuqingwu
 * @create: 2025/05/16 14:13
 */
@Getter
public enum Indicator {
//Y/N标识，可用于任一场景
//accountDesc 账户描述。此处用于启禁用的标识。可以按需增加
    /**
     * 是,
     */
    Y("Y","启用"),
    /**
     * 否
     */
    N("N","禁用"),
    ;

    /**
     * 枚举code
     */
    private String code;

    /**
     * 描述
     */
    private String accountDesc;

    Indicator(String code,String accountDesc) {
        this.code = code;
        this.accountDesc = accountDesc;
    }
}
