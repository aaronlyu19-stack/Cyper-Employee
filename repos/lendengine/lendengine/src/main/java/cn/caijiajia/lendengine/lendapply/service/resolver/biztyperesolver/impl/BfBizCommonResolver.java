package cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.common.bo.CorporateCardInfoBo;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.loancore.loantrial.LoanCoreTrialBfService;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.LendCardPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.IBfBizResolver;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.bgconfplus.BankgatewayConfplusService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.querycard.IDefaultCardQueryService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import cn.caijiajia.loan.utils.NumberArithmeticUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.LEND_RULE_BANK_NOT_EXITS;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BfBizCommonResolver implements IBfBizResolver {

    @Autowired
    protected LoanCorePricingProxyService loanCorePricingProxyService;

    @Autowired
    private BankgatewayConfplusService bankgatewayConfplusService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private IDefaultCardQueryService defaultCardQueryService;

    @Autowired
    private BizFlowBizPojoGetter bizFlowBizPojoGetter;

    @Autowired
    private LoanCoreTrialBfService loanCoreTrialBfService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;

    @Autowired
    private ILendApplyService iLendApplyService;

    @Override
    public Set<BizTypeCode> bizTypeCodeSet() {
        return Sets.newHashSet();
    }

    @Override
    public void dataAssembleModuleForLendRecord(LendApplyCommitInput input, LendApplyBo lendApplyBo, String flowScene) {
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        lendRecordData.setAnnualFeeRate(calcAnnualFeeRate(lendApplyBo, input));
        lendRecordData.setActualAnnualFeeRate(calcActualAnnualFeeRate(lendApplyBo, input, flowScene));
        lendRecordData.setLendCardId(input.getLendCardId());
        lendRecordData.setRepayCardId(checkAndGetRepayCardId(lendApplyBo, input));
    }

    @Override
    public void dataAssembleModuleForAssembleExtend(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        // 无通用逻辑
    }

    @Override
    @SuppressWarnings("java:S3655")
    public int dataCheckModuleForFetchMinLendAmount(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(commonInput.getBank(), commonInput.getAssetId());
        if (lendConfig == null) {
            MonitorV2ExceptionUtils.throwException(LEND_RULE_BANK_NOT_EXITS, BlockedSenceConstants.LOAN_STEP_END_LEND_AMOUNT_CHECK,
                    commonInput.getBank() + " - " + commonInput.getAssetId());
        }
        return bankgatewayConfplusService.getMinLendAmount(lendConfig, commonInput.getStage());
    }

    /**
     * 检查卡是否存在，检查卡与借款人是否一致
     */
    @Override
    public void dataCheckModuleForCheckCard(LendCardPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        CardBo lendCardBo = input.getLendCardBo();
        CardBo repayCardBo = input.getRepayCardBo();

        checkLendCard(commonInput, lendCardBo);
        checkRepayCard(commonInput, repayCardBo);
    }

    @Override
    public void processBeforeRecordMakeFailureModule(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        // 无通用处理
    }

    @Override
    public void refreshPricingAndFeeRate(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.REFRESH_PRICING_AND_FEE_RATE, input.getBizSerial(), configs.getFunGraySwitchNew())) {
            LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
            // 获取最新定价及真实年化利率
            String annualFeeRate = loanCorePricingProxyService.safetyFetchAnnualFeeRate(input.getUid(),
                    lendApplyBo.getAccount().getProductCd(), BizFlowFieldGetter.stage(input, lendApplyBo),
                    input.getLendSource(), input.getHasUsedEquity(), input.getExposeEquityProductClass(),
                    lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId());
            // 定价不一致，刷新定价，并计算真实年化利率
            String oldAnnualFeeRate = lendRecordDataBo.getAnnualFeeRate();
            if (org.apache.commons.lang.StringUtils.isNotBlank(annualFeeRate) && !org.apache.commons.lang.StringUtils.equals(annualFeeRate, oldAnnualFeeRate)) {
                LELog.warn(log, null, () -> LogPayLoad.of("借款提交时，已刷新用户定价及费率", lendApplyBo));
                lendRecordDataBo.setAnnualFeeRate(annualFeeRate);
                lendRecordDataBo.setActualAnnualFeeRate(this.calcActualAnnualFeeRate(lendApplyBo, input, null));
                iLendApplyService.updateFeeRate(lendApplyBo.getStageOrderNo(),
                        FeeRateAdaptorUtils.convertBigDecimal(lendApplyBo.fetchLendRecordDataBo().getActualAnnualFeeRate()),
                        FeeRateAdaptorUtils.convertBigDecimal(lendApplyBo.fetchLendRecordDataBo().getAnnualFeeRate()), null);
                lendEngineLogSupport.saveForPricingReflesh(lendApplyBo.getLendApplyNo(), oldAnnualFeeRate, annualFeeRate);
            }
        }
    }

    @Override
    public void refreshActualAnnualFeeRate(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        // 借款金额不同并且有优惠券，去调用试算
        if (!Objects.equals(lendApplyBo.getAmount().getLendAmount(), lendApplyBo.getAmount().getApplyPrincipal())
                && StringUtils.isNotBlank(input.getCouponId())) {
            LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
            LELog.warn(log, null, () -> LogPayLoad.of("借款提交时，借款金额变更，刷新用户券后费率", lendApplyBo));
            String actualAnnualFeeRate = this.calcActualAnnualFeeRate(lendApplyBo, input, "reduceLend");
            String oldActualAnnualFeeRate = lendRecordDataBo.getActualAnnualFeeRate();
            if (StringUtils.equals(oldActualAnnualFeeRate, actualAnnualFeeRate)) {
                lendRecordDataBo.setActualAnnualFeeRate(actualAnnualFeeRate);
                iLendApplyService.updateFeeRate(lendApplyBo.getStageOrderNo(),
                        FeeRateAdaptorUtils.convertBigDecimal(lendApplyBo.fetchLendRecordDataBo().getActualAnnualFeeRate()),
                        FeeRateAdaptorUtils.convertBigDecimal(lendApplyBo.fetchLendRecordDataBo().getAnnualFeeRate()), null);
                lendEngineLogSupport.saveForActualAnnualFeeRateRefresh(lendApplyBo.getStageOrderNo(), oldActualAnnualFeeRate, actualAnnualFeeRate);
            }
        }
    }

    @SuppressWarnings("java:S2259")
    protected void checkLendCard(CommonLendApplyPredicateInput commonInput, CardBo lendCardBo) {
        if (lendCardBo == null) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.LEND_CARD_NOT_BOUND, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, "UID:" + commonInput.getUid());
        }
        if (!Objects.equals(commonInput.getUid(), lendCardBo.getUid())) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.USER_CARD_NOT_EQUALS, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, lendCardBo.getCardId(), commonInput.getUid());
        }
    }

    protected void checkCorporateCard(CommonLendApplyPredicateInput commonInput, CorporateCardInfoBo corporateCardBo) {
        if (corporateCardBo == null || !corporateCardBo.validateVerify()) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.CORPORATE_CARD_NOT_BOUND, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, "UID:" + commonInput.getUid());
        }
    }

    @SuppressWarnings("java:S2259")
    protected void checkRepayCard(CommonLendApplyPredicateInput commonInput, CardBo repayCardBo) {
        if (repayCardBo == null) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.DEBIT_CARD_NOT_BOUND, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, "UID:" + commonInput.getUid());
        }
        if (!Objects.equals(commonInput.getUid(), repayCardBo.getUid())) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.USER_CARD_NOT_EQUALS, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, repayCardBo.getCardId(), commonInput.getUid());
        }
    }

    private String calcAnnualFeeRate(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        // 资产输入型场景
        if (input.getAnnualFeeRate() != null) {
            return input.getAnnualFeeRate();
        }

        UserAccTypeCode userAccType = lendApplyBo.fetchLendRecordDataBo().getUserAccType();
        if (userAccType == UserAccTypeCode.LIGHT_ASSET) {
            return "";
        }

        return calcAnnualFeeRateOnlyOnce(input, lendApplyBo);
    }

    protected String calcAnnualFeeRateOnlyOnce(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.getLendRecordDataBo();
        String annualFeeRate = lendRecordDataBo.getAnnualFeeRate();
        if (StringUtils.isNotBlank(annualFeeRate)) {
            return annualFeeRate;
        }
        if (BooleanUtils.isTrue(lendRecordDataBo.getReselectBank())) {
            LELog.warn(log, null, () -> LogPayLoad.of("重新轮询资方时，未能从上下文中获得用户定价，已重新从外部获取，业务可能有误", lendApplyBo));
        }
        return loanCorePricingProxyService.safetyFetchAnnualFeeRate(input.getUid(), account.getProductCd(),
                BizFlowFieldGetter.stage(input, lendApplyBo), input.getLendSource(), input.getHasUsedEquity(),
                input.getExposeEquityProductClass(), input.getBank(), input.getAssetId());
    }

    private String checkAndGetRepayCardId(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        CardBo lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        String repayCardId = input.getRepayCardId();
        String bank = lendRecordData.getBank();
        String assetId = lendRecordData.getAssetId();

        if (lendCard != null && CardType.DEBIT.name().equals(lendCard.getCardType())) {
            return lendCard.getCardId();
        }

        if (StringUtils.isNotBlank(repayCardId)) {
            return repayCardId;
        }

        BankEnum assetBank = null;
        if (StringUtils.isNotBlank(bank)) {
            assetBank = BankEnum.valueOf(bank);
        }

        DefaultDebitCardQueryReq req = new DefaultDebitCardQueryReq();
        req.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.valueOf(account.getBizType().name()));
        req.setAssetBank(assetBank);
        req.setAssetProductId(assetId);
        req.setUid(input.getUid());
        req.setSystemNo(SystemNoCode.HB);
        req.setRequestSource(LendSourceService.transferToAlias(input.getLendSource()));

        return defaultCardQueryService.safetyFetchDefaultCard(req).getCardId();
    }

    /**
     * 轻资产为0
     * 优惠券的取试算结果
     * 其他场景取定价的annualFeeRate
     */
    public String calcActualAnnualFeeRate(LendApplyBo lendApplyBo, LendApplyCommitInput input, String flowScene) {
        UserAccTypeCode userAccType = lendApplyBo.fetchLendRecordDataBo().getUserAccType();
        if (userAccType == UserAccTypeCode.LIGHT_ASSET) {
            return "0";
        }
        // 获取优惠券
        Coupon coupon = bizFlowBizPojoGetter.notSpecialCoupon(input, lendApplyBo).orElse(null);
        // 试算
        LeLoanTrialResp loanTrialResp = loanCoreTrialBfService.trialBeforeLend(lendApplyBo, input, coupon, flowScene);
        // 返回券后利率
        BigDecimal actualAnnualReeRate = NumberArithmeticUtils.safeMultiply(loanTrialResp.getActualAnnualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED);
        return FeeRateAdaptorUtils.convertBigDecimalStr(actualAnnualReeRate);
    }

    protected void updateForTradeFullMinusCoupon(LendApplyBo lendApplyBo, LendApplyCommitInput input, String flowScene) {
        Optional<Coupon> couponOptional = bizFlowBizPojoGetter.coupon(input, lendApplyBo);
        if (couponOptional.isEmpty()) {
            return;
        }
        Coupon coupon = couponOptional.get();

        if (!LendUtils.isTradeFullMinusCoupon(coupon.getCouponType())) {
            return;
        }
        LendApplyBo.Amount amount = lendApplyBo.fetchAmount();

        clearAmountForTradeFullMinusCoupon(amount);

        LeLoanTrialResp resp = loanCoreTrialBfService.trialBeforeLend(lendApplyBo, input, coupon, flowScene);
        amount.setLendAmount(resp.getPrincipal());
        amount.setApplyPrincipal(resp.getApplyPrincipal());
        amount.setReducePrincipal(resp.getReducePrincipal());

        checkAmount(input, amount);

        Map<String, Object> extField = lendApplyBo.getExtField();
        extField.put("applyPrincipal", amount.getApplyPrincipal());
        extField.put("reducePrincipal", amount.getReducePrincipal());
    }

    private void checkAmount(LendApplyCommitInput input, LendApplyBo.Amount amount) {
        if (amount.getLendAmount() == null || amount.getApplyPrincipal() == null || amount.getReducePrincipal() == null) {
            LELog.error(log, null, () -> LogPayLoad.of("交易满减券试算后，金额字段为空，试算可能有误", amount));
        }
        if (!input.getLendAmount().equals(amount.getApplyPrincipal())) {
            LELog.warn(log, null, () -> LogPayLoad.of("交易满减券试算后，原始借款金额字段不相等", amount));
        }
    }

    private void clearAmountForTradeFullMinusCoupon(LendApplyBo.Amount amount) {
        amount.setLendAmount(null);
        amount.setApplyPrincipal(null);
        amount.setReducePrincipal(null);
    }
}
