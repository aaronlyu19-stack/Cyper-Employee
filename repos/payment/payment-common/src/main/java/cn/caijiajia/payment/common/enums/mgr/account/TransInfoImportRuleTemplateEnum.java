package cn.caijiajia.payment.common.enums.mgr.account;

import lombok.Getter;

@Getter
public enum TransInfoImportRuleTemplateEnum {

    BANK_CARD_NO("bankCardNo", "*银行账号", "银行账号"),
    BANK_TRANSACTION_DATE("bankTransactionDate", "*银行交易日", "银行交易日"),
    BANK_SERIAL_NUMBER_SORT("bankSerialNumberSort", "*银行交易流水顺序（升序/降序）", "银行交易流水顺序（升序/降序）"),
    BANK_SERIAL_NUMBER("bankSerialNumber", "*银行交易流水号", "银行交易流水号"),
    INCURRED_AMOUNT("incurredAmount", "*发生额", "发生额"),
    LOAN_TYPE("loanType", "*借贷类型", "借贷类型"),
    ACCOUNT_BALANCE("accountBalance", "*交易后余额", "交易后余额"),
    PURPOSE("purpose", "用途", "用途"),
    DIGEST("digest", "摘要", "摘要"),
    OPPOSITE_ACCOUNT("oppositeAccount", "对方账号", "对方账号"),
    OPPOSITE_NAME("oppositeName", "对方户名", "对方户名"),
    OPPOSITE_OPENING_BANK("oppositeOpeningBank", "对方开户行", "对方开户行"),
    VALUE_DATE("valueDate", "起息日", "起息日"),
    TRANSACTION_CODE("transactionCode", "交易代码", "交易代码"),
    CURRENCY("currency", "币种", "币种"),
    ;

    /**
     * 字段名称
     */
    private String fieldCode;
    /**
     * 模版文件中名称
     */
    private String templateFieldName;
    /**
     * 描述
     */
    private String desc;

    TransInfoImportRuleTemplateEnum(String fieldCode, String templateFieldName, String desc) {
        this.fieldCode = fieldCode;
        this.templateFieldName = templateFieldName;
        this.desc = desc;
    }

    public static TransInfoImportRuleTemplateEnum getByTemplateFieldName(String templateFieldName) {
        for (TransInfoImportRuleTemplateEnum transInfoImportRuleTemplateEnum : TransInfoImportRuleTemplateEnum.values()) {
            if (transInfoImportRuleTemplateEnum.getTemplateFieldName().equals(templateFieldName)) {
                return transInfoImportRuleTemplateEnum;
            }
        }
        return null;
    }
}
