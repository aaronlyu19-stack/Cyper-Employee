package cn.caijiajia.lendengine.service.impl.route;

import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.config.CreditSparklingConfig;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.cache.CacheService;
import cn.caijiajia.lendengine.service.route.ICreditSparklingService;
import cn.caijiajia.lendengine.util.ConvertUtils;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 资信数据策略处理Service实现
 *
 * @author 付晓飞
 * @date 2022/11/15 2:37 下午
 */
@Slf4j
@Service
public class CreditSparklingServiceImpl implements ICreditSparklingService {

    private static final int MAGIC_SUCCESS_CODE = 200;
    /**
     * 资信数据策略魔方key（默认）
     */
    private static String CREDIT_SPARKLING_MAGIC_KEY_DEFAULT = "r_fundcorec_r_creditSparklingResult_API";
    @Autowired
    protected DistributedLock distributedLock;
    @Autowired
    private CacheService cacheService;
    @Autowired
    private Configs configs;
    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Override
    public Map<String, Object> getCreditSparklingResult(String uid, boolean lock, String channel, boolean fuse) {
        String key = String.format(CreditSparklingConfig.CACHE_KEY_PREFIX, uid, channel);
        boolean hit = false;
        boolean save = false;
        // 1. 获取缓存
        Map<String, Object> map = getMapByCache(key);
        // 2. 判断缓存是否为空
        if (map != null) {
            // 3. 不为空直接返回
            return map;
        }
        // 4. 加分布式锁（需要根据参数判断）
        try {
            if (lock) {
                distributedLock.lock(key);
            }
            // 5. 重新获取缓存，不为空返回
            map = getMapByCache(key);
            if (map != null) {
                hit = true;
                return map;
            }
            // 6. 调用资金接口，获取资信策略执行结果
            map = getCreditSparklingResultByMagic(uid, channel, fuse);
            // 7. 保存缓存，返回结果
            cacheService.set(key, JSONObject.toJSONString(map),
                    configs.getCreditSparklingConfig().getCacheSeconds(), TimeUnit.SECONDS);
            save = true;
            return map;
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("获取资信策略结果异常", uid));
            return configs.getCreditSparklingConfig().getDefaultResult();
        } finally {
            // 解锁
            if (lock) {
                distributedLock.unlock(key);
            }
            // 记录缓存命中和保存情况
            addRedisCacheCount(hit, save);
        }
    }

    @Override
    public Map<String, Object> getCreditSparklingResultByMagic(String uid, String channel, boolean fuse) {
        // {"LIST_TYPE":[{"relatedValueMap":{"uid":"uid","channel":"","scene":""},"itemKey":"'creditSparklingResult'"}]}
        Map<String, Object> relatedValueMap = LEUtils.asMap("uid", uid);
        relatedValueMap.put("channel", channel);
        // HEAVY_ROUTE_AD("重资产路由准入");
        relatedValueMap.put("scene", "HEAVY_ROUTE_AD");

        String creditSparklingMagicKey = Optional.ofNullable(configs.getCreditSparklingConfig().getCreditSparklingMagicKey()).orElse(CREDIT_SPARKLING_MAGIC_KEY_DEFAULT);
        // 特征获取切换 SDK
        Map<String, Object> featureValue = featureQueryServiceDelegator.getFeatureValue(uid, creditSparklingMagicKey, relatedValueMap);
        if (featureValue == null) {
            throw new CjjClientException(ErrorRspCode.CREDIT_SPARKLING_RESULT_QUERY_ERROR.getCode(), ErrorRspCode.CREDIT_SPARKLING_RESULT_QUERY_ERROR.getMsg());
        }
        return featureValue;
    }

    /**
     * 通过缓存获取map
     *
     * @param key key
     * @return map
     */
    private Map<String, Object> getMapByCache(String key) {
        String result = cacheService.get(key);
        if (StringUtils.isNotBlank(result)) {
            Map<String, Object> map = ConvertUtils.toMap(result);
            if (map != null && !map.isEmpty()) {
                return map;
            }
        }
        return null;
    }

    /**
     * 记录redis缓存保存和命中情况
     *
     * @param hit  是否命中
     * @param save 是否保存
     */
    private void addRedisCacheCount(boolean hit, boolean save) {
        String dateStr = DateUtil.convert2Str(new Date());
        String hitKey = String.format(CreditSparklingConfig.STATISTICAL_KEY_PREFIX, "HIT", dateStr);
        String saveKey = String.format(CreditSparklingConfig.STATISTICAL_KEY_PREFIX, "SAVE", dateStr);
        if (hit) {
            cacheService.increment(hitKey, 1L);
        }
        if (save) {
            cacheService.increment(saveKey, 1L);
        }
    }

}
