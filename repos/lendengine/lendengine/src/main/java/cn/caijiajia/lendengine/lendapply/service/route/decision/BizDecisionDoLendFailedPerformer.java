package cn.caijiajia.lendengine.lendapply.service.route.decision;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.SimpleBankInfo;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.route.decision.constants.BizDecisionRuleEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.api.IBizDecisionDoLendFailedInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants.BizDecisionDoLendFailedElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.dto.BizDecisionDoLendFailedReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.service.BizDecisionDoLendFailedResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BizDecisionDoLendFailedPerformer {

    @Autowired
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;

    @Autowired
    private BizDecisionDoLendFailedResolverFactory bizDecisionDoLendFailedResolverFactory;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    public void assembleFactsForInput(ProcessContext<LendApplyCommitContext> processContext, List<BizDecisionDoLendFailedElementEnum> factProvidedList) {
        LendApplyCommitContext context = processContext.getRequestParam();
        Map<String, Object> facts = processContext.getFacts();
        BizDecisionDoLendFailedReq req = buildBizDecisionReq(context);

        Map<String, String> factsInput = simpleResolveFactsInput(factProvidedList, req);

        facts.putAll(factsInput);
    }

    public Map<String, Object> separateFactsForOutput(ProcessContext<LendApplyCommitContext> processContext, List<BizDecisionDoLendFailedElementEnum> factProvidedList) {
        Map<String, Object> facts = processContext.getFacts();
        return bizDecisionSimplePerformer.resolveFactsOutput(factProvidedList, facts, BizDecisionRuleEnum.AFTER_RESELECT_BANK.getCaption());
    }

    private <T extends IElementProvided> Map<String, String> simpleResolveFactsInput(List<T> factProvidedList, BizDecisionDoLendFailedReq req) {
        Map<String, String> factsInput = Maps.newHashMap();
        for (IElementProvided fact : factProvidedList) {
            String key = fact.getKey();
            IBizDecisionDoLendFailedInputResolver resolver = bizDecisionDoLendFailedResolverFactory.resolve(key);
            String value = resolver.resolve(req);
            factsInput.put(key, value);
        }
        return factsInput;
    }

    private BizDecisionDoLendFailedReq buildBizDecisionReq(LendApplyCommitContext context) {
        BizDecisionDoLendFailedReq req = new BizDecisionDoLendFailedReq();
        req.setInput(context.getInput());
        req.setLendApplyBo(context.getLendApplyBo());
        req.setFailedBankList(assembleBankInfoList(context.getLendApplyBo()));
        return req;
    }

    private List<SimpleBankInfo> assembleBankInfoList(LendApplyBo lendApplyBo) {
        List<LendRecord> lendRecordList = facadeLendApplySpecialRepository.fetchLendRecordFailedAfterSwitchBank(lendApplyBo, Boolean.FALSE);
        return lendRecordList.stream().map(lendRecord -> {
            SimpleBankInfo info = new SimpleBankInfo();
            info.setBank(lendRecord.getAssetBank());
            info.setAssetId(lendRecord.getAssetProductId());
            return info;
        }).collect(Collectors.toList());
    }
}
