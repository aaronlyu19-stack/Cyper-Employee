package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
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
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_DO_LEND_PREVIOUS)
public class BfLendApplyDecisionDoLendPreviousModule extends AbstractLendApplyCommitBizFlowService {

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
        if (null != context.getInput()) {
            FlowTraceContextThreadLocal.addUid(context.getInput().getUid());
            FlowTraceContextThreadLocal.addNo(context.getInput().getBizSerial());
        }

        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        loanMapService.fundValidStrategy(input.getUid(), input.getBizSerial());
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
                BizDecisionDoLendElementEnum.ASSET_SUPPORT_BENEFITS,
                BizDecisionDoLendElementEnum.RISK_PRICING

        ));
        try {
            Map<String, Object> map = lendBizCacheProxyService.safetyLendAuditExtendInfo(input.getBizSerial(), LendBizCacheFetchStrategyEnum.DEFAULT, lendApplyBo.getStageOrderNo());
            if (!CollectionUtils.isEmpty(map)) {
                processContext.getFacts().put(BizDecisionDoLendElementEnum.LEND_AUDIT_EXTEND_INFO.getKey(), map);
                Map<String, Object> extField = lendApplyBo.getExtField();
                if (extField == null) {
                    extField = new HashMap<>(1);
                    lendApplyBo.setExtField(extField);
                }
                extField.put(BizDecisionDoLendElementEnum.LEND_AUDIT_EXTEND_INFO.getKey(), map);
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("首次放款前策略，贷中审核信息构建发生异常",
                    lendApplyBo.getStageOrderNo()));
        }
        return createSuccessProcessResult();
    }
}
