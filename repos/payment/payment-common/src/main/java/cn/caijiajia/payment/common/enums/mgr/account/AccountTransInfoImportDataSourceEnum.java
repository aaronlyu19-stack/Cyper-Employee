package cn.caijiajia.payment.common.enums.mgr.account;

import lombok.Getter;

/**
 * 账户交易明细数据源
 */
@Getter
public enum AccountTransInfoImportDataSourceEnum {

    OFF_LINE("offLine", "线下"),
    ON_LINE("onLine", "线上"),
    ;
    private String code;
    private String desc;

    AccountTransInfoImportDataSourceEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
