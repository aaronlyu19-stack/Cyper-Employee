package cn.caijiajia.lendengine.service.lend.v4.service.passmodel;

import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.redis.client.RedisClient;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * 通过率模型缓存处理类
 *
 * @author 付晓飞
 * @date 2025/10/30 18:21
 */
@Service
public class PassModelCacheService {

    /**
     * 缓存key格式:lendengine:passmodel:uid （key缩写）
     */
    private final String keyFormat = "LE:pm:%s";

    @Resource(name = "lendengineRedisClient")
    private RedisClient redisClient;

    @Autowired
    private Configs configs;

    /**
     * 获取通过率模型缓存
     *
     * @param uid   用户uid
     * @return  模型缓存结果
     */
    public String getPassModelCache(String uid) {
        // 1. 获取缓存，校验缓存是否有效
        String cacheResult = redisClient.get(String.format(keyFormat, uid));
        if (StringUtils.isNotBlank(cacheResult)) {
            return cacheResult;
        }
        return null;
    }

    /**
     * 设置通过率模型缓存
     *
     * @param uid       uid
     * @param modelResult       模型结果
     */
    public void savePassModelCache(String uid, String modelResult) {
        if (StringUtils.isBlank(modelResult)) {
            return;
        }
        long cacheTimeout = getCacheTimeout();
        if (cacheTimeout <= 0) {
            // 如果缓存超时时间小于等于0，则不缓存
            return;
        }
        // 保存到缓存中
        redisClient.getRedisOps().opsForValue().set(String.format(keyFormat, uid), modelResult, cacheTimeout, TimeUnit.SECONDS);
    }

    /**
     * 获取缓存超时时间
     *
     * @return  缓存超时时间
     */
    private long getCacheTimeout() {
        // 缓存超时时间
        LendRouteV4Config lendRouteV4Config = configs.getLendRouteV4Config();
        long cacheTimeout = lendRouteV4Config.getLendRoutePassModelCacheTimeout();
        // 如果缓存只能保存当时，则计算缓存超时时间为 min(缓存失效时间，当前时间到当天结束的秒数)
        if (BooleanUtils.isTrue(lendRouteV4Config.getLendRoutePassModelCacheCurrentDay())) {
            cacheTimeout = Math.min(cacheTimeout, DateUtil.getSecondsUntilEndOfDayJava8());
        }
        return cacheTimeout;
    }

}
