package cn.caijiajia.lendengine.lendapply.service.routecache.service;

import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class LendRouteCacheCheckerTest {

    @Test
    public void previousCheck() {
        LendRouteV3Bo lendRouteV3Bo = new LendRouteV3Bo();
        Assert.assertNotNull(LendRouteCacheChecker.launchCheck(lendRouteV3Bo));

        lendRouteV3Bo = new LendRouteV3Bo();
        lendRouteV3Bo.setLendRouteWay(LendRouteWayEnum.POLL);
        Assert.assertNotNull(LendRouteCacheChecker.launchCheck(lendRouteV3Bo));

        lendRouteV3Bo = new LendRouteV3Bo();
        lendRouteV3Bo.setLendSource(LendSourceCode.API_VIVO.name());
        Assert.assertNotNull(LendRouteCacheChecker.launchCheck(lendRouteV3Bo));

        lendRouteV3Bo = new LendRouteV3Bo();
        lendRouteV3Bo.setLendType(LendTypeCode.PRELOAN.name());
        Assert.assertNotNull(LendRouteCacheChecker.launchCheck(lendRouteV3Bo));
    }
}