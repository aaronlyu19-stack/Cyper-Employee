package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendfailed;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendFailedPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants.BizDecisionDoLendFailedActionEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants.BizDecisionDoLendFailedElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.resolver.output.BizDecisionDoLendFailedOutputActionResolver;
import cn.caijiajia.lendengine.lendapply.util.valextend.ValueExtend;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_AFTER_RESELECT_BANK_PROCEED)
public class BfLendApplyDecisionAfterReselectBankProceedModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private BizDecisionDoLendFailedPerformer bizDecisionDoLendFailedPerformer;

    @Autowired
    private BizDecisionDoLendFailedOutputActionResolver outputActionResolver;

    @Autowired
    private LoanMapService loanMapService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        Map<String, Object> factsOutput = bizDecisionDoLendFailedPerformer.separateFactsForOutput(processContext, Lists.newArrayList(
                BizDecisionDoLendFailedElementEnum.DO_LEND_FAILED_ACTION
        ));
        if (null != context.getInput()) {
            loanMapService.reAuditStrategy(context.getInput().getUid(), context.getInput().getBizSerial());
        }
        BizDecisionDoLendFailedActionEnum action = calcAction(factsOutput);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_LEND_FAILED_PROCEED, action.name());
        return createSuccessProcessResult();
    }

    private BizDecisionDoLendFailedActionEnum calcAction(Map<String, Object> factsOutput) {
        ValueExtend<BizDecisionDoLendFailedActionEnum> action = outputActionResolver.resolve(factsOutput);
        if (action == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("决策流程-资方放款失败后，未正确响应指定结果", factsOutput));
            return BizDecisionDoLendFailedActionEnum.DEFAULT;
        }
        Optional<BizDecisionDoLendFailedActionEnum> actionOptional = action.fetchVal();
        if (!actionOptional.isPresent()) {
            LELog.warn(log, null, () -> LogPayLoad.of("决策流程-资方放款失败后，未正确响应指定结果", factsOutput));
            return BizDecisionDoLendFailedActionEnum.DEFAULT;
        }
        return actionOptional.get();
    }
}
