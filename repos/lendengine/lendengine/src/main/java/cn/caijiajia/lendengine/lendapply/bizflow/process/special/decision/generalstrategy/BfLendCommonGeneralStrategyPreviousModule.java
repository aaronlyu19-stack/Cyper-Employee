package cn.caijiajia.lendengine.lendapply.bizflow.process.special.decision.generalstrategy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommonBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyBizFlowContext;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_COMMON_GENERAL_STRATEGY_PREVIOUS)
public class BfLendCommonGeneralStrategyPreviousModule extends AbstractLendApplyCommonBizFlowService<GeneralStrategyBizFlowContext> {

    @Override
    public ProcessResult process(ProcessContext<GeneralStrategyBizFlowContext> processContext, GeneralStrategyBizFlowContext context) {
        context.fetchTime().setStrategyStartTime(LocalDateTime.now());
        return createSuccessProcessResult();
    }
}
