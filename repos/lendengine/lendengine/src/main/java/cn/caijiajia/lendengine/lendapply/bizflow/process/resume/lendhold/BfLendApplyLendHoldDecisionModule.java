package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lend.v3.MagicQueryFunctionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_LEND_HOLD_DECISION)
public class BfLendApplyLendHoldDecisionModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private ILendHoldService lendHoldService;

    @Autowired
    private MagicQueryFunctionService magicQueryFunctionService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        // 交易白名单
        if (magicQueryFunctionService.whiteListCheck(context.getInput().getUid())) {
            return createSuccessProcessResult();
        }
        lendHoldService.isLendHoldV2(input, lendApplyBo);
        return createSuccessProcessResult();
    }
}
