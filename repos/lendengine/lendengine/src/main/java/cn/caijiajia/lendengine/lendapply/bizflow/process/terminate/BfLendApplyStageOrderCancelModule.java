package cn.caijiajia.lendengine.lendapply.bizflow.process.terminate;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_STAGE_ORDER_CANCEL)
public class BfLendApplyStageOrderCancelModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private LoanMapService loanMapService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        loanMapService.cancelLoanCoreOrder(input.getUid(), input.getBizSerial());
        loanCoreService.simpleCancelOrderV2(input.getBizSerial(), BizFlowFieldGetter.loanAuditRejected(lendApplyBo), BizFlowFieldGetter.lendAmount(input, lendApplyBo), lendApplyBo.fetchLoanAudit().getApiRejectHlOwner());
        // 重转轻灰度
        processContext.getFacts().put(BizFlowConstants.H_2_L_STRATEGY_TRANSFER_FLAG, lendApplyBo.isHeavyToLightTestGray());
        return createSuccessProcessResult();
    }
}
