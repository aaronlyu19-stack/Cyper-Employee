package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * 审批流
 */
@Getter
public enum ApprovalProcessKeyEnum {
    ORACLE_MERCH_PAY("payment_merchpay_oracle_process_key", "财务代付审批工单"),
    ;
    private String key;
    private String desc;

    ApprovalProcessKeyEnum(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }
}
