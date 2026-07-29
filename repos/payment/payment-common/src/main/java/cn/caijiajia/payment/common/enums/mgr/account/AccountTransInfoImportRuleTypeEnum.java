package cn.caijiajia.payment.common.enums.mgr.account;

import lombok.Getter;

/**
 * 账户交易明细导入规则类型
 */
@Getter
public enum AccountTransInfoImportRuleTypeEnum {

    BANK("BANK", "银行流水"),
    ;
    private String code;
    private String desc;

    AccountTransInfoImportRuleTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AccountTransInfoImportRuleTypeEnum getByCode(String code) {
        for (AccountTransInfoImportRuleTypeEnum accountTransInfoImportRuleTypeEnum : AccountTransInfoImportRuleTypeEnum.values()) {
            if (accountTransInfoImportRuleTypeEnum.getCode().equals(code)) {
                return accountTransInfoImportRuleTypeEnum;
            }
        }
        return null;
    }
}
