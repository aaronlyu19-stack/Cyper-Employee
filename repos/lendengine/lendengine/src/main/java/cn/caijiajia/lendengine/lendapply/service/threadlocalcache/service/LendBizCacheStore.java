package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.CacheCell;
import com.alibaba.fastjson.JSON;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 缓存管理：使用guava cache 进行缓存的保存和获取
 *
 * @author 付晓飞
 * @date 2025/2/6 14:38
 */
@Slf4j
public class LendBizCacheStore {

    /**
     * 缓存仓库
     */
    static final Map<LendBizCacheEnum, Cache<String, CacheCell<?, ?>>> CACHE = new ConcurrentHashMap<>(LendBizCacheEnum.values().length);

    /**
     * 业务流水号
     */
    private static final String KEY_BIZ_SERIAL = "bizSerial";

    /**
     * 缓存超时时间「秒」
     */
    private static final int OVER_TIME_SECONDS = 5;


    private LendBizCacheStore() {
    }

    static <T, R> void set(String bizSerial, LendBizCacheEnum key, T req, R resp) {
        Args.notBlank(bizSerial, KEY_BIZ_SERIAL);
        Cache<String, CacheCell<?, ?>> map = initStore(key);
        if (map == null) {
            map = CacheBuilder.newBuilder()
                    .expireAfterWrite(OVER_TIME_SECONDS, TimeUnit.SECONDS)
                    .build();
            CACHE.put(key, map);
        }
        map.put(getReqJson(req), CacheCell.build(req, resp, bizSerial));
    }

    static <T> void clear(String bizSerial, LendBizCacheEnum key) {
        // todo 方法待完善
    }

    static <T> void clear(String bizSerial, LendBizCacheEnum key, T req) {
        Args.notBlank(bizSerial, KEY_BIZ_SERIAL);
        Cache<String, CacheCell<?, ?>> map = initStore(key);
        if (map != null) {
            map.invalidate(getReqJson(req));
        }
    }

    static void clearAll() {
    }

    @SuppressWarnings("java:S1452")
    static <T> CacheCell<?, ?> get(String bizSerial, LendBizCacheEnum key, T req) {
        Args.notBlank(bizSerial, KEY_BIZ_SERIAL);
        Cache<String, CacheCell<?, ?>> cellCache = initStore(key);
        return cellCache.getIfPresent(getReqJson(req));
    }

    /**
     * 初始化缓存仓库
     *
     * @return 已初始化完毕的缓存仓库
     */
    private static <T> Cache<String, CacheCell<?, ?>> initStore(LendBizCacheEnum key) {
        if (cacheInvalid(key)) {
            CACHE.put(key, CacheBuilder.newBuilder()
                    .expireAfterWrite(OVER_TIME_SECONDS, TimeUnit.SECONDS)
                    .build());
        }
        return CACHE.get(key);
    }

    /**
     * 缓存是否已失效
     *
     * @return 已失效标识
     */
    private static boolean cacheInvalid(LendBizCacheEnum key) {
        return CACHE.get(key) == null;
    }

    private static <T> String getReqJson(T req) {
        String reqJSON;
        if (req instanceof String) {
            reqJSON = (String) req;
        } else {
            reqJSON = JSON.toJSONString(req);
        }
        return reqJSON;
    }
}
