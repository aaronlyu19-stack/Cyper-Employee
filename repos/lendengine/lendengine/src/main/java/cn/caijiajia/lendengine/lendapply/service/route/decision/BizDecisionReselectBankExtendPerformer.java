package cn.caijiajia.lendengine.lendapply.service.route.decision;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.api.IBizDecisionReselectBankExtendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.dto.BizDecisionReselectBankExtendReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.service.BizDecisionReselectBankExtendResolverFactory;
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
public class BizDecisionReselectBankExtendPerformer {

    @Autowired
    private BizDecisionReselectBankExtendResolverFactory bizDecisionReselectBankExtendResolverFactory;

    public Map<String, Object> fetchReqFacts(LendApplyCommitInput input, LendApplyBo lendApplyBo, List<BizDecisionBankRouteElementEnum> factProvidedList) {
        BizDecisionReselectBankExtendReq req = buildBizDecisionReq(input, lendApplyBo);
        return simpleResolveFactsInput(factProvidedList, req);
    }

    private <T extends IElementProvided> Map<String, Object> simpleResolveFactsInput(List<T> factProvidedList, BizDecisionReselectBankExtendReq req) {
        Map<String, Object> factsInput = Maps.newHashMap();
        for (IElementProvided fact : factProvidedList) {
            String key = fact.getKey();
            IBizDecisionReselectBankExtendInputResolver resolver = bizDecisionReselectBankExtendResolverFactory.resolve(key);
            String value = ignoreException(() -> resolver.resolve(req), resolver);
            factsInput.put(key, value);
        }
        return factsInput;
    }

    private BizDecisionReselectBankExtendReq buildBizDecisionReq(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        BizDecisionReselectBankExtendReq req = new BizDecisionReselectBankExtendReq();
        req.setInput(input);
        req.setLendApplyBo(lendApplyBo);
        return req;
    }

    private <T> T ignoreException(Supplier<T> supplier, IElementProvider elementProvider) {
        try {
            return supplier.get();
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("重资产放款轮询时，丘比特路由外部输入项构建发生异常",
                    elementProvider.elementProvided().getKey(), elementProvider.elementProvided().getCaption()));
            return null;
        }
    }
}
