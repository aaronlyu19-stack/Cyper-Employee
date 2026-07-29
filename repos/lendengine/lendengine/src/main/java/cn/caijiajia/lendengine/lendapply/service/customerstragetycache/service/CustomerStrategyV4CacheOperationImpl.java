package cn.caijiajia.lendengine.lendapply.service.customerstragetycache.service;

import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.ICustomerStrategyV4CacheOperation;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.req.CustomerStrategyV4CacheFetchReq;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.req.CustomerStrategyV4CacheSaveReq;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheRedisDto;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheResp;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.util.CustomerStrategyV4CacheBuilder;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.RedisCacheSaveResp;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

import static cn.caijiajia.lendengine.lendapply.service.customerstragetycache.util.CustomerStrategyV4CacheBuilder.*;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class CustomerStrategyV4CacheOperationImpl implements ICustomerStrategyV4CacheOperation {

    @Autowired
    private NewCacheService cacheService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private LendPropertyValidator validator;

    @Override
    public CustomerStrategyV4CacheFetchResp fetch(CustomerStrategyV4CacheFetchReq req) {
        validator.validate(req);
        String cacheKey = LendRouteV3Utils.buildCacheKeyCustomerStrategyV4(req.getUid(), req.getBizType(), req.getLendType());
        CustomerStrategyV4CacheResp cacheResp = fetchCacheData(cacheKey);
        CustomerStrategyV4CacheFetchResp resp = new CustomerStrategyV4CacheFetchResp();
        resp.setCacheResp(cacheResp);
        resp.setCacheKey(cacheKey);
        return resp;
    }

    @Override
    public RedisCacheSaveResp save(CustomerStrategyV4CacheSaveReq req) {
        validator.validate(req);
        String cacheKey = LendRouteV3Utils.buildCacheKeyCustomerStrategyV4(req.getUid(), req.getBizType(), req.getLendType());

        LendRouteV4Config lendRouteV4Config = configFunctions.lendRouteV4Config();
        LendRouteV4Config.CustomerStrategy customerStrategy = lendRouteV4Config.fetchCustomerStrategy();
        if (!customerStrategy.getRedisDowngraded()) {
            return buildLendRouteCacheSaveRespForFail(cacheKey, "缓存未开启");
        }
        CustomerStrategyV4CacheRedisDto cacheRedisDto = buildCustomerStrategyV4CacheRedisDto(req.getCommonResp());
        return doSaveRedis(customerStrategy, cacheKey, cacheRedisDto);
    }

    private RedisCacheSaveResp doSaveRedis(LendRouteV4Config.CustomerStrategy customerStrategy, String cacheKey, CustomerStrategyV4CacheRedisDto cacheRedisDto) {
        try {
            cacheService.set(cacheKey, JSON.toJSONString(cacheRedisDto), customerStrategy.getCacheRedisTimeoutTime(), TimeUnit.SECONDS);
            return buildLendRouteCacheSaveRespForSuccess(cacheKey);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("Redis缓存借款营销方案时发生异常", cacheKey, customerStrategy));
            return buildLendRouteCacheSaveRespForFail(cacheKey, e.getMessage());
        }
    }

    private CustomerStrategyV4CacheResp fetchCacheData(String cacheKey) {
        String data = cacheService.get(cacheKey);
        LendRouteV4Config lendRouteV4Config = configFunctions.lendRouteV4Config();
        LendRouteV4Config.CustomerStrategy customerStrategy = lendRouteV4Config.fetchCustomerStrategy();
        CustomerStrategyV4CacheResp rawCacheResp = JSON.parseObject(data, CustomerStrategyV4CacheResp.class);
        return CustomerStrategyV4CacheBuilder.solveCustomerStrategyV4CacheFetchResp(customerStrategy, rawCacheResp);
    }
}
