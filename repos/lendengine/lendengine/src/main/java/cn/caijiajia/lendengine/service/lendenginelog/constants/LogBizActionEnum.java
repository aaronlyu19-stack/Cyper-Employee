package cn.caijiajia.lendengine.service.lendenginelog.constants;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum LogBizActionEnum {

    /**
     * logBizEnum
     */
    EQUITY_HOLD("equityHold", "权益hold账"),
    EQUITY_HOLD_END("equityHoldEnd", "权益hold账结束"),
    CREATE_NEEDLESS("createNeedless", "无需创建"),
    CONTRACT_SUBMIT_CREATION("submitCreation", "协议提交创建"),
    CONTRACT_SIGNED("contractSigned", "协议签署完成"),
    PARAM_ERROR("paramError", "模板参数错误"),
    RETRY("retry", "创建协议重试"),
    CREDIT_RESULT("creditResult", "授信结果"),
    LIMIT_CHECK("limit_check", "额度校验"),
    FEE_RATE_CHECK("fee_rate_check", "利率校验"),
    ACTUAL_ANNUAL_FEE_RATE_REFRESH("actual_annual_fee_rate_refresh", "券后利率刷新"),
    LEND_AMOUNT_REFRESH("lend_amount_refresh", "借款金额刷新"),
    LEND_AUDIT_CONVERT("lend_audit_convert", "风控审核转换"),
    LEND_STAGE_LIMIT_CHECK("lend_stage_limit_check", "分期上下限校验"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;


    LogBizActionEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }

}
