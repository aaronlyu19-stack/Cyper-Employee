package cn.caijiajia.lendengine.service.lendplan;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.lendengine.bo.LendPlanCacheQueryReq;
import cn.caijiajia.lendengine.bo.LendPlanCacheSaveReq;
import cn.caijiajia.lendengine.bo.LendPlanResp;
import cn.caijiajia.lendengine.bo.LendPlanRespCache;
import cn.caijiajia.lendengine.common.constant.LendRouteCacheStatusEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheRedisDto;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheResp;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.RedisCacheSaveResp;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.lendengine.lendapply.service.customerstragetycache.util.CustomerStrategyV4CacheBuilder.*;

/**
 * 借款方案缓存实现
 *
 * @author gyk
 * @date 2022/12/5 3:02 PM
 */
@Service
@Slf4j
public class LendPlanCacheImpl {


    @Autowired
    private NewCacheService cacheService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendPropertyValidator validator;

    public RedisCacheSaveResp save(LendPlanCacheSaveReq req) {
        validator.validate(req);
        String cacheKey = LendRouteV3Utils.buildCacheKeyLendPlan(req.getUid(), req.getLoanLifeToken());
        Map<String, Object> heavyLendPlanConfig = configs.getHeavyLendPlanConfig();
        //缓存时间
        Integer cacheTimeOut = Integer.valueOf(String.valueOf(heavyLendPlanConfig.get("cacheTimeOut")));
        //是否开启缓存
        boolean cacheSwitch = Boolean.parseBoolean(String.valueOf(heavyLendPlanConfig.get("cacheSwitch")));
        if (BooleanUtils.isFalse(cacheSwitch)) {
            return buildLendRouteCacheSaveRespForFail(cacheKey, "经营计划借款方案缓存未开启");
        }
        CustomerStrategyV4CacheRedisDto cacheRedisDto = buildCustomerStrategyV4CacheRedisDto(req.getCommonResp());
        return doSaveRedis(cacheKey, cacheTimeOut, cacheRedisDto);
    }

    public CustomerStrategyV4CacheFetchResp fetch(LendPlanCacheQueryReq req) {
        validator.validate(req);
        String cacheKey = LendRouteV3Utils.buildCacheKeyLendPlan(req.getUid(), req.getLoanLifeToken());
        CustomerStrategyV4CacheResp cacheResp = queryRedis(cacheKey);
        CustomerStrategyV4CacheFetchResp resp = new CustomerStrategyV4CacheFetchResp();
        resp.setCacheResp(cacheResp);
        resp.setCacheKey(cacheKey);
        return resp;
    }

    private RedisCacheSaveResp doSaveRedis(String cacheKey, Integer cacheTimeOut, CustomerStrategyV4CacheRedisDto cacheRedisDto) {
        try {
            cacheService.set(cacheKey, JSON.toJSONString(cacheRedisDto), cacheTimeOut, TimeUnit.SECONDS);
            return buildLendRouteCacheSaveRespForSuccess(cacheKey);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("Redis缓存经营计划借款营销方案时发生异常", cacheKey));
            return buildLendRouteCacheSaveRespForFail(cacheKey, e.getMessage());
        }
    }

    private CustomerStrategyV4CacheResp queryRedis(String cacheKey) {
        String data = cacheService.get(cacheKey);
        //是否开启缓存
        Map<String, Object> heavyLendPlanConfig = configs.getHeavyLendPlanConfig();
        boolean cacheSwitch = Boolean.parseBoolean(String.valueOf(heavyLendPlanConfig.get("cacheSwitch")));
        CustomerStrategyV4CacheResp cacheResp = JSON.parseObject(data, CustomerStrategyV4CacheResp.class);
        if (null == cacheResp) {
            cacheResp = new CustomerStrategyV4CacheResp();
            cacheResp.setCacheStatus(LendRouteCacheStatusEnum.INVALID);
            cacheResp.setStatusDesc("经营计划借款方案缓存为空");
            return cacheResp;
        }
        if (BooleanUtils.isFalse(cacheSwitch)) {
            cacheResp = new CustomerStrategyV4CacheResp();
            cacheResp.setCacheStatus(LendRouteCacheStatusEnum.DISABLED);
            cacheResp.setStatusDesc("经营计划借款方案缓存未开启");
            return cacheResp;
        }
        cacheResp.setCacheStatus(LendRouteCacheStatusEnum.VALID);
        cacheResp.setStatusDesc(Strings.EMPTY);
        return cacheResp;
    }

    public void saveBusiness(LendPlanResp lendPlanResp, CustomerStrategyV4Req req, BizflowResp bizflowResp) {
        String cacheKey = LendRouteV3Utils.buildCacheKeyBusinessLendPlan(req.getUid(), req.getBizSerial());
        Map<String, Object> heavyLendPlanConfig = configs.getHeavyLendPlanConfig();
        //缓存时间
        int cacheTimeOut = Integer.parseInt(String.valueOf(heavyLendPlanConfig.get("cacheTimeOut")));
        //是否开启缓存
        boolean cacheSwitch = Boolean.parseBoolean(String.valueOf(heavyLendPlanConfig.get("cacheSwitch")));
        if (BooleanUtils.isFalse(cacheSwitch)) {
            return;
        }
        try {
            LendPlanRespCache lendPlanRespCache = LendPlanRespCache.builder().lendPlanResp(lendPlanResp).bizKey(bizflowResp.getBizKey()).versionNo(bizflowResp.getVersionNo()).build();
            cacheService.set(cacheKey, JSON.toJSONString(lendPlanRespCache), cacheTimeOut, TimeUnit.SECONDS);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("Redis缓存经营计划借款营销方案时发生异常-经营计划返回", cacheKey));
        }
    }

    public LendPlanRespCache queryBusiness(String uid, String loanLifeToken) {
        String cacheKey = LendRouteV3Utils.buildCacheKeyBusinessLendPlan(uid, loanLifeToken);
        try {
            String result = cacheService.get(cacheKey);
            if (StringUtils.isNotBlank(result)) {
                return JSON.parseObject(result, LendPlanRespCache.class);
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("Redis获取经营计划借款营销方案时发生异常-经营计划返回", cacheKey));
        }
        return null;
    }
}
