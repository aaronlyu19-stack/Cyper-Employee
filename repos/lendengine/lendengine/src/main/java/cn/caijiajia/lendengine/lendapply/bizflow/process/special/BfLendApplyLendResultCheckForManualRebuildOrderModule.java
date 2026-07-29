package cn.caijiajia.lendengine.lendapply.bizflow.process.special;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_RESULT_CHECK_FOR_MANUAL_REBUILD_ORDER)
public class BfLendApplyLendResultCheckForManualRebuildOrderModule extends AbstractLendApplyCommitBizFlowService {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        Optional<Boolean> dockingLendProcessSuccess = BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS);

        if (dockingLendProcessSuccess.isPresent() && Boolean.TRUE.equals(dockingLendProcessSuccess.get())) {
            return createSuccessProcessResult();
        }
        throw ExceptionUtils.newClientException(ErrorRspCode.DOCKING_LEND_FAILURE_NOT_SUPPORTED);
    }
}
