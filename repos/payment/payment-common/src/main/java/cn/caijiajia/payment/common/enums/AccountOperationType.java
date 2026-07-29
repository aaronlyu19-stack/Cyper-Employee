package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * 账户操作类型
 *
 * @author: wuqingwu
 * @create: 2025/08/21 16:16
 */
@Getter
public enum AccountOperationType {
    OPEN_ACCOUNT("开户"),
    EDIT_ACCOUNT( "修改账户"),
    ENABLE_ACCOUNT( "启用账户"),
    DISABLE_ACCOUNT( "停用账户"),
    ;

    private String desc;

    AccountOperationType(String desc) {
        this.desc = desc;
    }
}
