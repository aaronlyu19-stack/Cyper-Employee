package cn.sunline.cls.base.service.comm;

import cn.caijiajia.redis.client.RedisClient;
import cn.sunline.cls.base.facility.bo.SystemCacheGrayConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.common.KC;
import cn.sunline.common.service.structure.SystemStatus;
import cn.sunline.dbs.infrastructure.server.repos.RKbSystemStatus;
import cn.sunline.dbs.infrastructure.shared.model.KbSystemStatus;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/3/4 4:46 PM
 */
@Component
public class SystemStatusRedisOperator {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Resource(name = "loancore")
    private RedisClient redisClient;
    @Autowired
    private RKbSystemStatus rSystemStatus;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    /**
     * 获取系统状态，优先读取redis
     * @return kb_system_status
     */
    public SystemStatus getSystemStatus() {
        String systemStatusStr = redisClient.get(Constants.SYSTEM_STATUS_CACHE_KEY);
        if (StringUtils.isNotBlank(systemStatusStr)) {
            SystemStatus systemStatus = JSONObject.parseObject(systemStatusStr, SystemStatus.class);
            return new SystemStatus(systemStatus.getBizDate(), systemStatus.getBatchDate(), systemStatus.getLastBatchDate());
        }
        return null;
    }

    /**
     * 刷新redis中kb_system_status数据
     * @param org 组织
     */
    public void refreshSystemStatus(String org) {
        try {
            KbSystemStatus find = rSystemStatus.findByOrg(org);
            SystemStatus systemStatus = new SystemStatus(KC.date.getDateForZeroTime(find.getBusinessDate()), KC.date.getDateForZeroTime(find.getProcessDate()), KC.date.getDateForZeroTime(find.getLastProcessDate()));
            String str = JSONObject.toJSONString(systemStatus);
            SystemCacheGrayConfig systemCacheGrayConfig = loanCoreAppConfig.getSystemCacheGrayConfig();
            long timeout = 23 * 60;
            if (systemCacheGrayConfig != null && systemCacheGrayConfig.getTimeout() != null) {
                timeout = systemCacheGrayConfig.getTimeout();
            }
            redisClient.getRedisOps().opsForValue().set(Constants.SYSTEM_STATUS_CACHE_KEY, str, timeout, TimeUnit.MINUTES);
        } catch (Exception e) {
            logger.warn("kb_system_status缓存刷新异常");
        }
    }
}
