package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendflashpay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl.BfBizCommonResolver;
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
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_DO_LEND_PREVIOUS_FLASH_PAY)
public class BfLendApplyDecisionDoLendPreviousFlashPayModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;

    @Autowired
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;

    @Autowired
    private BfBizCommonResolver bfBizCommonResolver;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        bfBizCommonResolver.refreshPricingAndFeeRate(input, lendApplyBo);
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
                BizDecisionDoLendElementEnum.ORDER_NO,
                BizDecisionDoLendElementEnum.PRODUCT_CD
        ));
        return createSuccessProcessResult();
    }
}
