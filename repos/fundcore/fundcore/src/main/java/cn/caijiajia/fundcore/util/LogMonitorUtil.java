package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 日志监控公共类
 *
 * @author zengxiaojie
 */
@Slf4j
public class LogMonitorUtil {

    public static Map<String, String> BIZ_KEY_MAP = new HashMap<>();
    public static final String ID_CARD_FILE_TRANSFER_BIZ_KEY = "fundcore_log_monitor_id_card_transfer_error";

    public static final String FACE_FILE_TRANSFER_BIZ_KEY = "fundcore_log_monitor_face_transfer_error";

    public static final String CLEARING_ADJUST_ERROR = "fundcore_log_monitor_clearing_adjust_error";

    public static final String SUB_PLAN_CLEARING_ADJUST_ERROR = "fundcore_log_monitor_sub_plan_clearing_adjust_error";

    /**
     * 资方还款计划还款日 与 资金配置中心配置的还款日 不一致埋点key
     */
    public static final String FUND_REPAY_PLAN_DAY_NOT_CONFIG_BIZ_KEY = "fundcore_log_monitor_fund_repay_day_error";

    public static final String MONITOR_TYPE_ID_CARD = "idCard";

    public static final String MONITOR_TYPE_LIVE_PHOTO = "livePhoto";

    static {
        BIZ_KEY_MAP.put(MONITOR_TYPE_ID_CARD, ID_CARD_FILE_TRANSFER_BIZ_KEY);
        BIZ_KEY_MAP.put(MONITOR_TYPE_LIVE_PHOTO, FACE_FILE_TRANSFER_BIZ_KEY);
    }


    public static final String MONITOR_KEY_UID = "uid";

    public static final String MONITOR_KEY_BANK = "bank";

    public static final String MONITOR_KEY_FILE_PATH = "filePath";

    public static final String MONITOR_KEY_TIMES = "times";



    /**
     * 身份证正面
     */
    private static final String ID_CARD_FRONT = "idCardFront";

    /**
     * 身份证反面
     */
    private static final String ID_CARD_BACK = "idCardBack";

    /**
     * 人脸
     */
    private static final String FACE_PHOTO = "facephoto";

    public static String getBizKey(String filePath) {
        if (Strings.isNullOrEmpty(filePath)) {
            return null;
        }

        if (filePath.indexOf(ID_CARD_FRONT) > -1 || filePath.indexOf(ID_CARD_BACK) > -1) {
            return ID_CARD_FILE_TRANSFER_BIZ_KEY;
        } else if (filePath.toLowerCase().indexOf(FACE_PHOTO) > -1) {
            return FACE_FILE_TRANSFER_BIZ_KEY;
        }

        return null;
    }

    /**
     * 日志监控告警
     *
     * @param bizKey   日志监控的业务key
     * @param supplier 是需要打印的日志对象
     */
    public static <T> void log(String bizKey, Supplier<T> supplier) {
        try {
            log.info("最终输出的日志信息：{}, {}", bizKey, JSON.toJSONString(supplier.get()));
            if (Strings.isNullOrEmpty(bizKey)) {
                return;
            }

            MetricsLogger.logJson(bizKey, supplier.get());
        } catch (Exception e) {
            log.warn("日志监控异常!", e);
        }
    }


    /**
     * 日志监控告警
     *
     */
    public static void monitor(LogMonitorEnum logMonitorEnum, String ... params) {
        try {
            Map<String,Object> paramMap = logMonitorEnum.getFunction().apply(Arrays.asList(params));
            log.info("最终输出的日志信息：{}, {}", logMonitorEnum.getBizKey(), JSON.toJSONString(paramMap));
            if (Strings.isNullOrEmpty(logMonitorEnum.getBizKey())) {
                return;
            }
            MetricsLogger.logJson(logMonitorEnum.getBizKey(), paramMap);
        } catch (Exception e) {
            log.warn("日志监控异常!", e);
        }
    }

}
