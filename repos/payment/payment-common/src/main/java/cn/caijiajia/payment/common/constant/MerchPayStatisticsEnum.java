package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * 代付统计指标 key
 */
@Getter
public enum MerchPayStatisticsEnum {
    PAYEE_ACCOUNT_NO_COUNT_STATISTICS("payeeAccountNoCountStatistics", "同收款账号笔数，自然日"),
    PAYEE_NAME_COUNT_STATISTICS("payeeNameCountStatistics", "同收款方户名笔数，自然日"),
    REPEAT_TRANS_COUNT_STATISTICS("repeatTransCountStatistics", "重复交易（同账户户名&同账号&同付款金额&同备注）笔数，自然日"),
    PAYEE_ACCOUNT_NO_COUNT_MUL_DAY_STATISTICS("payeeAccountNoCountMulDayStatistics", "同收款账号累计笔数，累计自然日"),
    PAYEE_NAME_COUNT_MUL_DAY_STATISTICS("payeeNameCountMulDayStatistics", "同收款方户名累计笔数，累计自然日"),
    REPEAT_TRANS_COUNT_MUL_DAY_STATISTICS("repeatTransCountMulDayStatistics", "重复交易（同账户户名&同账号&同付款金额&同备注）累计笔数，累计自然日"),
    UID_COUNT_STATISTICS("uidCountStatistics", "同UID笔数，自然日"),
    UID_AMT_SUM_STATISTICS("uidAmtSumStatistics", "同UID累计金额，自然日"),
    BIZ_CODE_AMT_SUM_STATISTICS("bizCodeAmtSumStatistics", "同bizCode累计金额，自然日"),
    PAYMENT_REQUEST_TIME_STATISTICS("paymentRequestTimeStatistics", "请求时间 yyyy-MM-dd HH:mm:ss"),
    MERGE_PAY_FIRST_TRADE_CREATED_TIME_STATISTICS("mergePayFirstTradeCreatedTimeStatistics", "合并付款，当前批次第一笔交易创建时间 yyyy-MM-dd HH:mm:ss"),
    BIZ_CODE_MERGE_AMT_SUM_STATISTICS("bizCodeMergeAmtSumStatistics", "同 bizCode 合并付款待付款金额,单位：分"),
    BIZ_CODE_INTERCEPT_AMT_SUM_STATISTICS("bizCodeInterceptAmtSumStatistics", "同 bizCode 拦截金额,单位：分"),
    ;

    private String key;

    private String desc;

    MerchPayStatisticsEnum(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }
}
