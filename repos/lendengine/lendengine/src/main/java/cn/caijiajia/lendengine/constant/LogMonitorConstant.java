package cn.caijiajia.lendengine.constant;

/**
 * 日志常量
 *
 * @author gyk
 * @date 2022/12/1 3:51 PM
 */
public class LogMonitorConstant {

    //异常而导致走入兜底方案的异常记录
    public static final String LEND_PLAN_COMMON_TIMES_EXCEPTION = "log_monitor_lend_plan_common_times_exception";

    //因借款方案返回为空或者未击中任何借款方案而导致走入兜底方案的异常记录
    public static final String LEND_PLAN_MISS_TIMES_EXCEPTION = "log_monitor_lend_plan_miss_times_exception";

    //因超时而导致走入兜底方案的异常记录
    public static final String LEND_PLAN_TIMEOUT_TIMES_EXCEPTION = "log_monitor_lend_plan_timeout_times_exception";

    public static final String LEND_PLAN_LENDENGINE_RECORD_INFO = "log_monitor_lend_plan_lendengine_record_info";

    public static final String LEND_PLAN_LENDENGINE_RECORD_DETAIL_INFO = "log_monitor_lend_plan_lendengine_record_detail_info";

    public static final String NUMBER_ONE = "1";

    public static final String NUMBER_ZERO = "0";

    public static final String LEND_PLAN_CHECK_PRODUCT_CD_STAGE_ERROR = "log_monitor_lend_plan_check_productcd_stage_error";

    public static final String LEND_PLAN_CHECK_AMOUNT_ERROR = "log_monitor_lend_plan_check_amount_error";
}
