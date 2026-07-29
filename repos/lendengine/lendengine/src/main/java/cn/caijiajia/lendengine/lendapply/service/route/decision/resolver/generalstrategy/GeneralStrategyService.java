package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IBizDecisionGeneralStrategyInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IGeneralStrategyParamReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants.BizDecisionGeneralEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyBizFlowReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.service.BizDecisionGeneralResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class GeneralStrategyService {

    @Autowired
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;

    @Autowired
    private BizDecisionGeneralResolverFactory bizDecisionGeneralResolverFactory;

    @SuppressWarnings("unchecked")
    public <T extends IGeneralStrategyParamReq> Map<String, String> fetchFactsForInput(GeneralStrategyBizFlowReq<T> bizFlowReq, List<IElementProvided> factProvidedList) {
        T bizContext = bizFlowReq.getGeneralStrategyReq().getBizContext();
        BizDecisionGeneralEnum bizDecisionGeneralEnum = bizFlowReq.getGeneralStrategyReq().getBizDecisionGeneralEnum();
        Map<String, String> factsInput = Maps.newHashMap();

        for (IElementProvided fact : factProvidedList) {
            String key = fact.getKey();
            IBizDecisionGeneralStrategyInputResolver<T> resolver = (IBizDecisionGeneralStrategyInputResolver<T>) bizDecisionGeneralResolverFactory.resolve(bizDecisionGeneralEnum, key);
            String value = ignoreException(() -> resolver.resolve(bizContext), resolver, bizDecisionGeneralEnum);
            factsInput.put(key, value);
        }
        return factsInput;
    }

    public Map<String, Object> separateFactsForOutput(Map<String, Object> facts, List<IElementProvided> factProvidedList, BizDecisionGeneralEnum bizDecisionGeneralEnum) {
        return bizDecisionSimplePerformer.resolveFactsOutput(factProvidedList, facts, bizDecisionGeneralEnum.getCaption());
    }

    private <T> T ignoreException(Supplier<T> supplier, IElementProvider elementProvider, BizDecisionGeneralEnum bizDecisionGeneralEnum) {
        try {
            return supplier.get();
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("输入项构建发生异常「" + bizDecisionGeneralEnum.getCaption() + "」",
                    elementProvider.elementProvided().getKey(), elementProvider.elementProvided().getCaption()));
            return null;
        }
    }
}
