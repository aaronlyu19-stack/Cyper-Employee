package cn.caijiajia.customercenter.sdk.logmonitor;

import cn.caijiajia.customercenter.base.enums.LogMonitorKeyEnum;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * logmonitor监控日志
 *
 * @author 黄昊
 * @date 2024/7/19 3:03 PM
 */
@Service
@Slf4j
public class CustomerLogMonitorService {

    @Autowired
    private AppInfo appInfo;
    private static final String DOUBLE_WRITE_ERR_KEY = "customercenter_double_write_err_key";

    private static final String RECORD_APP_NAME_KEY = "customercenter_record_application_name_key";

    private static final String RECORD_REQUEST_ERROR_APP_KEY = "customercenter_record_request_error_app_key";


    /**
     * @param logMonitorKey 打印logMonitor的key
     * @param grayKey       请求参数
     */
    public void doubleWriteErrMsg(LogMonitorKeyEnum logMonitorKey, String grayKey, String failCode, String failMsg) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            if (StringUtils.isNotBlank(failMsg)) {
                jsonMap.put("errMsg", failMsg);
            } else {
                jsonMap.put("errMsg", logMonitorKey.getErrMsg());
            }
            jsonMap.put("failCode", failCode);
            jsonMap.put("grayKey", grayKey);
            jsonMap.put("logMonitorKey", logMonitorKey.getLogMonitorKey());

            // 打印logmonitor
            MetricsLogger.logJson(DOUBLE_WRITE_ERR_KEY, jsonMap);
        } catch (Exception e) {
            log.info("bindCardDoubleWriteErrMsg error:{}", grayKey);
        }
    }

    /**
     * 记录请求应用名称
     */
    public void recordApplicationName(String feignNameKey) {
        try {
            Map<String, Object> jsonMap = Maps.newHashMap();
            jsonMap.put("appName", appInfo.getAppName());
            jsonMap.put("feignNameKey", feignNameKey);
            jsonMap.put("time", new Date());
            // 打印logmonitor
            MetricsLogger.logJson(RECORD_APP_NAME_KEY, jsonMap);
        } catch (Exception e) {
            log.warn("customercenter recordApplicationName error:{}", appInfo.getAppName());
        }
    }

    /**
     * 记录灰度内用户请求到错误应用
     * <p>
     * 灰度内的用户应该直接读cc，如果读到了personas，代表有地方没有迁移，需要记录下来并告警
     *
     * @param requestUrl 请求url
     * @param requestApp 请求接口的应用
     * @param uid        用户uid
     */
    public void readErrorAppRecord(String requestUrl, String uid, String requestApp) {
        try {
            Map<String, Object> jsonMap = Maps.newHashMap();
            jsonMap.put("requestUrl", requestUrl);
            jsonMap.put("uid", uid);
            jsonMap.put("requestApp", requestApp);
            jsonMap.put("time", new Date());
            // 打印logmonitor
            MetricsLogger.logJson(RECORD_REQUEST_ERROR_APP_KEY, jsonMap);
        } catch (Exception e) {
            log.warn("customercenter readErrorAppRecord error:{}", appInfo.getAppName());
        }
    }

}
