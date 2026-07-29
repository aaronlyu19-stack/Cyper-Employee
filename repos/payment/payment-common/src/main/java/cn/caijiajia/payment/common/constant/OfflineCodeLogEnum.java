package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * 待下线代码统计
 *
 * @date 2021-12-23 16:48
 */
@Getter
public enum OfflineCodeLogEnum {

    PRE_VALIDATION_CARD_INTERFACE("Offline code preValidationCard", "预签约接口V1", "controller"),

    MERCH_PAY_V2_PAYMENTTRANS_SERVICE("Offline code merchPay PaymentTransService merchPay", "代付接口", "service"),

    USER_PAY_SERVICE_DOUSERPAYV2("Offline code userpay doUserPayV2", "代收", "service"),

    USER_PAY_PROCESS_300100("Offline code userpay 300100", "代收", "bizflow"),

    USER_PAY_PROCESS_300101("Offline code userpay 300101", "代收", "bizflow"),
    ;

    /**
     * 日志标识
     */
    private String logFlag;

    /**
     * 功能描述
     */
    private String desc;

    /**
     * 代码类型，接口，方法，代码块
     */
    private String codeType;

    OfflineCodeLogEnum(String logFlag, String desc, String codeType) {
        this.logFlag = logFlag;
        this.desc = desc;
        this.codeType = codeType;
    }
}
