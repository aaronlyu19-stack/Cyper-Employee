package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.predicate.ILendCommitPredicate;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundFeeLimitDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundStageFeeRateDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundSupportEquityDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundSupportProductAndSourceDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.service.LendApplyPredicateService;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.output.BizDecisionDoLendOutputDockingDoLendResolver;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 */
@Slf4j
public abstract class BfLendApplyDecisionDoLendProceedModule extends AbstractLendApplyCommitBizFlowService {

    protected final static String DECISION_ERROR_REASON = "决策-执行放款直接失败";
    @Autowired
    protected FundFeeLimitDefender fundFeeLimitDefender;
    @Autowired
    protected FundStageFeeRateDefender fundStageFeeRateDefender;
    @Autowired
    protected FundSupportProductAndSourceDefender fundSupportProductAndSourceDefender;
    @Autowired
    protected FundSupportEquityDefender fundSupportEquityDefender;
    @Autowired
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;
    @Autowired
    private BizDecisionDoLendOutputDockingDoLendResolver outputDockingDoLendResolver;
    @Autowired
    private LendApplyPredicateService lendApplyPredicateService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        Map<String, Object> factsOutput = bizDecisionDoLendPerformer.separateFactsForOutput(processContext, Lists.newArrayList(
                BizDecisionDoLendElementEnum.DOCKING_DO_LEND
        ));
        boolean decisionDockingDoLend = calcForDockingDoLend(factsOutput);
        if (!decisionDockingDoLend) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, Boolean.FALSE);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND_REASON, DECISION_ERROR_REASON);
            return createSuccessProcessResult();
        }
        doCheckAfterDecision(processContext, context);
        return createSuccessProcessResult();
    }

    private boolean calcForDockingDoLend(Map<String, Object> factsOutput) {
        Boolean decisionDockingDoLend = outputDockingDoLendResolver.resolve(factsOutput);
        if (decisionDockingDoLend == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("决策流程-执行放款，未正确响应指定结果", factsOutput));
            return true;
        }
        return decisionDockingDoLend;
    }

    /**
     * 策略后校验
     *
     * @param processContext
     * @param context
     */
    private void doCheckAfterDecision(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        // 利率兜底校验
        boolean checkFlag = true;
        for (ILendCommitPredicate<LendApplyCommitContext, ? extends SimpleLendApplyPredicateInput, ? extends SimpleLendApplyPredicateOutput> predicateService : getPredicateServiceList()) {
            // 资金配置中心利率校验
            SimpleLendApplyPredicateOutput output = lendApplyPredicateService.simplePredicate(predicateService, context);
            checkFlag = output.isValid();
            if (!checkFlag) {
                LELog.warn(log, null, () -> LogPayLoad.of("决策流程-执行放款，利率校验未通过", output, context.getInput().getBizSerial()));
                BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND_REASON, output.getBlockScenePayload().getErrorMessage());
                break;
            }
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, checkFlag);
    }

    public abstract List<ILendCommitPredicate<LendApplyCommitContext, ? extends SimpleLendApplyPredicateInput, ? extends SimpleLendApplyPredicateOutput>> getPredicateServiceList();
}
