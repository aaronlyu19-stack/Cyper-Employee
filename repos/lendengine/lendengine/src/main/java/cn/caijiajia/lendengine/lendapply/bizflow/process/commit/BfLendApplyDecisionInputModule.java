package cn.caijiajia.lendengine.lendapply.bizflow.process.commit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl.BfBizCommonResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 决策输入项整理
 *
 * @author 付晓飞
 * @date 2025/7/21 10:28
 */
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DECISION_INPUT)
public class BfLendApplyDecisionInputModule extends AbstractLendApplyCommitBizFlowService {


    @Autowired
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;

    @Autowired
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;

    @Autowired
    private BfBizCommonResolver bfBizCommonResolver;

    @Autowired
    private LoanMapService loanMapService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        bizDecisionDoLendPerformer.assembleFactsForInput(processContext, Lists.newArrayList(
                BizDecisionDoLendElementEnum.LEND_AMOUNT,
                BizDecisionDoLendElementEnum.BANK,
                BizDecisionDoLendElementEnum.ASSET_ID,
                BizDecisionDoLendElementEnum.ACTUAL_ANNUAL_FEE_RATE,
                BizDecisionDoLendElementEnum.STAGE,
                BizDecisionDoLendElementEnum.ORDER_NO,
                BizDecisionDoLendElementEnum.REPAY_CARD_NO,
                BizDecisionDoLendElementEnum.REPAY_CARD_NO_SIGN_CHANNELS,
                BizDecisionDoLendElementEnum.PRODUCT_CD,
                BizDecisionDoLendElementEnum.CARD_BANK,
                BizDecisionDoLendElementEnum.APPLY_PRINCIPLE,
                BizDecisionDoLendElementEnum.PRINCIPLE,
                BizDecisionDoLendElementEnum.BIZ_TYPE_TAG,
                // 策略入参新增权益相关参数
                BizDecisionDoLendElementEnum.HIT_EQUITY_FLAG,
                BizDecisionDoLendElementEnum.HAS_USED_EQUITY,
                BizDecisionDoLendElementEnum.EXPOSE_EQUITY_PRODUCT_CLASS,
                BizDecisionDoLendElementEnum.CAN_USE_EQUITY,
                BizDecisionDoLendElementEnum.ASSET_SUPPORT_BENEFITS,
                BizDecisionDoLendElementEnum.RISK_PRICING,
                BizDecisionDoLendElementEnum.BUSINESS_TYPE,
                BizDecisionDoLendElementEnum.LEND_TYPE,
                BizDecisionDoLendElementEnum.LEND_ROUTE_WAY,
                BizDecisionDoLendElementEnum.LEND_SOURCE
        ));
        return createSuccessProcessResult();
    }

}
