package cn.caijiajia.lendengine.lendapply.service.routecache.util;

import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.lendengine.common.bo.LendRouteCacheBo;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.LendRouteCacheStatusEnum;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheRedisDto;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.*;
import cn.caijiajia.lendengine.util.DateUtil;
import org.apache.logging.log4j.util.Strings;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author limingliang
 */
public class LendRouteCacheBuilder {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private LendRouteCacheBuilder() {
    }

    public static LendRouteCacheLaunchCheckResp buildLaunchCheckRespForDisabled(String disabledMsg) {
        LendRouteCacheLaunchCheckResp resp = new LendRouteCacheLaunchCheckResp();
        resp.setCacheEnabled(false);
        resp.setDisabledMsg(disabledMsg);
        return resp;
    }

    public static LendRouteCacheLaunchCheckResp buildLaunchCheckRespForEnabled() {
        LendRouteCacheLaunchCheckResp resp = new LendRouteCacheLaunchCheckResp();
        resp.setCacheEnabled(true);
        resp.setDisabledMsg("缓存可用");
        return resp;
    }

    public static void assembleLendRouteCacheBoForPreviousCheckInvalid(LendRouteCacheBo lendRouteCacheBo, LendRouteCacheLaunchCheckResp previousCheckResp) {
        lendRouteCacheBo.setHeadCacheStatus(LendRouteCacheStatusEnum.DISABLED);
        lendRouteCacheBo.setHeadCacheDesc(previousCheckResp.getDisabledMsg());
    }

    public static void assembleLendRouteCacheBoForProceedCheckInvalid(LendRouteCacheBo lendRouteCacheBo, LendRouteCacheLaunchCheckResp previousCheckResp) {
        lendRouteCacheBo.setTailCacheStatus(LendRouteCacheBo.CacheSaveStatus.NOT_SAVE);
        lendRouteCacheBo.setTailSaveDesc(previousCheckResp.getDisabledMsg());
    }

    public static void assembleLendRouteCacheBoForPreviousFetchCacheResp(LendRouteCacheBo lendRouteCacheBo, LendRouteCacheFetchResp cacheFetchResp) {
        LendRouteCacheResp cacheResp = cacheFetchResp.getCacheResp();
        lendRouteCacheBo.setHeadCacheStatus(cacheResp.getCacheStatus());
        lendRouteCacheBo.setHeadDateTime(cacheResp.getDateTime());
        lendRouteCacheBo.setHeadCacheDesc(cacheResp.getStatusDesc());
        lendRouteCacheBo.setCacheKey(cacheFetchResp.getCacheKey());
    }

    public static void assembleLendRouteCacheBoForProceedCacheSaveResult(LendRouteCacheBo lendRouteCacheBo, RedisCacheSaveResp redisCacheSaveResp) {
        lendRouteCacheBo.setTailCacheStatus(redisCacheSaveResp.isSuccess() ?
                LendRouteCacheBo.CacheSaveStatus.SUCCESS : LendRouteCacheBo.CacheSaveStatus.FAILED);
        lendRouteCacheBo.setTailSaveDesc(redisCacheSaveResp.getFailMsg());
        lendRouteCacheBo.setCacheKey(redisCacheSaveResp.getCacheKey());
    }

    public static LendRouteCacheResp solveLendRouteCacheFetchResp(LendRouteV4Config.LendRoute lendRoute, LendRouteCacheResp cacheResp) {
        if (cacheResp == null) {
            cacheResp = new LendRouteCacheResp();
            cacheResp.setCacheStatus(LendRouteCacheStatusEnum.INVALID);
            cacheResp.setStatusDesc("缓存为空");
            return cacheResp;
        }

        if (!lendRoute.getCacheEnabled()) {
            cacheResp = new LendRouteCacheResp();
            cacheResp.setCacheStatus(LendRouteCacheStatusEnum.DISABLED);
            cacheResp.setStatusDesc("缓存未开启");
            return cacheResp;
        }

        String cacheDateTimeStr = cacheResp.getDateTime();
        LocalDateTime cacheDateTime = LocalDateTime.parse(cacheResp.getDateTime(), FORMATTER);
        if (DateUtil.overtimeSeconds(cacheDateTime, lendRoute.getCacheBizTimeoutTime())) {
            cacheResp = new LendRouteCacheResp();
            cacheResp.setCacheStatus(LendRouteCacheStatusEnum.INVALID);
            cacheResp.setStatusDesc("缓存超时：" + cacheDateTimeStr + "，超时秒数：" + lendRoute.getCacheBizTimeoutTime());
            return cacheResp;
        }

        cacheResp.setCacheStatus(LendRouteCacheStatusEnum.VALID);
        cacheResp.setStatusDesc(Strings.EMPTY);
        return cacheResp;
    }


    public static LendRouteCacheRedisDto buildLendRouteCacheRedisDto(LendRouteContextV3 lendRouteContextV3) {
        LendRouteCacheRedisDto cacheRedisDto = new LendRouteCacheRedisDto();
        cacheRedisDto.setData(lendRouteContextV3);
        cacheRedisDto.setDateTime(FORMATTER.format(LocalDateTime.now()));
        return cacheRedisDto;
    }

    public static CustomerStrategyV4CacheRedisDto buildCustomerStrategyV4CacheRedisDto(CommonResp commonResp) {
        CustomerStrategyV4CacheRedisDto cacheRedisDto = new CustomerStrategyV4CacheRedisDto();
        cacheRedisDto.setData(commonResp);
        cacheRedisDto.setDateTime(FORMATTER.format(LocalDateTime.now()));
        return cacheRedisDto;
    }

    public static RedisCacheSaveResp buildLendRouteCacheSaveRespForSuccess(String cacheKey) {
        return RedisCacheSaveResp.builder()
                .cacheKey(cacheKey)
                .success(true)
                .failMsg(Strings.EMPTY)
                .build();
    }

    public static RedisCacheSaveResp buildLendRouteCacheSaveRespForException(String cacheKey, Exception e) {
        return RedisCacheSaveResp.builder()
                .cacheKey(cacheKey)
                .success(false)
                .failMsg(e.getMessage())
                .build();
    }

}
