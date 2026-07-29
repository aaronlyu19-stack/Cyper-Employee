package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.builder;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyBizFlowContext;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyBizFlowReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyReq;
import com.google.common.collect.Maps;

import java.time.LocalDateTime;

/**
 * @author limingliang
 */
public class GeneralStrategyBuilder {

    private GeneralStrategyBuilder() {
    }

    public static <T> GeneralStrategyBizFlowReq<T> buildGeneralStrategyBizFlowReq(GeneralStrategyReq<T> req) {
        GeneralStrategyBizFlowContext bizFlowContext = new GeneralStrategyBizFlowContext();
        bizFlowContext.setBizSerial(req.getBizSerial());
        bizFlowContext.fetchTime().setLaunchTime(LocalDateTime.now());

        GeneralStrategyBizFlowReq<T> bizFlowReq = new GeneralStrategyBizFlowReq<>();
        bizFlowReq.setBizSerial(req.getBizFlowBizSerial());
        bizFlowReq.setGeneralStrategyReq(req);
        bizFlowReq.setBizFlowContext(bizFlowContext);
        bizFlowReq.setFacts(Maps.newHashMap());

        return bizFlowReq;
    }

}
