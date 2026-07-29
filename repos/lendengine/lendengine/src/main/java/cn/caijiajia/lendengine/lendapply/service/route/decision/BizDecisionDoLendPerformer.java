package cn.caijiajia.lendengine.lendapply.service.route.decision;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.route.decision.constants.BizDecisionRuleEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.service.BizDecisionDoLendResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
public class BizDecisionDoLendPerformer {

    @Autowired
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;

    @Autowired
    private BizDecisionDoLendResolverFactory bizDecisionDoLendResolverFactory;

    public void assembleFactsForInput(ProcessContext<LendApplyCommitContext> processContext, List<BizDecisionDoLendElementEnum> factProvidedList) {
        LendApplyCommitContext context = processContext.getRequestParam();
        Map<String, Object> facts = processContext.getFacts();
        BizDecisionDoLendReq req = buildBizDecisionLendApplyReq(context);

        Map<String, String> factsInput = simpleResolveFactsInput(factProvidedList, req);

        facts.putAll(factsInput);
    }

    public Map<String, Object> separateFactsForOutput(ProcessContext<LendApplyCommitContext> processContext, List<BizDecisionDoLendElementEnum> factProvidedList) {
        Map<String, Object> facts = processContext.getFacts();
        return bizDecisionSimplePerformer.resolveFactsOutput(factProvidedList, facts, BizDecisionRuleEnum.DO_LEND_PREVIOUS.getCaption());
    }

    private <T extends IElementProvided> Map<String, String> simpleResolveFactsInput(List<T> factProvidedList, BizDecisionDoLendReq req) {
        Map<String, String> factsInput = Maps.newHashMap();
        for (IElementProvided fact : factProvidedList) {
            String key = fact.getKey();
            IBizDecisionDoLendInputResolver resolver = bizDecisionDoLendResolverFactory.resolve(key);
            String value = ignoreException(() -> resolver.resolve(req), resolver);
            if (StringUtils.contains(key, ",")) {
                String[] keys = StringUtils.split(key, ",");
                for (String k : keys) {
                    factsInput.put(k, value);
                }
            } else {
                factsInput.put(key, value);
            }
            if (BizDecisionDoLendElementEnum.REPAY_CARD_NO == fact) {
                req.setRepayCardNo(value);
            }
        }
        return factsInput;
    }

    private <T> T ignoreException(Supplier<T> supplier, IElementProvider elementProvider) {
        try {
            return supplier.get();
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("首次放款前策略，输入项构建发生异常",
                    elementProvider.elementProvided().getKey(), elementProvider.elementProvided().getCaption()));
            return null;
        }
    }

    private BizDecisionDoLendReq buildBizDecisionLendApplyReq(LendApplyCommitContext context) {
        BizDecisionDoLendReq req = new BizDecisionDoLendReq();
        req.setInput(context.getInput());
        req.setLendApplyBo(context.getLendApplyBo());
        return req;
    }
}
