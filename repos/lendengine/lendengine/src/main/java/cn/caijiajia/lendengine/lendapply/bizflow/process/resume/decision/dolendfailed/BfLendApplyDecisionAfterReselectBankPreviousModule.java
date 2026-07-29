package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendfailed;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendFailedPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants.BizDecisionDoLendFailedElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_AFTER_RESELECT_BANK_PREVIOUS)
public class BfLendApplyDecisionAfterReselectBankPreviousModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private BizDecisionDoLendFailedPerformer bizDecisionDoLendFailedPerformer;

    @Autowired
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {

        if (null != context.getInput()) {
            FlowTraceContextThreadLocal.addUid(context.getInput().getUid());
            FlowTraceContextThreadLocal.addNo(context.getInput().getBizSerial());
        }

        bizDecisionSimplePerformer.removeFacts(processContext.getFacts(), Lists.newArrayList(
                BizDecisionDoLendFailedElementEnum.OUTPUT,
                BizDecisionDoLendFailedElementEnum.DO_LEND_FAILED_ACTION
        ));

        bizDecisionDoLendFailedPerformer.assembleFactsForInput(processContext, Lists.newArrayList(
                BizDecisionDoLendFailedElementEnum.BANK,
                BizDecisionDoLendFailedElementEnum.UID
        ));
        return createSuccessProcessResult();
    }
}
