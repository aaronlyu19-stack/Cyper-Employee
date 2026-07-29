package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 * 轻资产
 */
@Slf4j
@SuppressWarnings("java:S110")
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DATA_ASSEMBLE_DEFAULT)
public class BfLendApplyDataAssembleDefaultModule extends BfLendApplyDataAssembleCommonModule {

    @Autowired
    private SafetyRpc safetyRpc;

    @Autowired
    private BfBizResolverFactory bfBizResolverFactory;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();

        assembleTime(lendApplyBo.fetchTime());
        assembleRequestParam(lendApplyBo, input);
        assembleAccount(lendApplyBo.fetchAccount(), input);
        if (!LendTypeCode.isLightPreLoan(input.getLendType())) {
            assembleLimit(lendApplyBo, input);
        }
        assembleLendRecordDataBo(lendApplyBo, input, null);
        assembleLendApplyBo(lendApplyBo, input);
        // 构建权益信息
        assembleEquityInfo(lendApplyBo, input);
        assembleActiveRouteBank(lendApplyBo, input);
        lendCacheFailFast(input, lendApplyBo);
        bfBizResolverFactory.resolve(lendApplyBo.fetchAccount().getBizType())
                .dataAssembleModuleForAssembleExtend(input, lendApplyBo);
        return createSuccessProcessResult();
    }

    @Override
    protected void assembleLimit(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        super.assembleLimit(lendApplyBo, input);
        assembleAvailableLimitLightAsset(lendApplyBo.fetchAccount(), input);
    }

    @Override
    protected void assembleLendApplyBo(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        super.assembleLendApplyBo(lendApplyBo, input);
        lendApplyBo.setTnqBillCountBeforeLend(safetyRpc.queryTnqBillCount(input.getUid()));
        lendApplyBo.setIsFirstLend(BizFlowFieldGetter.firstLend(lendApplyBo));
    }

    @Override
    protected void assembleAccount(LendApplyBo.Account account, LendApplyCommitInput input) {
        super.assembleAccount(account, input);
        account.setProduct(calcProduct(account, input));
        calcAccountTypeByBizTypeForLightAsset(account, input);
    }
}
