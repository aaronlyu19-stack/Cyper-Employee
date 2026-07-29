package cn.caijiajia.channelcore.feignclient.logmonitor;

import cn.caijiajia.logmonitor.logger.MetricsLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 日志监控服务
 *
 * @author wangtaotao
 */
@Slf4j
@Service
public class UserInfoLogMonitorService {

    /**
     * 用户信息查询切换channelcore日志监控
     *
     * @param key      用户信息查询切换channelcore日志监控的key
     * @param pbResult productbase查询结果
     * @param ccResult channelcore查询结果
     */
    public void logMonitor(UserInfoLogMonitorKey key, Object pbResult, Object ccResult) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("interface_code", key.getInterfaceCode());
            jsonMap.put("productbase_query_result", pbResult);
            jsonMap.put("channelcore_query_result", ccResult);
            MetricsLogger.logJson(key.name(), jsonMap);
        } catch (Exception var6) {
            log.info("productbase query log error:{}", key.name());
        }
    }
}
