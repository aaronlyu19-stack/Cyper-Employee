package cn.sunline.cls.param.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum LogMonitorKey {

    /**
     * 核心跑批日志监控
     */
    LOAN_CORE_CUT_DAY_INCOMPLETE("loan_core_cut_day_incomplete", "新核心日切未完成"),
    LOAN_CORE_DAILY_BATCH_INCOMPLETE("loan_core_daily_batch_incomplete", "新核心跑批未完成"),
    LOAN_CORE_DUE_HAVE_UNARCU("loan_core_due_have_unarcu", "新核心存在逾期未结转分期"),
    LOAN_CORE_DAILY_CUT_LOG_MONITOR("loan_core_daily_cut_log_monitor", "新核心日切任务执行进度监控"),
    LOAN_CORE_SYSTEM_STATUS_CACHE_LOG_MONITOR("loan_core_system_status_cache_monitor", "业务日期表缓存数据异常"),

    /**
     * 核心接口日志监控
     */
    LOAN_COUPON_AMT_ERROR("loan_coupon_amt_error", "放款优惠金额错误"),
    LOAN_ORIG_SCHEDULE_AMT_ERROR("loan_origSchd_amt_error", "放款原始应还金额错误"),
    LOAN_SCHEDULE_AMT_ERROR("loan_schd_amt_error", "应还金额错误"),
    LOAN_SCHEDULE_TOTAL_AMT_ERROR("loan_schdTotal_amt_error", "应还总金额错误"),
    LOAN_UNPAID_AMT_ERROR("loan_unpaid_amt_error", "未还金额错误"),
    LOAN_ASSET_ERROR("loan_asset_error", "放款资方错误"),
    REPAY_TRIAL_AMT_ERROR("repay_trial_amt_error", "还款试算返回金额错误"),
    REPAY_ORDER_ERROR("repay_order_error", "还款账期顺序错误"),
    STMT_DAY_CALCULATE_ERROR("stmt_day_calculate_error", "账单出账日计算错误"),
    ACCOUNTS_WITHDRAW_AMT_CHECK_WARN("accounts_withdraw_amt_check_warn", "账户平台放款金额校验告警"),

    /**
     * 冷热分离
     */
    HBASE_DATA_EXEUTE_TIME("hbase_data_exeute_time", "hbase数据执行时间监控"),
    LOAN_INFO_COPY_CHECK("loan_info_copy_check", "订单查询双写对比验证结果"),
    ;

    private String key;

    private String desc;
}
