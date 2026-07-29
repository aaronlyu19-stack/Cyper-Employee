package cn.caijiajia.lendengine.lendapply.bizflow.process.deprecate;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liMingLiang
 */
@Slf4j
//@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_COMMIT_AUDIT_SUCCESS_PROCEED)
public class BfLendApplyCommitAuditSuccessProceedModule extends AbstractLendApplyCommitBizFlowService {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        lendApplyBo.updateLendResultReason("资方审核通过");

        facadeLendApplyRepository.updateLendRecord(lendRecordData.getBizSerial(),
                LendStatus.dockingAudited,
                lendApplyBo.getLendResultReason(),
                LendApplyEntranceBuilder.buildSnapshotForLendRecord(context.getLendApplyBo()));
        return createSuccessProcessResult();
    }
}
