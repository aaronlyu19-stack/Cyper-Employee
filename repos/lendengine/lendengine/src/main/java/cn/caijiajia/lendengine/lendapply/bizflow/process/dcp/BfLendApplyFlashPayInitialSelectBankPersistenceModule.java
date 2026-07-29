package cn.caijiajia.lendengine.lendapply.bizflow.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_FLASH_PAY_INITIAL_SELECT_BANK_PERSISTENCE)
public class BfLendApplyFlashPayInitialSelectBankPersistenceModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        facadeLendApplySpecialRepository.updateBankDirectly(input.getBizSerial(), lendApplyBo);

        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.SELECTED_BANK, lendRecordDataBo.getBank());
        return createSuccessProcessResult();
    }
}
