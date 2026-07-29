package cn.caijiajia.lendengine.service.impl.lend;

import cn.caijiajia.bankgateway.common.constant.boc.StageOrderFailType;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.bo.CardDom;
import cn.caijiajia.lendengine.common.bo.LendAuditMsg;
import cn.caijiajia.lendengine.common.bo.LendFailMsg;
import cn.caijiajia.lendengine.common.bo.LendSuccessMsg;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.mq.LendResultMsg;
import cn.caijiajia.lendengine.common.util.DateUtil;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LendAssetIdConfigBo;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.lend.bo.UserLendDataInput;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.stage.StageDom;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.MonitorExceptionUtil;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.time.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Arrays;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 13:37
 * @Description:
 */
@Slf4j
@Service
public class LendUtils {

    private static LendUtils lendUtils;
    @Autowired
    private FundConfigUtilService fundConfigService;
    @Autowired
    private Configs configs;

    public static boolean isLightAsset(String assetBank, Configs configs) {
        if (StringUtils.isBlank(assetBank))
            return false;

        return lendUtils.fundConfigService.isLightAssetBank(assetBank);
    }

    /**
     * 强制银行走轻资产试算
     *
     * @param assetBank
     * @param configs
     * @return
     */
    public static boolean isSpecialLightAsset(String assetBank, Configs configs) {
        if (StringUtils.isBlank(assetBank)) {
            return false;
        }

        BankEnum bankEnum = BankEnum.valueOf(assetBank);
        List<String> specialLightAsset = configs.getSpecialLightAsset();
        if (!CollectionUtils.isEmpty(specialLightAsset) && bankEnum != null) {
            return specialLightAsset.contains(bankEnum.name());
        }

        return false;
    }

    public static String getCardNoTail(String cardNo, int tailSize) {
        if (cardNo != null && !"".equals(cardNo) && cardNo.length() >= tailSize) {
            return cardNo.substring(cardNo.length() - tailSize, cardNo.length());
        }
        return null;
    }

    public static LendAuditMsg buildAuditRejectMsg(LendResultMsg lendResultMsg) {
        return LendAuditMsg.builder()
                .uid(lendResultMsg.getUid())
                .availableLimit(lendResultMsg.getAvailableLimit())
                .bankName(lendResultMsg.getAssetBankName())
                .lendCardBankName(lendResultMsg.getLendCardBankName())
                .cardShortNo(lendResultMsg.getLendCardTailNo())
                .orderNo(lendResultMsg.getOrderNo())
                .totalAmount(lendResultMsg.getLendAmount())
                .totalStages(lendResultMsg.getStage())
                .businessType(lendResultMsg.getBizType())
                .orderType(lendResultMsg.getOrderType())
                .assetType(lendResultMsg.getAssetType())
                .lendSource(lendResultMsg.getLendSource())
                .riskTeFlag(lendResultMsg.getRiskTeFlag())
                .flashPayTailNumber(lendResultMsg.getFlashPayTailNumber())
                .flashPayBankName(lendResultMsg.getFlashPayBankName())
                .build();
    }

    public static LendSuccessMsg buildDlLendSuccessMsg(LendResultMsg lendResultMsg) {
        return LendSuccessMsg.builder()
                .uid(lendResultMsg.getUid())
                .loanAmount(lendResultMsg.getLendAmount())
                .totalAmount(lendResultMsg.getLendAmount())
                .cardBankName(lendResultMsg.getLendCardBankName())
                .lendCardBankName(lendResultMsg.getLendCardBankName())
                .debitCardTailNumber(lendResultMsg.getLendCardTailNo())
                .totalStages(lendResultMsg.getStage())
                .partner(StringUtils.isBlank(lendResultMsg.getAssetBank()) ? "" : BankEnum.valueOf(lendResultMsg.getAssetBank()).getBankName())
                .nextRepayDate(lendResultMsg.getNextRepayDateStr())
                .nextAmount(lendResultMsg.getNextRepayAmount())
                .trigger(lendResultMsg.getTrigger())
                .assetId(lendResultMsg.getAssetProductId())
                .orderNo(lendResultMsg.getOrderNo())
                .orderType(lendResultMsg.getOrderType())
                .build();
    }

    public static LendSuccessMsg buildLendSuccessMsg(LendResultMsg lendResultMsg) {
        String repaymentAmount = getRepayAmountByYuan(lendResultMsg);
        return LendSuccessMsg.builder()
                .uid(lendResultMsg.getUid())
                .totalAmount(lendResultMsg.getLendAmount())
                .loanAmount(lendResultMsg.getLendAmount())
                .totalStages(lendResultMsg.getStage())
                .stage(lendResultMsg.getStage())
                .cardBankName(lendResultMsg.getLendCardBankName())
                .leftLimit(lendResultMsg.getAvailableLimit().toString())
                .orderNo(lendResultMsg.getOrderNo())
                .firstOrderNo(lendResultMsg.getFirstOrderNo())
                .lendTime(new Date())
                .repayAmount(lendResultMsg.getRepayAmount())
                .repayDate(lendResultMsg.getRepayDate())
                .time(lendResultMsg.getLendOrders())
                .bankName(lendResultMsg.getLendCardBankName())
                .bizType(lendResultMsg.getBizType())
                .availableLimit(lendResultMsg.getAvailableLimit())
                .bank(lendResultMsg.getAssetBank())
                /* 统一借款卡名称为lendCardBankName */
                .lendCardBankName(lendResultMsg.getLendCardBankName())
                .lendBankName(lendResultMsg.getAssetBankName())
                .assetId(lendResultMsg.getAssetProductId())
                .creditCardTailNumber(lendResultMsg.getLendCardTailNo())
                .debitCardTailNumber(lendResultMsg.getLendCardTailNo())    //原逻辑
                .debitCardTailNum(lendResultMsg.getRepayCardTailNo())
                .partner(lendResultMsg.getAssetBankName())
                .orderType(lendResultMsg.getOrderType())
                .assetType(lendResultMsg.getAssetType())
                .taskType("LEND_SUCCESS")
                .loanAmountByYuan(lendResultMsg.getLendAmount() == null ? null : String.valueOf(LEUtils.toYuanV2(lendResultMsg.getLendAmount())))
                .repayAmountByYuan(repaymentAmount)
                .lendSource(lendResultMsg.getLendSource())
                .newGenerateFlag(lendResultMsg.isNewGenerateFlag())
                .applyPrincipalByYuan(Optional.ofNullable(lendResultMsg.getApplyPrincipal()).map(p -> String.valueOf(LEUtils.toYuanV2(p))).orElse(null))
                .reducePrincipalByYuan(Optional.ofNullable(lendResultMsg.getReducePrincipal()).map(p -> String.valueOf(LEUtils.toYuanV2(p))).orElse(null))
                .couponType(Optional.ofNullable(lendResultMsg.getCouponType()).orElse(null))
                .cardAfterFour(Optional.ofNullable(lendResultMsg.getCardAfterFour()).orElse(null))
                .flashPayTailNumber(lendResultMsg.getFlashPayTailNumber())
                .flashPayBankName(lendResultMsg.getFlashPayBankName())
                .flashPayMerchantName(lendResultMsg.getFlashPayMerchantName())
                .flashPayTradeTime(lendResultMsg.getFlashPayTradeTime())
                .flashPayGoodsName(lendResultMsg.getFlashPayGoodsName())
                .bizTypeTag(lendResultMsg.getBizTypeTag())
                .build();
    }

    public static String getRepayAmountByYuan(LendResultMsg lendResultMsg) {
        String repaymentAmount = null;
        try {
            if (StringUtils.isNotEmpty(lendResultMsg.getRepayAmount())) {
                repaymentAmount = String.valueOf(LEUtils.toYuanV2(Integer.parseInt(lendResultMsg.getRepayAmount())));
            } else if (StringUtils.isNotEmpty(lendResultMsg.getNextRepayAmount())) {
                repaymentAmount = lendResultMsg.getNextRepayAmount();
            }
        } catch (Exception e) {
            log.warn("放款成功消息添加的字段报错", e);
        }
        return repaymentAmount;
    }

    public static LendFailMsg buildDLLoanFailMsg(LendResultMsg lendResultMsg) {
        return LendFailMsg.builder()
                .uid(lendResultMsg.getUid())
                .orderNo(StringUtils.isBlank(lendResultMsg.getFirstOrderNo()) ? lendResultMsg.getOrderNo() : lendResultMsg.getFirstOrderNo())
                .assetId(lendResultMsg.getAssetProductId())
                .totalAmount(lendResultMsg.getLendAmount())
                .bank(lendResultMsg.getAssetBank())
                .trigger(lendResultMsg.getTrigger())
                .bankName(lendResultMsg.getAssetBankName())
                .cardShortNo(lendResultMsg.getLendCardTailNo())
                .lendCardBankName(lendResultMsg.getLendCardBankName())
                .failedReason(lendResultMsg.getFailedReason())
                .orderType(lendResultMsg.getOrderType())
                .assetType(lendResultMsg.getAssetType())
                .build();
    }

    public static LendFailMsg buildLoanFailMsg(LendResultMsg lendResultMsg) {
        return LendFailMsg.builder()
                .bank(lendResultMsg.getAssetBank())
                .assetId(lendResultMsg.getAssetProductId())
                .uid(lendResultMsg.getUid())
                .availableLimit(lendResultMsg.getAvailableLimit())
                .bankName(lendResultMsg.getAssetBankName())
                .lendCardBankName(lendResultMsg.getLendCardBankName())
                .cardShortNo(lendResultMsg.getLendCardTailNo())
                .orderNo(StringUtils.isBlank(lendResultMsg.getFirstOrderNo()) ? lendResultMsg.getOrderNo() : lendResultMsg.getFirstOrderNo())
                .totalAmount(lendResultMsg.getLendAmount())
                .totalStages(lendResultMsg.getStage())
                .businessType(lendResultMsg.getBizType())
                .orderType(lendResultMsg.getOrderType())
                .assetType(lendResultMsg.getAssetType())
                .lendSource(lendResultMsg.getLendSource())
                .flashPayTailNumber(lendResultMsg.getFlashPayTailNumber())
                .flashPayBankName(lendResultMsg.getFlashPayBankName())
                .build();
    }

    public static void buildFlashPayInfo(LendApplyCommitInput input, LendApplyBo lendApplyBo, LendResultMsg lendResultMsg, Configs configs) {
        if (!BizTypeCode.isFLASH_PAY(input.getBizType()) && !BizTypeCode.isFLASH_PAY_EMPLOYEE(input.getBizType())) {
            return;
        }
        lendResultMsg.setFlashPayTailNumber(LendUtils.getCardNoTail(MapUtils.getString(lendApplyBo.getExtField(), "bindCardNo"), 4));
        lendResultMsg.setFlashPayBankName(MapUtils.getString(configs.getLendEngineConfig().getFlashPayRequestSourceToChinese(), input.getRequestSource()));
        lendResultMsg.setFlashPayMerchantName(MapUtils.getString(lendApplyBo.getExtField(), "merchantName"));
        // 处理百信dcp交易时间 生产都是有值的
        String tradeDate = MapUtils.getString(lendApplyBo.getExtField(), "tradeDate");
        String tradeTime = MapUtils.getString(lendApplyBo.getExtField(), "tradeTime");
        lendResultMsg.setFlashPayTradeTime(StringUtils.isBlank(tradeDate) || StringUtils.isBlank(tradeTime) ? DateUtil.convert2Str(new Date(), "yyyy-MM-dd HH:mm:ss") : cn.hutool.core.date.DateUtil.parse(tradeDate + " " + tradeTime, "yyyyMMdd HHmmss").toString());
        lendResultMsg.setFlashPayGoodsName(MapUtils.getString(lendApplyBo.getExtField(), "goodsName"));
    }

    public static boolean isDlLendAssetId(String assetId, Configs configs) {
        boolean isDlLendAssetId = false;
        if (!StringUtils.isEmpty(assetId)) {
            if (null != configs.getLendAssetIdConfig() && null != configs.getLendAssetIdConfig().getDlAssetIdMap()) {
                Map<String, LendAssetIdConfigBo.AssetInfo> dLAssetIdMap = configs.getLendAssetIdConfig().getDlAssetIdMap();
                if (dLAssetIdMap.containsKey(assetId)) {
                    isDlLendAssetId = true;
                }
            }
        }
        return isDlLendAssetId;
    }

    public static String getDLTriggerByLendFailReason(String lendFailReason) {
        String dlTrigger;
        if (StageOrderFailType.BIND_DEBIT_FAILED.name().equals(lendFailReason)
                || StageOrderFailType.BIND_CREDIT_FAILED.name().equals(lendFailReason)
        ) {
            dlTrigger = MessageTrigger.ONE_KEY_DL_LEND_FAIL_BY_CARD;
        } else {
            dlTrigger = MessageTrigger.ONE_KEY_DL_LEND_FAIL;
        }

        return dlTrigger;
    }

    public static Integer getDefaultStage(List<StageDom> stageList) {
        if (stageList == null)
            return null;
        for (StageDom sd : stageList) {
            if (sd.isEnable() && sd.isDefaultStage())
                return sd.getStage();
        }

        return null;
    }

    public static List<Integer> getStages(List<StageDom> stageList) {
        List<Integer> list = new ArrayList<>();
        if (stageList == null)
            return list;
        for (StageDom sd : stageList) {
            if (sd.isEnable()) {
                list.add(sd.getStage());
            }
        }

        return list;

    }

    public static CardDom buildCardDom(CardBo cardBo) {
        CardDom dom = new CardDom();
        if (cardBo != null) {
            dom.setCardId(cardBo.getCardId());
            dom.setCardNo(cardBo.getCardNo());
            dom.setBankCode(cardBo.getBankCode());
            dom.setBankName(cardBo.getBankName());
            dom.setShortCardNo(LendUtils.getCardNoTail(cardBo.getCardNo(), 4));
            dom.setCardType(CardType.valueOf(cardBo.getCardType()));
            dom.setIsDefault(cardBo.isDefault());
            dom.setBankSupportCode(BankSupportCode.SUPPORT);
        }
        return dom;
    }

    public static String calcChannel(LendSourceCode lendSourceCode) {
        return LendSourceCode.nomalizeChannel(lendSourceCode);
    }

    /**
     * 额度混用检查，仅适用于App渠道
     * 大额贷跳过该逻辑
     *
     * @param input
     * @param actualAccType
     */
    public static void checkAccountConfusion(UserLendDataInput input, String actualAccType) {
        if (!LendSourceService.isApp(input.getLendSource())) {
            return;
        }
        if (input.getBizType() == BizTypeCode.BALANCE_TRANSFER) {
            if (!StringUtils.equals(PayBusinessTypeEnum.TRAFFIC_TRANSFER.name(), actualAccType)) {
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.ACCOUNT_CONFUSION_ERROR, BlockedSenceConstants.LOAN_STEP_ONE_LIMIT_MIXED_CHECK);
            }
        } else if (input.getBizType() == BizTypeCode.CASH) {
            if (!StringUtils.equals(PayBusinessTypeEnum.TT_CASH.name(), actualAccType)) {
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.ACCOUNT_CONFUSION_ERROR, BlockedSenceConstants.LOAN_STEP_ONE_LIMIT_MIXED_CHECK);
            }
        }
    }

    /**
     * 转换loan的状态
     *
     * @param loanStatus
     * @return
     */
    public static LendApplyStatus transLoanStatusToLeStatus(String loanStatus) {
        LendApplyStatus lendApplyStatus;
        if (StringUtils.isEmpty(loanStatus)) {
            throw new CjjClientException(ErrorRspCode.INNER_ERROR.getCode(), "loan的放款状态不可以为空");
        }
        try {
            cn.caijiajia.loan.common.constants.StageOrderStatus orderStatus = cn.caijiajia.loan.common.constants.StageOrderStatus.valueOf(loanStatus);
            switch (orderStatus) {
                case CREATED:
                case INVESTED:
                case THIRD_PAYING:
                    lendApplyStatus = LendApplyStatus.lending;
                    break;
                case LENDING:
                case EXCEED:
                case WRITING_OFF:
                case WRITE_OFF:
                case SOLD:
                    lendApplyStatus = LendApplyStatus.lent;
                    break;
                case LEND_FAIL:
                case CANCELLED:
                    lendApplyStatus = LendApplyStatus.lendFailed;
                    break;
                case LOAN_DENIED:
                    lendApplyStatus = LendApplyStatus.rejected;
                    break;
                case PAY_OFF:
                    lendApplyStatus = LendApplyStatus.payoff;
                    break;
                default:
                    throw new CjjClientException(ErrorRspCode.INNER_ERROR.getCode(), "状态转换失败，未发现的匹配" + orderStatus.name());
            }

        } catch (IllegalArgumentException e) {
            throw new CjjClientException(ErrorRspCode.INNER_ERROR.getCode(), "入参非法,无法转换为StageOrderStatus!");
        }
        return lendApplyStatus;
    }

    public static boolean isTradeFullMinusCoupon(CouponType couponType) {
        return CouponType.TRADE_FULL_MINUS == couponType;
    }

    @PostConstruct
    public void init() {
        lendUtils = this;
        lendUtils.fundConfigService = this.fundConfigService;
        lendUtils.configs = this.configs;
    }


}
