package cn.caijiajia.fundcore.enums.cert;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CertFilePlaceholderEnum {

    LOAN_RECEIPT_NO("loanReceiptNo"),
    STAGE_ORDER_NO("stageOrderNo"),
    TRANS_SERIAL("transSerial"),
    BIZ_SERIAL("bizSerial"),
    FUND_ACCOUNT_NO("fundAccountNo"),
    STAGE_NO("stageNo"),
    BIZ_DATE("bizDate"),
    APPLY_DATE("applyDate"),
    CERT_TYPE("certType"),
    CREDIT_APPLY_NO("creditApplyNo"),
    CREDIT_NO("creditNo"),
    FUND_LEND_APPLY_NO("fundLendApplyNo"),
    PRO_NO("proNo"),
    ;

    private String placeholder;

    public static CertFilePlaceholderEnum getByPlaceholder(String placeholder) {
        for (CertFilePlaceholderEnum certFilePlaceholderEnum : CertFilePlaceholderEnum.values()) {
            if (certFilePlaceholderEnum.getPlaceholder().equals(placeholder)) {
                return certFilePlaceholderEnum;
            }
        }
        return null;
    }


}
