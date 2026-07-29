package cn.caijiajia.lendengine.service.lend.v4.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteCacheBo;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitorLendRouteV4;
import cn.caijiajia.lendengine.lendapply.service.routecache.ILendRouteCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.req.LendRouteCacheSaveReq;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheLaunchCheckResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.RedisCacheSaveResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.service.LendRouteCacheChecker;
import cn.caijiajia.lendengine.lendapply.service.routecache.util.LendRouteCacheBuilder;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LendRouteCacheProceedService extends BizFlowLendService {

    @Autowired
    private ILendRouteCacheOperation lendRouteCacheOperation;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public String getBizNodeName() {
        return "借款路由缓存后置处理";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        LendRouteV3Resp lendRouteV3Resp = context.getLendRouteV3Resp();
        LendRouteCacheBo lendRouteCacheBo = context.fetchLendRouteCacheBo();
        LendRouteCacheLaunchCheckResp previousCheckResp = LendRouteCacheChecker.launchCheck(context.getLendRouteBoV3());
        if (!previousCheckResp.isCacheEnabled()) {
            LendRouteCacheBuilder.assembleLendRouteCacheBoForProceedCheckInvalid(lendRouteCacheBo, previousCheckResp);
            return createSuccessProcessResult();
        }

        if (!lendRouteResultValid(lendRouteV3Resp, lendRouteCacheBo)) {
            LeLogMonitorLendRouteV4.lendRouteV4CacheTail(context);
            return createSuccessProcessResult();
        }

        RedisCacheSaveResp redisCacheSaveResp = lendRouteCacheOperation.save(LendRouteCacheSaveReq.builder()
                .lendRouteContextV3(context)
                .build());
        LendRouteCacheBuilder.assembleLendRouteCacheBoForProceedCacheSaveResult(lendRouteCacheBo, redisCacheSaveResp);
        LeLogMonitorLendRouteV4.lendRouteV4CacheTail(context);
        return createSuccessProcessResult();
    }

    private boolean lendRouteResultValid(LendRouteV3Resp lendRouteV3Resp, LendRouteCacheBo lendRouteCacheBo) {
        if (StringUtils.isBlank(lendRouteV3Resp.getAssetBank()) ||
                StringUtils.isBlank(lendRouteV3Resp.getAssetProductId())) {

            lendRouteCacheBo.setTailCacheStatus(LendRouteCacheBo.CacheSaveStatus.NOT_SAVE);
            lendRouteCacheBo.setTailSaveDesc("未路由出资方 : "
                    + lendRouteV3Resp.getAssetBank() + "-" + lendRouteV3Resp.getAssetProductId());
            return false;
        }
        return true;
    }
}
