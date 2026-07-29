package cn.caijiajia.lendengine.lendapply.bizflow.process.deprecate;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liMingLiang
 */
@Slf4j
//@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DOCKING_AUDIT_SUBMIT)
public class BfLendApplyDockingAuditSubmitModule extends AbstractLendApplyCommitBizFlowService {


    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();

        // 资方审核提交后待完成
        lendApplyBo.updateLendResultReason("资方审核已提交");
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.lending, lendApplyBo.getLendResultReason());
        facadeLendApplyRepository.updateLendRecord(input.getBizSerial(), LendStatus.dockingAuditing, lendApplyBo.getLendResultReason());
        return createSuccessProcessResult();
    }
}
