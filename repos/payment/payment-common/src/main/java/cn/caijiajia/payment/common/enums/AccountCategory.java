package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * 账户类别
 *
 * @author: wuqingwu
 * @create: 2025/05/07 13:52
 */
@Getter
public enum AccountCategory {
    /**
     * 苏商
     */
    SMBPAYCL("苏商清分"),
    ;

    private String desc;

    AccountCategory(String desc) {
        this.desc = desc;
    }
}
