package cn.caijiajia.lendengine.lendapply.bizflow.process.terminate;

import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEConstants;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.mq.LendResultMsg;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.TransStatusType;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.loanaudit.LoanAuditExtendTeFlagElementResolver;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.adapter.TransLogMsgAdapter;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loanutil.bo.CardBinBo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_RECORD_MAKE_FAILURE)
public class BfLendApplyRecordMakeFailureModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    protected BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private LendengineProducer lendengineProducer;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;
    @Autowired
    private TransLogMsgAdapter transLogMsgAdapter;

    @Autowired
    private BfBizResolverFactory bfBizResolverFactory;

    @Autowired
    private LoanAuditExtendTeFlagElementResolver loanAuditExtendTeFlagElementResolver;

    @Autowired
    private Configs configs;

    @Autowired
    private ILendApplyService lendApplyService;


    @Autowired
    private LoanMapService loanMapService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        Boolean reselectBankSuccess = BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.REBUILD_ORDER_PERSISTENCE_SUCCESS).orElse(null);
        if (BooleanUtils.isNotTrue(reselectBankSuccess)) {
            loanMapService.heavyToLightFailed(input.getUid(), context.getLendApplyBo() != null ? context.getLendApplyBo().getParentBizSerial() : input.getBizSerial());
        }
        bfBizResolverFactory.resolve(lendApplyBo.fetchAccount().getBizType()).processBeforeRecordMakeFailureModule(input, lendApplyBo);
        String lendFailReason = lendApplyBo.getLendResultReason();
        LendApply lendApply = facadeLendApplyRepository.getLendApply(input.getBizSerial(), true);
        if (lendApply == null) {
            return createErrorProcessResultWithMonitor(processContext, ErrorRspCode.LEND_APPLY_NOT_FOUND.getMsg());
        }
        LendRecord lendRecord = lendApplyProxyRepository.fetchLendRecordByLendApply(lendApply).orElse(null);

        calcLendData(lendApply, lendRecord, context);

        boolean riskTeFlag = updateRiskTeFlag(input.getBizSerial(), lendApplyBo.fetchLoanAudit().fetchExtendResult());
        lendApplyProxyRepository.makeFailure(lendApply, lendRecord, lendFailReason);
        sendMsg(input, lendApplyBo, riskTeFlag);
        return createSuccessProcessResult();
    }

    public void sendMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, boolean riskTeFlag) {
        if (BizFlowFieldGetter.manualRebuildOrder(input, lendApplyBo)) {
            LELog.error(log, null, () -> LogPayLoad.of("手动重建订单, 主动跳过放款结果短信", input));
            return;
        }
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        String lendFailReason = lendApplyBo.getLendResultReason();
        CardBo lendCard;
        try {
            lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("获取放款卡信息失败", input));
            lendCard = null;
        }
        boolean isDlLend = configFunctions.isDlLendAssetId(lendRecordDataBo.getAssetId());

        LendResultMsg lendResultMsg = buildFailLendResultMsg(input, lendApplyBo, isDlLend, lendFailReason);
        if (!isDlLend && lendRecordDataBo.getUserAccType() == UserAccTypeCode.LIGHT_ASSET) {
            CreditInfoMsg infoMsg = bankGatewayProxyService.queryCreditInfo(CreditInfoDto.builder()
                    .uid(input.getUid())
                    .channel(lendRecordDataBo.getBank())
                    .build());
            lendResultMsg.setCreditAvailableLimit(infoMsg.getCreditAvailableLimit());
        }

        lendResultMsg.setRiskTeFlag(riskTeFlag ? "1" : "0");
        LELog.debug(log, () -> LogPayLoad.of("借款结果消息「新流程」", lendResultMsg));
        lendengineProducer.sendLendResultMsg(lendResultMsg);
        transLogMsgAdapter.sendTransLogMsg(input, lendApplyBo, lendCard, TransStatusType.LEND_FAILED);
    }

    private void calcLendData(LendApply lendApply, LendRecord lendRecord, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.LoanAudit loanAudit = lendApplyBo.fetchLoanAudit();
        if (BooleanUtils.isTrue(loanAudit.getAuditSubmitFailed())) {
            lendApply.setApplyStatus(LendApplyStatus.lendFailed);
        } else if (BizFlowFieldGetter.loanAuditRejected(lendApplyBo)) {
            lendApply.setApplyStatus(LendApplyStatus.rejected);
        } else {
            lendApply.setApplyStatus(LendApplyStatus.lendFailed);
        }

        if (lendRecord != null) {
            lendRecord.setLendStatus(LendStatus.lendFailed);
            lendRecord.setLendSnapshot(LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        }
    }

    /**
     * 当拒绝时，判断是否有返回TE_FLAG标记字段
     */
    private boolean updateRiskTeFlag(String bizSerial, Map<String, Object> extendResult) {
        String teFlag = loanAuditExtendTeFlagElementResolver.resolveFormExtendContext(extendResult);
        if (teFlag == null) {
            return false;
        }
        // 如果有值，更新到t_extension
        LendApply lendApply = facadeLendApplyRepository.getLendApply(bizSerial, true);
        Map<String, Object> extFieldMap = lendApply.getExtField();
        extFieldMap.put(LEConstants.LE_STORE_RISK_AUDIT_TE_FLAG_KEY, teFlag);
        extFieldMap.put("orderNo", lendApply.getOrderNo());
        extFieldMap.put("uid", lendApply.getUid());
        facadeLendApplySpecialRepository.updateLendApplyExtension(lendApply.getExtNo(), extFieldMap);

        return configFunctions.realRiskTECodeListContains(teFlag);
    }

    public LendResultMsg buildFailLendResultMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, boolean isDlLend, String filedReason) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.Time time = lendApplyBo.fetchTime();
        LendApplyBo.Amount amount = lendApplyBo.fetchAmount();
        LendApplyBo.LoanAudit loanAudit = lendApplyBo.fetchLoanAudit();
        boolean isLoanAuditRejected = LoanAuditStatusEnum.REJECT == loanAudit.fetchAuditStatusBeforeDockingLend();
        LendStatusCode lendStatusCode = isLoanAuditRejected ? LendStatusCode.rejected : LendStatusCode.lendFailed;
        boolean auditOvertime = BooleanUtils.isTrue(time.getLendAuditOvertime());

        Optional<CardBo> lendCard;
        try {
            lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("获取放款卡信息失败", input));
            lendCard = Optional.empty();
        }
        BizTypeCode bizType = account.getBizType();

        LendResultMsg lendResultMsg = LendResultMsg.builder()
                .lastLendRecordBizSerial(lendRecordDataBo.getBizSerial())
                .submitBizSerial(lendApplyBo.getParentBizSerial())
                .assetBank(lendRecordDataBo.getBank())
                .assetProductId(lendRecordDataBo.getAssetId())
                .uid(input.getUid())
                .availableLimit(account.getPreAvailableLimit())
                .lendCardBankName(lendCard.map(CardBinBo::getBankName).orElse(null))
                .assetBankName(Optional.ofNullable(lendRecordDataBo.getBank()).map(BankEnum::valueOf).map(BankEnum::getBankName).orElse(null))
                .lendCardTailNo(lendCard.map(item -> StringUtils.right(item.getCardNo(), 4)).orElse(null))
                .orderNo(lendApplyBo.getStageOrderNo())
                //    .firstOrderNo(lendApplyBo.getStageOrderNo())
                .lendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .stage(BizFlowFieldGetter.stage(input, lendApplyBo))
                .bizType(bizType == null ? "" : bizType.name())
                .failedReason(filedReason)
                .dlLend(isDlLend)
                .auditedOvertime(auditOvertime)
                .trigger(isDlLend ? LendUtils.getDLTriggerByLendFailReason(filedReason) : null)
                .lendStatus(lendStatusCode)
                .lendSource(LendSourceService.transferToAlias(lendApplyBo.getLendSource()))
                .lendTime(TradeUtils.nvl(time.getDoLendTime(), time.getApplyTime()))
                .applyTime(time.getApplyTime())
                .extField(lendApplyBo.getExtField())
                .orderType(OrderTypeEnum.NORMAL.name())
                .lendType(BizFlowFieldGetter.lendType(input).name())
                .applyPrincipal(amount.getApplyPrincipal())
                .reducePrincipal(amount.getReducePrincipal())
                .bizTypeTag(input.getBizTypeTag())
                .build();
        if (StringUtils.equals(lendApplyBo.getParentBizSerial(), input.getBizSerial())) {
            lendResultMsg.setFirstOrderNo(lendApplyBo.getStageOrderNo());
        } else {
            //第一次创建的订单信息
            LendApply lendApply = lendApplyService.getByBizSerial(lendApplyBo.getParentBizSerial(), false);
            if (lendApply != null) {
                lendResultMsg.setFirstOrderNo(lendApply.getOrderNo());
            }
        }
        // 构建权益信息
        if (lendApplyBo.fetchEquityInfo().isHasUsedEquity()) {
            LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
            lendResultMsg.setEquityProductCd(equityInfo.getEquityProductCd());
            lendResultMsg.setEquityToken(equityInfo.getEquityToken());
        }
        LendUtils.buildFlashPayInfo(input, lendApplyBo, lendResultMsg, configs);
        return lendResultMsg;
    }
}
