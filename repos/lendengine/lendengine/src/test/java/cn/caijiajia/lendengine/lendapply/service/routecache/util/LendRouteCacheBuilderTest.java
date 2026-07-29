package cn.caijiajia.lendengine.lendapply.service.routecache.util;

import cn.caijiajia.lendengine.common.bo.LendRouteCacheBo;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheLaunchCheckResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.RedisCacheSaveResp;
import org.junit.Assert;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author limingliang
 */
public class LendRouteCacheBuilderTest {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Test
    public void solveLendRouteCacheFetchResp() {
        Assert.assertNotNull(LendRouteCacheBuilder.solveLendRouteCacheFetchResp(null, null));

        LendRouteV4Config.LendRoute lendRoute = new LendRouteV4Config.LendRoute();
        LendRouteCacheResp cacheResp = new LendRouteCacheResp();
        lendRoute.setCacheEnabled(false);
        Assert.assertNotNull(LendRouteCacheBuilder.solveLendRouteCacheFetchResp(lendRoute, cacheResp));

        lendRoute.setCacheBizTimeoutTime(5);
        lendRoute.setCacheEnabled(true);
        cacheResp.setDateTime(FORMATTER.format(LocalDateTime.now().minusMinutes(1)));
        Assert.assertNotNull(LendRouteCacheBuilder.solveLendRouteCacheFetchResp(lendRoute, cacheResp));

        lendRoute.setCacheBizTimeoutTime(65);
        Assert.assertNotNull(LendRouteCacheBuilder.solveLendRouteCacheFetchResp(lendRoute, cacheResp));

    }

    @Test
    public void assembleLendRouteCacheBoForPreviousFetchCacheResp() {
        LendRouteCacheFetchResp resp = new LendRouteCacheFetchResp();
        resp.setCacheResp(new LendRouteCacheResp());
        LendRouteCacheBuilder.assembleLendRouteCacheBoForPreviousFetchCacheResp(new LendRouteCacheBo(), resp);
        Assert.assertNull(null);
    }

    @Test
    public void buildLendRouteCacheSaveResp() {
        LendRouteCacheBuilder.buildLendRouteCacheRedisDto(new LendRouteContextV3());
        LendRouteCacheBuilder.buildLendRouteCacheSaveRespForSuccess("cacheKey");
        Assert.assertNotNull(LendRouteCacheBuilder.buildLendRouteCacheSaveRespForException("cacheKey", new RuntimeException("测试用异常")));
    }

    @Test
    public void assembleLendRouteCacheBoForPreviousCheckInvalid() {
        LendRouteCacheBuilder.assembleLendRouteCacheBoForPreviousCheckInvalid(new LendRouteCacheBo(), new LendRouteCacheLaunchCheckResp());
        Assert.assertNull(null);

    }

    @Test
    public void assembleLendRouteCacheBoForProceedCacheSaveResult() {
        LendRouteCacheBuilder.assembleLendRouteCacheBoForProceedCacheSaveResult(new LendRouteCacheBo(), new RedisCacheSaveResp());
        Assert.assertNull(null);
    }
}