package cn.caijiajia.lendengine.lendapply.bizflow.process.commit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.base.BfLendApplyRecordPersistenceCommonModule;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_RECORD_PERSISTENCE)
public class BfLendApplyRecordPersistenceModule extends BfLendApplyRecordPersistenceCommonModule {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApply lendApply = super.buildLendApply(context.getInput(), context.getLendApplyBo());
        return super.doPersistence(processContext, context, () -> facadeLendApplySpecialRepository.saveLendApply(lendApply));
    }

}
