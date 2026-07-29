package cn.caijiajia.customercenter.base.service;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.base.util.ThreadUtil;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * redis 操作
 *
 * @author 付晓飞
 * @date 2024/5/27 8:25 下午
 */
@Component
@Slf4j
public class RedisOperationHelper {

    @Resource(name = "customercenterRedisClient")
    private RedisClient redisClient;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private ThreadPoolTaskExecutor commonThreadPoolTaskExecutor;

    /**
     * 根据key获取缓存，不存在则通过 optional 获取，并且当值不为空时缓存
     *
     * @param key      缓存key
     * @param optional 获取数据操作
     * @param clazz    数据类型
     * @param <T>      数据泛型
     * @return 数据
     */
    public <T> T fetchAndCache(String key, Supplier<T> optional, Class<T> clazz) {
        T t = null;
        try {
            String json = redisClient.getRedisOps().opsForValue().get(key);
            if (json != null) {
                return JSON.parseObject(json, clazz, Feature.DisableFieldSmartMatch);
            }
            t = optional.get();
            if (t != null) {
                redisClient.getRedisOps().opsForValue().set(key, JSON.toJSONString(t),
                        commonConfigs.getCacheTimeoutSeconds(), TimeUnit.SECONDS);
            }
            return t;
        } catch (Exception e) {
            LogUtil.warn("缓存操作异常", "fetchAndCache", e, key);
        }
        return t;
    }

    /**
     * 根据key和获取数据函数，刷新缓存
     *
     * @param key      缓存key
     * @param optional 获取数据操作
     * @param <T>      数据泛型
     * @return 数据
     */
    public <T> T flashCache(String key, Supplier<T> optional) {
        T t = null;
        try {
            t = optional.get();
            if (t != null) {
                redisClient.getRedisOps().opsForValue().set(key, JSON.toJSONString(t),
                        commonConfigs.getCacheTimeoutSeconds(), TimeUnit.SECONDS);
            }
            return t;
        } catch (Exception e) {
            LogUtil.warn("缓存操作异常", "flashCache", e, key);
            // 兜底删除key
            delete(key);
        }
        return t;
    }

    /**
     * 可灵活指定类型BO
     * 根据key获取缓存，不存在则通过 optional 获取，并且当值不为空时缓存
     *
     * @param key           缓存key
     * @param supplier      获取数据操作
     * @param typeReference 数据类型
     * @param <T>           数据泛型
     * @param expireSeconds 缓存过期时间，默认会用公共的
     * @return 缓存数据
     */
    public <T> T fetchAndCacheUseTypeReference(String key, Supplier<T> supplier, TypeReference<T> typeReference,
                                               Integer expireSeconds) {
        //获取缓存
        try {
            String json = redisClient.getRedisOps().opsForValue().get(key);
            if (json != null) {
                return JSON.parseObject(json, typeReference);
            }
        } catch (Exception e) {
            LogUtil.warn("缓存获取异常", "fetchAndCacheUseTypeReference", e, key);
        }

        if (null == expireSeconds) {
            expireSeconds = commonConfigs.getCacheTimeoutSeconds();
        }
        T t = supplier.get();
        if (t == null) {
            return null;
        }

        //查询数据库，并更新缓存
        try {
            redisClient.getRedisOps().opsForValue().set(key, JSON.toJSONString(t), expireSeconds);
        } catch (Exception e) {
            LogUtil.warn("保存缓存出错", "fetchAndCacheUseTypeReference", e, key);
        }
        return t;

    }

    /**
     * 同步删除缓存，
     * 若删除失败时，进行异步重试，重试次数为3次
     *
     * @param keys 缓存key
     */
    public void delete(String... keys) {
        if (keys == null || keys.length == 0) {
            return;
        }
        try {
            List<String> keyList = Arrays.asList(keys);
            redisClient.getRedisOps().delete(keyList);
        } catch (Exception e) {
            LogUtil.error("delete redis key error", "RedisOperationHelper.delete", e);
            // 异步重试
            ThreadUtil.executeWithRetry(commonThreadPoolTaskExecutor, () -> {
                List<String> keyList = Arrays.asList(keys);
                redisClient.getRedisOps().delete(keyList);
            }, "RedisOperationHelper.delete", 3);
        }
    }

    /**
     * 设置指定键值对到Redis中
     *
     * @param key 要设置的键名
     * @param value 要设置的键值
     */
    public void set(String key, String value) {
        redisClient.set(key, value);
    }


    /**
     * 设置指定键值对到Redis中，并设置过期时间
     *
     * @param key 键名
     * @param value 键值
     * @param timeout 过期时间
     * @param timeUnit 时间单位
     */
    public void set(String key, String value, long timeout, TimeUnit timeUnit) {
        redisClient.getRedisOps().opsForValue().set(key, value, timeout, timeUnit);
    }


    /**
     * 根据指定的键从Redis中获取对应的值
     *
     * @param key 要获取值的键名
     * @return 返回与键关联的字符串值，如果键不存在则返回null
     */
    public String get(String key) {
        return redisClient.get(key);
    }

}
