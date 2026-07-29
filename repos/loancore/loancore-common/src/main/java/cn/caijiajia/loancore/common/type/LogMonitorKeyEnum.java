package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author yinjiaqi
 * @Date 2020/11/2 17:05
 */
@AllArgsConstructor
@Getter
public enum LogMonitorKeyEnum {


    LEND_TRIAL_NEGATIVE_VALUE("lend_trial_negative_value","计划计算结果为负"),

    LEND_TRIAL_OVER_UPPER_LIMIT("lend_trial_over_upper_limit","分期反算年化超36%"),
    REPAY_DEDUCT_NOT_INCOME("repay_deduct_not_income","存在扣款单未入账"),

    MIGRATE_DATA_BATCH_NO_ERROR("migrate_data_batch_no_error","迁移数据批次号异常"),

    LOAN_DATA_STAT_ERROR("loan_data_stat_error","借据数据统计异常"),

    ;

    // key必须【小写】
    private String key;

    private String desc;
}
