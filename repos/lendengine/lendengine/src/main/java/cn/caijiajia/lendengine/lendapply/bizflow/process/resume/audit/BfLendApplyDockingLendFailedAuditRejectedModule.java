package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.audit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit.LeLoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DOCKING_LEND_FAILED_AUDIT_REJECTED)
public class BfLendApplyDockingLendFailedAuditRejectedModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private LoanMapService loanMapService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        if (null != input) {
            FlowTraceContextThreadLocal.addUid(input.getUid());
            FlowTraceContextThreadLocal.addNo(input.getBizSerial());
        }
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        loanMapService.secondLoanAuditQuit(input.getUid(), input.getBizSerial());

        LendApplyBo.LoanAudit loanAudit = lendApplyBo.fetchLoanAudit();
        loanAudit.setAuditStatusAfterDockingFailed(LeLoanAuditStatusEnum.REJECT);
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.lending, lendApplyBo.getLendResultReason());
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.FALSE);
        return createSuccessProcessResult();
    }
}
