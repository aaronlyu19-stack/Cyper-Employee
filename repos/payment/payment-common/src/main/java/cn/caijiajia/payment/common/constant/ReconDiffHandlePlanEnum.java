package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * 对账差异处理方案
 */
@Getter
public enum ReconDiffHandlePlanEnum {

    USER_PAY_UDP_DB(TransType.USER_PAY, "USER_PAY_UDP_DB", "代收-更新表数据"),
    USER_PAY_REFUND(TransType.USER_PAY, "USER_PAY_REFUND", "代收-退款"),
    MERCH_PAY_UDP_DB(TransType.MERCH_PAY, "MERCH_PAY_UDP_DB", "代付-更新表数据"),

    ;

    ReconDiffHandlePlanEnum(TransType transType, String code, String desc) {
        this.transType = transType;
        this.code = code;
        this.desc = desc;
    }

    private String code;

    private String desc;

    private TransType transType;
}
