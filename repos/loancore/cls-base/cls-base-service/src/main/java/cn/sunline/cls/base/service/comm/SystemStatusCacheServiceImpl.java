package cn.sunline.cls.base.service.comm;

import cn.sunline.cls.base.facility.bo.SystemCacheGrayConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.logmonitor.LogMonitorUtils;
import cn.sunline.cls.param.enums.LogMonitorKey;
import cn.sunline.common.service.structure.SystemStatus;
import cn.sunline.dbs.service.SystemStatusServiceImpl;
import com.alibaba.fastjson.JSONObject;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/2/25 10:21 AM
 */
@Component
@Primary
public class SystemStatusCacheServiceImpl extends SystemStatusServiceImpl {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private SystemStatusRedisOperator redisOperator;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private LogMonitorUtils logMonitorUtils;

    @Override
    public SystemStatus getSystemStatus(String org) {
        try {
            SystemCacheGrayConfig systemCacheGrayConfig = loanCoreAppConfig.getSystemCacheGrayConfig();
            if (systemCacheGrayConfig == null || systemCacheGrayConfig.getGrayType() == null) {
                return super.getSystemStatus(org);
            }
            // 是否缓存时间区间内
            boolean redisFlag = isRedisTimeFlag(systemCacheGrayConfig);
            if (!redisFlag) {
                return super.getSystemStatus(org);
            }
            SystemStatus cacheData = redisOperator.getSystemStatus();
            switch (systemCacheGrayConfig.getGrayType()) {
                case DOUBLE:
                    SystemStatus dbData = super.getSystemStatus(org);
                    if (cacheData != null) {
                        if (dbData.getBatchDate().compareTo(cacheData.getBatchDate()) != 0
                                || dbData.getBizDate().compareTo(cacheData.getBizDate()) != 0
                                || dbData.getLastBatchDate().compareTo(cacheData.getLastBatchDate()) != 0
                                || Math.abs(dbData.getBizDateTime().getTime() - cacheData.getBizDateTime().getTime()) > 5
                        ) {
                            logMonitorUtils.logMonitor(LogMonitorKey.LOAN_CORE_SYSTEM_STATUS_CACHE_LOG_MONITOR,
                                    String.format("kb_system_status缓存异常，缓存数据：%s，db数据：%s", JSONObject.toJSONString(cacheData), JSONObject.toJSONString(dbData)));
                        }
                    }
                    return dbData;
                case SINGLE:
                default:
                    return cacheData != null ? cacheData : super.getSystemStatus(org);
            }
        } catch (Exception e) {
            logger.warn("kb_system_status缓存读取异常");
            return super.getSystemStatus(org);
        }
    }

    private static boolean isRedisTimeFlag(SystemCacheGrayConfig systemCacheGrayConfig) {
        if (systemCacheGrayConfig == null || systemCacheGrayConfig.getHourRange() == null) {
            return false;
        }
        String hourRange = systemCacheGrayConfig.getHourRange();
        String[] str = hourRange.split(",");
        int startHour = Integer.parseInt(str[0]);
        int endHour = Integer.parseInt(str[1]);
        int nowHour = new DateTime().hourOfDay().get();
        return nowHour >= startHour && nowHour <= endHour;
    }
}
