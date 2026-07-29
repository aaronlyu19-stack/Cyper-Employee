package cn.caijiajia.lendengine.lendapply.service.routecache.service;

import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheLaunchCheckResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.util.LendRouteCacheBuilder;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import org.apache.commons.lang3.BooleanUtils;

/**
 * @author limingliang
 */
public class LendRouteCacheChecker {

    private LendRouteCacheChecker() {
    }

    public static LendRouteCacheLaunchCheckResp launchCheck(LendRouteV3Bo lendRouteBoV3) {
        if (LendRouteWayEnum.POLL == lendRouteBoV3.getLendRouteWay()) {
            return LendRouteCacheBuilder.buildLaunchCheckRespForDisabled("借款轮询");
        }
        if (LendSourceService.isApi(lendRouteBoV3.getLendSource())) {
            return LendRouteCacheBuilder.buildLaunchCheckRespForDisabled("API渠道: " + lendRouteBoV3.getLendSource());
        }
        if (LendTypeCode.PRELOAN.name().equals(lendRouteBoV3.getLendType())) {
            return LendRouteCacheBuilder.buildLaunchCheckRespForDisabled("预借款");
        }
        if (BooleanUtils.isNotTrue(lendRouteBoV3.getFirstTimeRoute()) && BooleanUtils.isNotTrue(lendRouteBoV3.getAsyncRoute())) {
            return LendRouteCacheBuilder.buildLaunchCheckRespForDisabled("非首次进入路由(且非异步路由)");
        }
        return LendRouteCacheBuilder.buildLaunchCheckRespForEnabled();
    }
}
