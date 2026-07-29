package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.CacheCell;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内部服务，禁止外部直接使用，可设计代理服务，提供外部使用的门面
 *
 * @author liMingLiang
 */
@Slf4j
@Service
public class LendBizCacheCollector {

    @Autowired
    private BizCacheMapService bizCacheMapService;

    /**
     * 缓存命中次数
     */
    private final static AtomicLong requestCount = new AtomicLong(0);

    /**
     * 缓存命中次数
     */
    private final static AtomicLong hitCount = new AtomicLong(0);

    static {
        // 每五分钟打印缓存命中情况
        new ScheduledThreadPoolExecutor(1).scheduleAtFixedRate(() -> {
            long hits = hitCount.get();
            long requests = requestCount.get();
            log.info("「LE」本地缓存命中次数：{}，缓存总次数：{}，缓存命中率:{}", hits, requests, hits * 100.0 / requests);
        }, 5, 5, TimeUnit.MINUTES);
    }

    /**
     * 清理所有缓存
     */
    public static void clearAll() {
        LendBizCacheStore.clearAll();
    }

    /**
     * 在缓存组件中存入指定的业务对象
     */
    public <T, R> void save(String bizSerial, LendBizCacheEnum key, T req, R resp) {
        Args.notBlank(bizSerial, "bizSerial");
        LendBizCacheStore.set(bizSerial, key, req, resp);
    }

    /**
     * 直接从远端获取，并更新缓存
     */
    public <T, R> Optional<R> getByRemoteAndSaveCache(String bizSerial, LendBizCacheEnum key, T req) {
        R resp = doFetchRemote(key, req);
        save(bizSerial, key, req, resp);
        return Optional.ofNullable(resp);
    }

    /**
     * 直接从远端获取，无操作缓存相关逻辑
     */
    public <T, R> Optional<R> getByRemoteDirectly(LendBizCacheEnum key, T req) {
        R resp = doFetchRemote(key, req);
        return Optional.ofNullable(resp);
    }

    /**
     * 清理指定业务缓存对象
     */
    public void clear(String bizSerial, LendBizCacheEnum key) {
        LendBizCacheStore.clear(bizSerial, key);
    }

    /**
     * 缓存可以获取到时，直接返回
     * 缓存有误，或缓存为空，返回空，并清除缓存
     *
     * @return 是否成功获取，获取到的业务对象
     */
    @SuppressWarnings("unchecked")
    public <T, R> Pair<Boolean, Optional<R>> fetchAndArrangeCache(String bizSerial, LendBizCacheEnum key, T req) {
        requestCount.incrementAndGet();
        CacheCell<T, R> cacheCell = (CacheCell<T, R>) LendBizCacheStore.get(bizSerial, key, req);
        if (cacheCell == null) {
            return Pair.of(Boolean.FALSE, Optional.empty());
        }
        if (!Objects.equals(req, cacheCell.getReq())) {
            LELog.warn(log, null, () -> LogPayLoad.of("缓存的请求参数与实际请求参数不一致，请检查业务是否正确 : " + key, bizSerial, cacheCell.getReq(), req));
            LendBizCacheStore.clear(bizSerial, key);
            return Pair.of(Boolean.FALSE, Optional.empty());
        }
        hitCount.incrementAndGet();
        return Pair.of(Boolean.TRUE, Optional.ofNullable(cacheCell.getResp()));
    }

    /**
     * 直接从远端获取
     */
    @SuppressWarnings("unchecked")
    private <R, T> R doFetchRemote(LendBizCacheEnum key, T req) {
        IBizCacheService<T, R> bizCacheService = (IBizCacheService<T, R>) bizCacheMapService.service(key);
        return bizCacheService.fetch(req);
    }
}
