package cn.caijiajia.lendengine.service.lendenginelog.constants;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum LogBizEnum {

    /**
     * logBizEnum
     */
    EQUITY_HOLD("equity_hold", "权益hold账"),
    CREATE_AGREEMENT_CREATION("credit_agreement_creation", "征信协议创建"),
    CREDIT_AUDIT_RESULT("credit_audit_result", "授信创建结果"),
    LIMIT_CHECK("limit_check", "额度校验"),
    PRICE_REFRESH("price_refresh", "定价刷新"),
    REDUCE_LEND("reduce_lend", "降额通过借款"),
    CUTLINE_LEND_AUDIT_OVERTIME("cutline_lend_audit_overtime", "断直连风控审核超时"),
    RATE_CHECK("rate_check", "利率校验"),
    STAGE_LIMIT_CHECK("stage_limit_check", "分期上下限校验"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;


    LogBizEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }

}
