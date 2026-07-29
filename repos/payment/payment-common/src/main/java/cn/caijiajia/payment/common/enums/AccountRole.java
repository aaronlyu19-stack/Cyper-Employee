package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * 账户角色
 *
 * @author: wuqingwu
 * @create: 2025/05/06 10:45
 */
@Getter
public enum AccountRole {

    PLATFORM_ACCOUNT("平台方账户"),
    OPERATE_ACCOUNT( "运营账户"),
    SETTLEMENT_ACCOUNT( "清分专户"),
    GUARANTEE_ACCOUNT( "担保方账户"),
    FUND_ACCOUNT( "资金方账户"),
    ;

    private String desc;

    AccountRole(String desc) {
        this.desc = desc;
    }
}
