package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum AccountTypeV2Enum {

    PAY_CHANNEL("PAY_CHANNEL", "100", "支付渠道"),
    BANK("BANK", "200", "银行账户"),
    ACCOUNT_BOOK("ACCOUNT_BOOK", "300", "账簿"),
    ELECTRONIC_ACCOUNT("ELECTRONIC_ACCOUNT", "400", "电子账户"),



    ;

    private String code;
    private String accountIdPre;
    private String desc;

    AccountTypeV2Enum(String code, String accountIdPre, String desc) {
        this.code = code;
        this.accountIdPre = accountIdPre;
        this.desc = desc;
    }

}
