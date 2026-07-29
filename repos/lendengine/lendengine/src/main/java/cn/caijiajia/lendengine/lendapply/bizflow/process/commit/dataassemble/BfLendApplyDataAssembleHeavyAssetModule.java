package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.constant.UseDebitCardScene;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@SuppressWarnings("java:S110")
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DATA_ASSEMBLE_HEAVY_ASSET)
public class BfLendApplyDataAssembleHeavyAssetModule extends BfLendApplyDataAssembleCommonModule {

    @Autowired
    private SafetyRpc safetyRpc;

    @Autowired
    private BfBizResolverFactory bfBizResolverFactory;

    @Autowired
    private ILendBizCacheOperation lendBizCacheOperation;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();

        assembleTime(lendApplyBo.fetchTime());
        assembleRequestParam(lendApplyBo, input);
        assembleAccount(lendApplyBo.fetchAccount(), input);
        assembleLimit(lendApplyBo, input);
        //获取年化利率,增加埋点数据
        assembleLendRecordDataBo(lendApplyBo, input, LoanServiceMapLeSceneEnum.HEAVY_DATA_ASSEMBLE.getCode());
        switchCard(lendApplyBo, input);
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
    protected void assembleLendApplyBo(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        super.assembleLendApplyBo(lendApplyBo, input);
        lendApplyBo.setTnqBillCountBeforeLend(safetyRpc.queryTnqBillCount(input.getUid()));
        lendApplyBo.setIsFirstLend(BizFlowFieldGetter.firstLend(lendApplyBo));
    }


    @Override
    public void assembleAccount(LendApplyBo.Account account, LendApplyCommitInput input) {
        super.assembleAccount(account, input);
        account.setProduct(calcProduct(account, input));
        calcAccountTypeByProductCd(account);
    }

    private void switchCard(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        CardBo lendCard = bizFlowBizPojoGetter.safetyLendCard(input, lendApplyBo);

        // 判断资方是否仅支持储蓄卡
        boolean isOnlyDebit = functions.isSupportDebit(lendRecordData.getBank(), lendRecordData.getAssetId(), UseDebitCardScene.LEND.name());
        if (isOnlyDebit && CardType.CREDIT.name().equals(lendCard.getCardType())) {
            lendRecordData.setLendCardId(lendRecordData.getRepayCardId());
            lendBizCacheOperation.clear(input.getBizSerial(), LendBizCacheEnum.LEND_CARD);
        }
    }

}
