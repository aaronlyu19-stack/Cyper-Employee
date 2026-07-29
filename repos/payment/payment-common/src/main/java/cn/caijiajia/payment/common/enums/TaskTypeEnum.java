package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum TaskTypeEnum {
    ACCOUNT_TRANS_INFO_SYNC("ACCOUNT_TRANS_INFO_SYNC", "账户交易信息同步"),

    ACCOUNT_ELECTRONIC_BILL_INFO_SYNC("ACCOUNT_ELECTRONIC_BILL_INFO_SYNC", "账户交易回执单信息同步"),

    ACCOUNT_BALANCE_INFO_SYNC("ACCOUNT_BALANCE_INFO_SYNC", "账户历史余额信息同步"),

    ACCOUNT_BALANCE_INFO_SYNC_CURRENT("ACCOUNT_BALANCE_INFO_SYNC_CURRENT", "账户当前余额信息同步"),
    ;

    private String code;

    private String desc;

    TaskTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
