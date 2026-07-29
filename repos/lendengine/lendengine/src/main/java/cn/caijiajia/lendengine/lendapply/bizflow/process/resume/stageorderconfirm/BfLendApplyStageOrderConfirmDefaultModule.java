package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.stageorderconfirm;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.LoanCoreStageOrderConfirmService;
import cn.caijiajia.lendengine.service.loan.NewConfirmOrderReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_STAGE_ORDER_CONFIRM_DEFAULT)
public class BfLendApplyStageOrderConfirmDefaultModule extends BfLendApplyStageOrderConfirmBaseModule {

    @Autowired
    private LoanCoreStageOrderConfirmService loanCoreStageOrderConfirmService;

    @Override
    protected NewConfirmOrderReq buildNewConfirmOrderReq(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        return loanCoreStageOrderConfirmService.buildNewConfirmOrderReq(input, lendApplyBo);
    }
}
