package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_LEND_HOLD_WAITING)
public class BfLendApplyLendHoldWaitingModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private ILendHoldService lendHoldService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();

        LendApply lendApply = facadeLendApplyRepository.getLendApply(input.getBizSerial(), false);

        boolean lendHoldEnabled = LendApplyStatus.isLendHold(lendApply.getApplyStatus());
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LEND_HOLD_ENABLED, lendHoldEnabled);

        if (!lendHoldEnabled) {
            return createSuccessProcessResult();
        }

        if (lendHoldService.releaseLendHoldV2(lendApply, context.getLendApplyBo())) {
            return createSuccessProcessResult();
        }

        return createPausedProcessResult("借款hold帐中");
    }
}
