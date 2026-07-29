package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendlight;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.output.BizDecisionDoLendOutputDockingDoLendResolver;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_DO_LEND_PROCEED_LIGHT)
public class BfLendApplyDecisionDoLendProceedLightModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;

    @Autowired
    private BizDecisionDoLendOutputDockingDoLendResolver outputDockingDoLendResolver;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        Map<String, Object> factsOutput = bizDecisionDoLendPerformer.separateFactsForOutput(processContext, Lists.newArrayList(
                BizDecisionDoLendElementEnum.DOCKING_DO_LEND
        ));
        boolean decisionDockingDoLend = calcForDockingDoLend(factsOutput);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, decisionDockingDoLend);
        return createSuccessProcessResult();
    }

    private boolean calcForDockingDoLend(Map<String, Object> factsOutput) {
        Boolean decisionDockingDoLend = outputDockingDoLendResolver.resolve(factsOutput);
        if (decisionDockingDoLend == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("决策流程-执行放款「轻资产」，未正确响应指定结果", factsOutput));
            return true;
        }
        return decisionDockingDoLend;
    }
}
