package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.BfLendApplyDataAssembleDefaultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;

/**
 * @author handian
 * @Date 2022/4/11 16:23
 * @Description: 获取额度并校验(轻资产预借款) {@link BfLendApplyDataAssembleDefaultModule}
 */
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_LIMIT_DATA_ASSEMBLE_AND_CHECK)
public class BfLendApplyLimitDataAssembleAndCheckModule extends BfLendApplyDataAssembleCommonModule {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        assembleLimit(lendApplyBo, input);
        lendApplyBo.fetchAccount().getPreAvailableLimit();
        BizFlowFieldGetter.lendAmount(input, lendApplyBo);
        // 轻资产授信后，额度校验结束需要清除
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.PRE_LIGHT_LOAN);
        if (BizFlowFieldGetter.lendAmount(input, lendApplyBo) > lendApplyBo.fetchAccount().getPreAvailableLimit()) {
            if (LendTypeCode.isLightPreLoan(input.getLendType())) {
                lendApplyBo.setLendResultReason("可用额度小于借款额度");
            }
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.EXCEED_LIMIT);
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.AMOUNT_LIMIT_CHECK_SUCCESS, Boolean.TRUE);
        return createSuccessProcessResult();
    }

    @Override
    protected void assembleLimit(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        super.assembleLimit(lendApplyBo, input);
        assembleAvailableLimitLightAsset(lendApplyBo.fetchAccount(), input);
    }
}
