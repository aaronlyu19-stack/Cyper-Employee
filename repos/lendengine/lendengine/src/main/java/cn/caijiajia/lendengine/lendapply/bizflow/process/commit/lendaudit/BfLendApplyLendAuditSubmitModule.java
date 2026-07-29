package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.bo.PayBo;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.common.bo.LendAuditMsg;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizCostTimesUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyRepositoryBuilder;
import cn.caijiajia.lendengine.lendapply.service.cutline.LendApplyCutLineAuditCommonService;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountIntegrationGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.LendAuditResultMsgResp;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.safetyrpc.client.CutLineLoanAuditClient;
import cn.caijiajia.lendengine.safetyrpc.client.LoanAuditClient;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.constant.LoanAuditTypeEnum;
import cn.caijiajia.realrisk.common.req.LoanAuditDto;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import cn.caijiajia.repayengine.common.constant.BizTypeTag;
import cn.caijiajia.riskbizcore.common.constant.ExecuteModeEnum;
import cn.caijiajia.riskbizcore.common.req.LoanAuditReq;
import cn.sunline.cls.param.enums.RepayMethod;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_AUDIT_SUBMIT)
public class BfLendApplyLendAuditSubmitModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanAuditClient loanAuditClient;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private ILendBizCacheOperation lendBizCacheOperation;

    @Autowired
    private LendApplyCutLineAuditCommonService lendApplyCutLineAuditCommonService;

    @Autowired
    private CutLineLoanAuditClient cutLineLoanAuditClient;

    @Autowired
    @Qualifier("asyncSaveMatchLogThreadPoolExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private FundConfigService fundConfigService;

    public static LendAuditMsg buildLoanAuditMsg(LendApplyBo lendApplyBo, LendApplyCommitInput input, CardBo lendCard) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendAuditMsg lendAuditMsg = LendAuditMsg.builder()
                .uid(input.getUid())
                .availableLimit(account.getPreAvailableLimit())
                .orderNo(lendApplyBo.getStageOrderNo())
                .totalAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .totalStages(BizFlowFieldGetter.stage(input, lendApplyBo))
                .orderType(OrderTypeEnum.NORMAL.name())
                .businessType(account.getBizType().name())
                .build();

        if (lendCard != null) {
            lendAuditMsg.setBankName(lendCard.getBankName());
            lendAuditMsg.setCardShortNo(StringUtils.right(lendCard.getCardNo(), 4));
            lendAuditMsg.setLendCardBankName(lendCard.getBankName());
        }
        return lendAuditMsg;
    }

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        lendApplyBo.fetchTime().setDoLendAuditTime(Date.from(Instant.now()));
        CardBo lendCardBo = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        LoanAuditTypeEnum loanAuditTypeEnum = calcLoanAuditTypeEnum(lendApplyBo);
        // 是否开启熔断
        final boolean finalFuse = true;
        LoanAuditDto loanAuditDto = buildLoanAuditDto(input, lendApplyBo, lendCardBo, userInfo);
        sendLendStepMonitorMsg(input, lendApplyBo, lendCardBo, userInfo, loanAuditTypeEnum);
        LeLoanAuditResp leLoanAuditResp = loanMapService.lendAuditV2(
                () -> BizCostTimesUtils.monitorAuditV2CostTimes(
                        () -> loanAuditClient.loanAuditSubmitV2(loanAuditDto, lendApplyBo.getRequestParam(), loanAuditTypeEnum, LendSourceService.transferToAlias(lendApplyBo.getLendSource()), finalFuse),
                        lendApplyBo),
                input.getUid(), input.getBizSerial());
        updateCacheForResult(input, leLoanAuditResp);
        LoanAuditResp loanAuditResp = leLoanAuditResp.getLoanAuditResp();
        LendRecord lendRecord = LendApplyRepositoryBuilder.buildLendRecord(input, lendApplyBo);
        facadeLendApplySpecialRepository.saveLendDataAfterLoanAudit(input, lendRecord, "风控审核中");
        facadeMonitorProducer.sendAuditResultMonitorMsg(input, lendApplyBo, loanAuditResp);
        facadeMonitorProducer.sendLendConfirmMsg(input, lendApplyBo);
        sendAuditingMsgIfAuditing(input, lendApplyBo, loanAuditResp);
        lendApplyBo.fetchLoanAudit().setLoanAuditStatus(loanAuditResp.getLoanAuditStatus());
        lendApplyBo.updateLendResultReason(loanAuditResp.getRefuseReason());
        // 风控审核空跑
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.CUT_LINE_AUDIT_DRYRUN_SWITCH, input.getUid(), configs.getFunGraySwitchNew())
                && BfLendApplyFlowEntranceEnum.HEAVY_ASSET.equals(input.getBfLendApplyFlowEntranceEnum())) {
            lendAuditByShuheAsyn(input, lendApplyBo, lendCardBo, userInfo);
        }
        return createSuccessProcessResult();
    }

    protected LoanAuditTypeEnum calcLoanAuditTypeEnum(LendApplyBo lendApplyBo) {
        BizTypeCode bizTypeCode = lendApplyBo.fetchAccount().getBizType();
        if (bizTypeCode == BizTypeCode.FLASH_PAY || bizTypeCode == BizTypeCode.FLASH_PAY_EMPLOYEE) {
            return LoanAuditTypeEnum.QUICK_SYNC;
        }
        return LoanAuditTypeEnum.ASYNC;
    }

    private void updateCacheForResult(LendApplyCommitInput input, LeLoanAuditResp loanAuditResp) {
        LendAuditResultMsgResp lendAuditResultMsgResp = LendAuditResultMsgResp.builder()
                .loanAuditStatus(Optional.ofNullable(loanAuditResp.getLoanAuditResp().getLoanAuditStatus()).map(LoanAuditStatusEnum::name).orElse(null))
                .auditSubmitFailed(loanAuditResp.getAuditSubmitFailed())
                .bizSerial(input.getBizSerial())
                .resolved(Boolean.FALSE)
                .build();

        lendBizCacheOperation.save(input.getBizSerial(), LendBizCacheEnum.LEND_AUDIT_RESULT, lendAuditResultMsgResp.getBizSerial(), lendAuditResultMsgResp);
    }

    private void sendAuditingMsgIfAuditing(LendApplyCommitInput input, LendApplyBo lendApplyBo, LoanAuditResp loanAuditResp) {
        if (loanAuditResp.getLoanAuditStatus() != LoanAuditStatusEnum.AUDIT) {
            return;
        }
        if (BooleanUtils.isTrue(lendApplyBo.getPollingHold())) {
            return;
        }
        CardBo lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        lendengineProducer.sendLoanAuditingMsg(buildLoanAuditMsg(lendApplyBo, input, lendCard));
    }

    protected LoanAuditDto buildLoanAuditDto(LendApplyCommitInput input, LendApplyBo lendApplyBo, CardBo lendCardBo, UserInfo userInfo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        boolean isFirstLend = BizFlowFieldGetter.firstLend(lendApplyBo);

        return LoanAuditDto.builder()
                .amount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .availableLimit(account.getPreAvailableLimit() == null ? 0 : account.getPreAvailableLimit())
                .bankName(Optional.ofNullable(lendCardBo).map(CardBo::getBankName).orElse(null))
                .businessType(BusinessTypeEnum.valueOf(account.getAccountType()))
                .cardNo(Optional.ofNullable(lendCardBo).map(CardBo::getCardNo).orElse(null))
                .firstLend(isFirstLend)
                .lendBank(Optional.ofNullable(lendRecordDataBo.getBank()).orElse(BankEnum.FOCUS_LOAN.name()))
                .mobile(userInfo.getMobile())
                .name(userInfo.getName())
                .orderNo(lendApplyBo.getStageOrderNo())
                .stage(BizFlowFieldGetter.stage(input, lendApplyBo))
                .uid(input.getUid())
                .requestChannel(LEConstants.SYSTEM)
                .extInfo(buildExtInfo(input, lendApplyBo))
                .product(account.getProduct())
                .build();
    }

    private String buildExtInfo(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        PayBo payBo = buildPayBo(input, lendApplyBo);

        payBo.setLeFlowIdentifier(lendApplyBo.getLeFlowIdentifier());
        payBo.setLeFlowBizSerial(input.getBizSerial());
        if (BizTypeTagCode.hasReduceAble(input.getBizTypeTag())) {
            payBo.setPassReduceLabel("1");
        }
        try {
            List<Integer> enableStages = (List<Integer>) MapUtils.getObject(input.getExtField(), "enableStages");
            payBo.setEnableStages(enableStages);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("可用分期列表获取异常", input));
        }
        return JSON.toJSONString(payBo);
    }

    private void sendLendStepMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, CardBo lendCardBo, UserInfo userInfo, LoanAuditTypeEnum loanAuditTypeEnum) {
        try {
            doSendLendStepMonitorMsg(input, lendApplyBo, lendCardBo, userInfo, loanAuditTypeEnum);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "发送调用风控审核监控消息异常");
        }
    }

    private void doSendLendStepMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, CardBo lendCardBo, UserInfo userInfo, LoanAuditTypeEnum loanAuditTypeEnum) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        Map<String, Object> loanAuditMonitor = Maps.newHashMap();
        loanAuditMonitor.put("uid", input.getUid());
        loanAuditMonitor.put("amount", BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        loanAuditMonitor.put("availableLimit", account.getPreAvailableLimit());
        loanAuditMonitor.put("bizType", account.getBizType());
        loanAuditMonitor.put("accountType", BusinessTypeEnum.valueOf(account.getAccountType()));
        loanAuditMonitor.put("cardNo", Optional.ofNullable(lendCardBo).map(CardBo::getCardNo).orElse(null));
        loanAuditMonitor.put("mobile", userInfo.getMobile());
        loanAuditMonitor.put("name", userInfo.getName());
        loanAuditMonitor.put("orderNo", lendApplyBo.getStageOrderNo());
        loanAuditMonitor.put("stage", BizFlowFieldGetter.stage(input, lendApplyBo));
        loanAuditMonitor.put("product", account.getProduct());
        loanAuditMonitor.put("assetBank", lendRecordDataBo.getBank());
        loanAuditMonitor.put("assetProductId", lendRecordDataBo.getAssetId());
        loanAuditMonitor.put("loanAuditTypeEnum", loanAuditTypeEnum);
        loanAuditMonitor.put("lendSource", LendSourceService.transferToAlias(lendApplyBo.getLendSource()));
        loanAuditMonitor.put("bizSerial", input.getBizSerial());

        loanAuditMonitor.put("parentBizSerial", BizFlowFieldGetter.parentBizSerial(input, lendApplyBo));
        facadeMonitorProducer.sendLendStepMonitorMsg(MonitorStepEnum.LOAN_AUDIT, loanAuditMonitor);
    }

    private PayBo buildPayBo(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.getLendRecordDataBo();
        LendApplyBo.Time time = lendApplyBo.fetchTime();
        LendApplyBo.Amount amount = lendApplyBo.fetchAmount();
        UserAccountIntegrationGatherReq req = UserAccountIntegrationGatherReq.builder()
                .uid(input.getUid())
                .userAccType(lendRecordDataBo.getUserAccType())
                .accountType(account.getAccountType())
                .productCd(account.getProductCd())
                .lendSource(input.getLendSource())
                .build();

        PayBo payBo = PayBo.builder()
                .uid(input.getUid())
                .user(lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null))
                .account(lendBizCacheProxyService.safetyAccountIntegration(input.getBizSerial(), req, null))
                .lendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .bizSerial(input.getBizSerial())
                .businessType(account.getBizType().toString())
                .coupon(bizFlowBizPojoGetter.coupon(input, lendApplyBo).orElse(null))
                .lendCard(bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null))
                .repayCard(bizFlowBizPojoGetter.repayCard(input, lendApplyBo).orElse(null))
                .limit(account.getPreLimit())
                .isFirstLend(BizFlowFieldGetter.firstLend(lendApplyBo))
                .cjjId(null)
                .assetBank(lendRecordDataBo.getBank())
                .needNewPipe(true)
                .lendAt(time.getApplyTime())
                .applyTime(time.getApplyTime())
                .lendSource(LendSourceService.transferToAlias(lendApplyBo.getLendSource()))
                .stage(BizFlowFieldGetter.stage(input, lendApplyBo))
                .assetProductId(lendRecordDataBo.getAssetId())
                .productId(null)
                .groupId(null)
                .lendPurpose(input.getLendPurpose())
                .lendType(BizFlowFieldGetter.lendType(input).name())
                .extField(lendApplyBo.getExtField())
                .accountType(account.getAccountType())
                .feeRate(FeeRateAdaptorUtils.calcFeeRateBigDecimal(lendRecordDataBo.getAnnualFeeRate()))
                .customerIRR(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getAnnualFeeRate()))
                .annualFeeRate(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getActualAnnualFeeRate()))
                .ignoreLimit(true)
                .firstBizSerial(input.getBizSerial())
                .product(calcProductForPayBo(account.getProduct()))
                .merchantNo(input.getMerchantNo())
                .availableLimit(account.getPreAvailableLimit())
                .bizTypeTag(input.getBizTypeTag())
                .orderType(OrderTypeEnum.NORMAL.name())
                .parentBizSerial(input.getBizSerial())
                .newRouteFlag(true)
                .requestSource(input.getRequestSource())
                .routeVersion(null)
                .applyPrincipal(amount.getApplyPrincipal())
                .reducePrincipal(amount.getReducePrincipal())
                .build();

        payBo.setFirstLendCard(payBo.getLendCard());
        payBo.setLeGenCusOrderNo(lendApplyBo.getCusOrderNo());
        payBo.setLeGenOrderNo(lendApplyBo.getStageOrderNo());
        payBo.setOrderNo(lendApplyBo.getStageOrderNo());
        payBo.setFirstOrderNo(lendApplyBo.getStageOrderNo());
        payBo.setNewLoanCoreFlag(true);
        payBo.setLv1PreAvailableLimit(account.getLv1PreAvailableLimit());
        payBo.setLv2PreAvailableLimit(account.getLv2PreAvailableLimit());
        payBo.setLendTransId(lendApplyBo.getLendApplyNo());
        payBo.setOsType(input.fetchParam().getOsType());
        if (StringUtils.isNotBlank(lendRecordDataBo.getAssetId()) && StringUtils.isNotBlank(lendRecordDataBo.getBank())) {
            FundConfigBasicConfig basicConfig = fundConfigService.getBasicConfig(lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId());
            payBo.setGuaranteeCompany(basicConfig.getPartnerBasicConfigModule().getGuaranteeCompany());
        }
        if (EquitySystemRpcService.isFeePackageProduct(lendApplyBo.fetchEquityInfo().getExposeEquityProductClass())) {
            payBo.setUsedEquity(lendApplyBo.fetchEquityInfo().isHasUsedEquity());
        }
        Optional.ofNullable(account.getProductCd()).map(productCd -> lendBizCacheProxyService.safetyProductSubCdInfo(input.getBizSerial(), productCd, payBo.getStage(), null, input.getCycleInterval(), input.getCycleType()))
                .ifPresent(info -> {
                    payBo.setProductGroupCd(info.getProductGroupCd());
                    payBo.setProductCd(info.getProductCd());
                    payBo.setProductSubCd(info.getProductSubCd());
                    payBo.setRepayMethod(RepayMethod.valueOf(info.getRepayMethod()));
                });

        return payBo;
    }

    private String calcProductForPayBo(ProductEnum product) {
        if (product == ProductEnum.ANY_REPAY) {
            return BizTypeTag.REPAY_ANY;
        }
        if (product == null) {
            return null;
        }
        return product.name();
    }

    /**
     * 异步空跑数禾风控审核
     */
    private void lendAuditByShuheAsyn(LendApplyCommitInput input, LendApplyBo lendApplyBo, CardBo lendCardBo, UserInfo userInfo) {
        try {
            threadPoolTaskExecutor.execute(() -> {
                try {
                    LoanAuditReq loanAuditReq = lendApplyCutLineAuditCommonService.buildInnerLoanAuditReq(input, lendApplyBo, lendCardBo, userInfo, ExecuteModeEnum.DRYRUN);
                    cutLineLoanAuditClient.loanAuditInnerSubmit(loanAuditReq, false);
                } catch (Exception e) {
                    LELog.warn(log, e, () -> LogPayLoad.of("数禾风控审核异步空跑异常", lendApplyBo.getStageOrderNo()));
                }
            });
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("异步空跑数禾风控审核提交异常", lendApplyBo.getStageOrderNo()));
        }
    }

}
