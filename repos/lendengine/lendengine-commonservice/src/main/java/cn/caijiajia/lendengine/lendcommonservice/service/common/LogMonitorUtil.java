package cn.caijiajia.lendengine.lendcommonservice.service.common;

import cn.caijiajia.logmonitor.logger.MetricsLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

/**
 * @author zengxiaojie
 */
public class LogMonitorUtil {

    private static final Logger log = LoggerFactory.getLogger(LogMonitorUtil.class);

    public static final String LEND_TRIAL_COST = "log_monitor_lend_trial_cost";

    public static final String LEND_RISK_BLOCK_COST = "log_monitor_risk_lend_block_cost";

    public static final String FUNDCORE_STATUS_NOT_FOUND = "fundcore_query_tradestatus_not_found";

    /**
     * 轻资产路由策略返回不可借款
     */
    public static final String LIGHT_LEND_ROUTE_STRATEGY_ALLOW_NO = "light_lend_route_strategy_allow_no";


    /**
     * 轻资产路由策略为空
     */
    public static final String LIGHT_LEND_ROUTE_STRATEGY_EMPTY = "light_lend_route_strategy_empty";

    /**
     * 轻资产路由无资方
     */
    public static final String LIGHT_LEND_ROUTE_NO_BANK = "light_lend_route_no_bank";


    /**
     * 轻资产路由撮合后无可用资方
     */
    public static final String LIGHT_LEND_ROUTE_FILTER_AFTER_NO_CAN_USER_BANK = "light_lend_route_filter_after_no_can_user_bank";


    /**
     * 协议生成异常
     */
    public static final String ESIGN_PRODUCE_ERROR_OR_RETRY_OVER = "esign_produce_error_or_retry_over";


    public static final String LOG_MONITOR_DCP_AUDIT_V2_COST_TIMES = "log_monitor_dcp_audit_v2_cost_times";

    public static final String LOG_MONITOR_DCP_TRY_DEDUCT_AVAILABLE_LIMIT = "log_monitor_dcp_try_deduct_limit";

    public static final String LOG_MONITOR_GET_TC_VALUE = "log_monitor_get_tc_value";

    public static final String LOG_MONITOR_WDNA_SCHEDULE_LIMIT="log_moitor_wena_schedule_limit";

    public static final String LOG_MONITOR_HOLD_FUSE_TIME = "log_monitor_hold_fuse_automatic";

    public static final String LOG_MONITOR_HEAVY_ROUTE_AD_EXECUTE = "log_monitor_heavy_route_ad_execute";

    public static final String LOG_MONITOR_CREDIT_SPARKLING_QUERY_TIME = "log_monitor_credit_sparkling_query_time";
    /**
     * 日志监控告警
     * @param bizType  日志监控的业务key
     * @param supplier 是需要打印的日志对象
     */
    public static<T> void log(String bizType, Supplier<T> supplier) {
        try {
            MetricsLogger.logJson(bizType, supplier.get());
        } catch (Exception e) {
            log.warn("日志监控异常!", e);
        }
    }

}
