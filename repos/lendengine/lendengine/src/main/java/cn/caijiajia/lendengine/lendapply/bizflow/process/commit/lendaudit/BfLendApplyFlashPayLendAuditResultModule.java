package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.constant.LendResultType;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.service.BfLendApplyLendAuditFunctions;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_FLASH_PAY_LEND_AUDIT_RESULT)
public class BfLendApplyFlashPayLendAuditResultModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;


    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private BfLendApplyLendAuditFunctions bfLendApplyLendAuditFunctions;

    private static Optional<LoanAuditStatusEnum> resolveLoanAuditStatus(LendApplyBo.LoanAudit loanAudit) {
        LoanAuditStatusEnum loanAuditStatus = loanAudit.fetchAuditStatusBeforeDockingLend();

        if (loanAuditStatus == LoanAuditStatusEnum.PASS || loanAuditStatus == LoanAuditStatusEnum.REJECT || loanAuditStatus == LoanAuditStatusEnum.FAIL) {
            return Optional.of(loanAuditStatus);
        }

        if (BooleanUtils.isTrue(loanAudit.getMsgValid())) {
            loanAudit.setMsgValid(Boolean.FALSE);
            return Optional.of(loanAuditStatus);
        }
        return Optional.empty();
    }

    /**
     * 设计要点：
     * 1. 审核提交后，同步调用该节点时，不查询审核结果
     * 2. 其他情况调用该节点，无法获取审核结果，直接置失败
     */
    @Override
    @SuppressWarnings("DuplicatedCode")
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.LoanAudit loanAudit = lendApplyBo.fetchLoanAudit();

        bfLendApplyLendAuditFunctions.updateLoanAuditResultByMsgReceived(input, loanAudit);
        Optional<LoanAuditStatusEnum> loanAuditStatusResult = resolveLoanAuditStatus(loanAudit);
        loanAudit.setLoanAuditStatus(loanAuditStatusResult.orElse(LoanAuditStatusEnum.REJECT));


        // 审核结果处理
        if (loanAudit.fetchAuditStatusBeforeDockingLend() == LoanAuditStatusEnum.PASS) {
            context.getLendApplyBo().fetchLoanAudit().setLendResultType(LendResultType.COMMON);
            lendApplyBo.updateLendResultReason("风控审核通过");
            facadeLendApplySpecialRepository.updateLendDataForAuditPass(input, lendRecordData, lendApplyBo.getLendResultReason());
            bfLendApplyLendAuditFunctions.sendAuditResultMonitorMsg(input, lendApplyBo);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LOAN_AUDIT_SUCCESS, Boolean.TRUE);
            return createSuccessProcessResult();
        }


        context.getLendApplyBo().fetchLoanAudit().setLendResultType(LendResultType.AUDITING);
        bfLendApplyLendAuditFunctions.assembleLendFailedReason(lendApplyBo, loanAudit.fetchAuditStatusBeforeDockingLend(), false, loanAudit.getAuditSubmitFailed());
        if (!loanAuditStatusResult.isPresent()) {
            lendApplyBo.setLendResultReason("未获取到风控审核结果");
        }
//        facadeLendApplyRepository.updateLendRecord(lendRecordData.getBizSerial(), LendStatus.rejected, lendApplyBo.getLendResultReason());
        bfLendApplyLendAuditFunctions.sendAuditResultMonitorMsg(input, lendApplyBo);
        loanMapService.loanAuditQuit(input.getUid(), input.getBizSerial(), loanAudit.getRejectSource());
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LOAN_AUDIT_SUCCESS, Boolean.FALSE);
        return createSuccessProcessResult();
    }
}