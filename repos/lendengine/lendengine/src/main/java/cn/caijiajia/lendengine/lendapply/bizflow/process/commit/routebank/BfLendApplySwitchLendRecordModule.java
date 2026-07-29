package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.constant.UseDebitCardScene;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyRepositoryBuilder;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lendapply.LendApplyExtFieldConstants;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.util.IDUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_SWITCH_LEND_RECORD)
public class BfLendApplySwitchLendRecordModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;

    @Autowired
    private BfBizResolverFactory bfBizResolverFactory;

    @Autowired
    private LendengineFunctions functions;

    @Autowired
    private ILendBizCacheOperation lendBizCacheOperation;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBoOld = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBoNew = JSON.parseObject(JSON.toJSONString(lendApplyBoOld), LendApplyBo.class);

        updateLendRecordDataBoForNextBank(input, lendApplyBoNew);
        switchCard(lendApplyBoNew, input);
        LendRecord lendRecordNew = LendApplyRepositoryBuilder.buildLendRecord(input, lendApplyBoNew);

        lendengineProducer.sendSwitchoverRouteBankMsg(lendRecordNew);

        facadeLendApplySpecialRepository.switchAfterRouteBank(input.getBizSerial(), lendApplyBoOld, lendApplyBoNew, lendRecordNew);
        context.setLendApplyBo(lendApplyBoNew);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.SELECTED_BANK, lendApplyBoNew.fetchLendRecordDataBo().getBank());
        return createSuccessProcessResult();
    }

    public void switchCard(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        Optional.ofNullable(input.getLendCardId())
                .map(lendCardId -> lendBizCacheProxyService.safetyLendCard(input.getBizSerial(), lendCardId, LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE))
                .ifPresent(lendCard -> {
                    // 判断资方是否仅支持储蓄卡
                    boolean isOnlyDebit = functions.isSupportDebit(lendRecordData.getBank(), lendRecordData.getAssetId(), UseDebitCardScene.LEND.name());
                    if (isOnlyDebit && CardType.CREDIT.name().equals(lendCard.getCardType())) {
                        lendRecordData.setLendCardId(lendRecordData.getRepayCardId());
                        lendBizCacheOperation.clear(input.getBizSerial(), LendBizCacheEnum.LEND_CARD);
                    }
                });
    }

    /**
     * 变更时需要考虑该方法是否需要变更
     * <p>
     * {@link BfLendApplyDataAssembleCommonModule#assembleLendRecordDataBo(LendApplyBo, LendApplyCommitInput)}
     */
    @SuppressWarnings("JavadocReference")
    public void updateLendRecordDataBoForNextBank(LendApplyCommitInput input, LendApplyBo lendApplyBoNew) {
        lendApplyBoNew.setLendRecordDataBo(buildLendRecordDataBo(input, lendApplyBoNew));
        lendApplyBoNew.getExtField().put(LendApplyExtFieldConstants.KEY_LEND_RECORD_BIZ_SERIAL, lendApplyBoNew.fetchLendRecordDataBo().getBizSerial());
    }

    private LendApplyBo.LendRecordDataBo buildLendRecordDataBo(LendApplyCommitInput input, LendApplyBo lendApplyBoNew) {
        LendApplyBo.BankRoute bankRoute = lendApplyBoNew.fetchBankRoute();
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = bankRoute.getBankInfo();

        LendApplyBo.LendRecordDataBo lendRecordDataBoOld = lendApplyBoNew.fetchLendRecordDataBo();
        LendApplyBo.LendRecordDataBo lendRecordDataBoNew = new LendApplyBo.LendRecordDataBo();
        lendApplyBoNew.setLendRecordDataBo(lendRecordDataBoNew);

        lendRecordDataBoNew.setReselectBank(Boolean.TRUE);
        // 重新轮询资方后，用户定价不变
        lendRecordDataBoNew.setAnnualFeeRate(lendRecordDataBoOld.getAnnualFeeRate());

        lendRecordDataBoNew.setBizSerial(calcBizSerial(bankInfo));
        lendRecordDataBoNew.setBank(bankInfo.getBank());
        lendRecordDataBoNew.setAssetId(bankInfo.getAssetId());
        lendRecordDataBoNew.setUserAccType(facadeFundConfigClient.userAccTypeCode(lendRecordDataBoNew.getBank()));

        bfBizResolverFactory.resolve(lendApplyBoNew.fetchAccount().getBizType())
                .dataAssembleModuleForLendRecord(input, lendApplyBoNew, LoanServiceMapLeSceneEnum.HEAVY_RESELECT.getCode());
        return lendRecordDataBoNew;
    }

    private String calcBizSerial(LendApplyBo.BankRoute.RouteBankInfo bankInfo) {
        if (bankInfo.getBizSerial() != null) {
            return bankInfo.getBizSerial();
        }

        LELog.warn(log, null, () -> "此逻辑不应该走到 bankInfo#getBizSerial");
        return IDUtils.genId();
    }
}
