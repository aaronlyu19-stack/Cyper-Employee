package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.base.BfLendApplyStageOrderTryCommonModule;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_STAGE_ORDER_TRY_FLASH_PAY)
public class BfLendApplyStageOrderTryFlashPayModule extends BfLendApplyStageOrderTryCommonModule {

    @Override
    protected boolean stageOrderTryForStageOrder(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        try {
            lendRecordDataBo.setBank(BankEnum.FOCUS_LOAN.name());
            lendRecordDataBo.setAssetId(BankEnum.FOCUS_LOAN.name());

            loanCoreStageOrderTryService.createOrderForBill(input, lendApplyBo);
            return true;
        } finally {
            lendRecordDataBo.setBank(null);
            lendRecordDataBo.setAssetId(null);
        }
    }
}
