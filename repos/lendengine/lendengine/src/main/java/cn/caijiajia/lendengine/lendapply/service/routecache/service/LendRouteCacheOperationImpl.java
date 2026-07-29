package cn.caijiajia.lendengine.lendapply.service.routecache.service;

import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.lendapply.service.routecache.ILendRouteCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.req.LendRouteCacheFetchReq;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.req.LendRouteCacheSaveReq;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheRedisDto;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.RedisCacheSaveResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.util.LendRouteCacheBuilder;
import cn.caijiajia.lendengine.lendapply.service.routecache.util.LendRouteCacheKeyBuilder;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import com.alibaba.fastjson.JSON;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

import static cn.caijiajia.lendengine.lendapply.service.routecache.util.LendRouteCacheBuilder.*;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendRouteCacheOperationImpl implements ILendRouteCacheOperation {

    @Autowired
    private NewCacheService cacheService;

    @Autowired
    private ConfigFunctions configFunctions;

    @VisibleForTesting
    static String calcCacheKey(LendRouteV3Bo lendRouteV3Bo) {
        HashFunction hashFunction = Hashing.sha256();
        HashCode hashCodeObj = hashFunction.newHasher()
                .putObject(lendRouteV3Bo, LendRouteCacheKeyBuilder.FUNNEL)
                .hash();
        String hashCode = hashCodeObj.toString();
        return LendRouteV3Utils.buildCacheKeyV4(lendRouteV3Bo.getBizSerial(), hashCode);
    }

    @Override
    public LendRouteCacheFetchResp fetch(LendRouteCacheFetchReq req) {
        LendRouteV3Bo lendRouteBo = req.getLendRouteBo();
        String cacheKey = LendRouteV3Utils.buildOrGetCacheKey(lendRouteBo);
        LendRouteCacheResp cacheResp = fetchCacheData(cacheKey);
        LendRouteCacheFetchResp resp = new LendRouteCacheFetchResp();
        resp.setCacheResp(cacheResp);
        resp.setCacheKey(cacheKey);
        return resp;
    }

    @Override
    public RedisCacheSaveResp save(LendRouteCacheSaveReq req) {
        LendRouteV4Config lendRouteV4Config = configFunctions.lendRouteV4Config();
        LendRouteV4Config.LendRoute lendRoute = lendRouteV4Config.fetchLendRoute();
        String cacheKey = LendRouteV3Utils.buildOrGetCacheKey(req.getLendRouteContextV3().getLendRouteBoV3());
        LendRouteCacheRedisDto cacheRedisDto = buildLendRouteCacheRedisDto(req.getLendRouteContextV3());
        return doSaveRedis(lendRoute, cacheKey, cacheRedisDto);
    }

    private RedisCacheSaveResp doSaveRedis(LendRouteV4Config.LendRoute lendRoute, String cacheKey, LendRouteCacheRedisDto cacheRedisDto) {
        try {
            cacheService.set(cacheKey, JSON.toJSONString(cacheRedisDto), lendRoute.getCacheRedisTimeoutTime(), TimeUnit.SECONDS);
            return buildLendRouteCacheSaveRespForSuccess(cacheKey);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("Redis缓存借款路由结果时发生异常", cacheKey, lendRoute));
            return buildLendRouteCacheSaveRespForException(cacheKey, e);
        }
    }

    private LendRouteCacheResp fetchCacheData(String cacheKey) {
        String data = cacheService.get(cacheKey);
        LendRouteV4Config lendRouteV4Config = configFunctions.lendRouteV4Config();
        LendRouteV4Config.LendRoute lendRoute = lendRouteV4Config.fetchLendRoute();
        LendRouteCacheResp rawCacheResp = JSON.parseObject(data, LendRouteCacheResp.class);
        return LendRouteCacheBuilder.solveLendRouteCacheFetchResp(lendRoute, rawCacheResp);
    }
}
