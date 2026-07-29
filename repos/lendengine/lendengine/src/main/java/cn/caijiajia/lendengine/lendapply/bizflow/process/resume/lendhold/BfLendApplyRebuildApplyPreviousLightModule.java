package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.util.IDUtils;
import lombok.extern.slf4j.Slf4j;


/**
 * @Auther: handian
 * @Date: 2022/03/29 10:22 上午
 * @Description:
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_REBUILD_APPLY_LIGHT_PREVIOUS)
public class BfLendApplyRebuildApplyPreviousLightModule extends AbstractLendApplyCommitBizFlowService {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        lendApplyBo.fetchBankRoute().getBankInfo().setBizSerial(IDUtils.genId());
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS, Boolean.TRUE);
        return createSuccessProcessResult();
    }
}
