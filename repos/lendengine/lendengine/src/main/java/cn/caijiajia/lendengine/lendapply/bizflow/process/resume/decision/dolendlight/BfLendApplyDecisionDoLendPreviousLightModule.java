package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendlight;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_DO_LEND_PREVIOUS_LIGHT)
public class BfLendApplyDecisionDoLendPreviousLightModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;

    @Autowired
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        bizDecisionSimplePerformer.removeFacts(processContext.getFacts(), Lists.newArrayList(
                BizDecisionDoLendElementEnum.OUTPUT,
                BizDecisionDoLendElementEnum.DOCKING_DO_LEND
        ));

        bizDecisionDoLendPerformer.assembleFactsForInput(processContext, Lists.newArrayList(
                BizDecisionDoLendElementEnum.LEND_AMOUNT,
                BizDecisionDoLendElementEnum.BANK,
                BizDecisionDoLendElementEnum.ASSET_ID,
                BizDecisionDoLendElementEnum.ACTUAL_ANNUAL_FEE_RATE,
                BizDecisionDoLendElementEnum.STAGE,
                BizDecisionDoLendElementEnum.REPAY_CARD_NO,
                BizDecisionDoLendElementEnum.ORDER_NO
        ));
        return createSuccessProcessResult();
    }
}
