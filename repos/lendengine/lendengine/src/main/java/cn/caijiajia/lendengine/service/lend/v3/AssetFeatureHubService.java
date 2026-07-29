package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.HttpFuseUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 资金包特征Service
 *
 * @author 付晓飞
 * @date 2024/8/12 下午8:47
 */
@Slf4j
@Component
public class AssetFeatureHubService {

    @Autowired
    private MagicQueryFunctionService magicQueryFunctionService;

    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Autowired
    private Configs configs;

    @Resource(name = "lendengineRedisClient")
    private RedisClient redisClient;

    @Autowired
    @Resource(name = "featureThreadPoolExecutor")
    private ThreadPoolTaskExecutor executor;

    /**
     * 保存资金包特征
     *
     * @param waitForCompletion 是否等待完成
     * @return 特征值
     */
    public Map<String, Map<String, Object>> saveFeatureHub(boolean waitForCompletion) {
        Map<String, FundsPartner> fundsPartnerConfigs = configs.getFundsPartnerConfig();
        Map<String, Map<String, Object>> map = new HashMap<>();
        Map<String, Future<Map<String, Object>>> futureMap = new HashMap<>();
        List<String> magicKeys = configs.getLendRouteV4Config().getAssetFeatureMagicKeys();
        String bizSerial = UUID.randomUUID().toString();
        fundsPartnerConfigs.forEach((k, v) -> {
            if (v.isTotalSwitch()) {
                Future<Map<String, Object>> future = executor.submit(() -> {
                    String assetId = v.getAssetId();
                    Map<String, Object> featureMap = HttpFuseUtils.doPostWithFuse(
                            () -> {
                                return featureQueryServiceDelegator.getFeatureMapAsset(assetId, magicKeys);
                            },
                            HttpFuseConfig.of(2000, true),
                            () -> {
                                LELog.warn(log, null, () -> LogPayLoad.of("获取资金包特征失败超时", assetId, bizSerial));
                                return null;
                            }
                    ).getData();
                    if (featureMap != null && !featureMap.isEmpty()) {
                        Map<String, Object> result = new HashMap<>(featureMap.size());
                        featureMap.forEach((key, val) -> result.put(convertKey().apply(key), val));
                        return result;
                    }
                    return null;
                });
                futureMap.put(v.getAssetId(), future);
            }
        });
        long start = System.currentTimeMillis();
        futureMap.forEach((assetId, future) -> {
            try {
                Map<String, Object> featureHubMap;
                if (waitForCompletion) {
                    featureHubMap = future.get(2000, TimeUnit.MILLISECONDS);
                } else {
                    long wait = (start + 200) - System.currentTimeMillis();
                    wait = wait > 0 ? wait : 1;
                    featureHubMap = future.get(wait, TimeUnit.MILLISECONDS);
                }
                if (featureHubMap != null && !featureHubMap.isEmpty()) {
                    map.put(assetId, featureHubMap);
                }
            } catch (Exception e) {
                LELog.warn(log, e, () -> "获取资金包特征失败, assetId: " + assetId);
            }
        });
        redisClient.getRedisOps().opsForValue().set("LE:assets:FeatureHub", JSON.toJSONString(map), 3, TimeUnit.MINUTES);
        return map;
    }

    /**
     * 获取资金包特征
     *
     * @param uid 用户id
     * @return 特征值
     */
    public Map<String, Map<String, Object>> getFeatureHub(String uid) {
        String featureHub = redisClient.getRedisOps().opsForValue().get("LE:assets:FeatureHub");
        if (StringUtils.isBlank(featureHub)) {
            synchronized (this) {
                featureHub = redisClient.getRedisOps().opsForValue().get("LE:assets:FeatureHub");
                if (StringUtils.isBlank(featureHub)) {
                    return saveFeatureHub(false);
                }
            }
        }
        return JSON.parseObject(featureHub, new TypeReference<Map<String, Map<String, Object>>>(){});
    }

    /**
     * 转换key
     *
     * @return 转换器
     */
    private Function<String, String> convertKey() {
        return key -> StringUtils.replace(StringUtils.replace(key, "r_magicquery_r_rt_ast_", "mst_"), "_API", "");
    }

}
