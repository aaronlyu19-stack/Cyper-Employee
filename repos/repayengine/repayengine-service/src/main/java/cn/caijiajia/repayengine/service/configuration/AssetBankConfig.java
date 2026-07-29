package cn.caijiajia.repayengine.service.configuration;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import com.google.common.collect.Lists;
import lombok.*;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;


/**
 * @author liMingLiang, lujie
 * @date 2018/11/28,2019-08-28 19:25:44
 */
@Getter
@Setter
public class AssetBankConfig {

    Map<String, AssetBankSetting> assetBankOptionMap;

    AssetBankSetting assetBankListOption;


    /**
     * 该配置是否有效
     */
    private static boolean validatedAssetBankConfig(Configs configs) {
        AssetBankConfig config = configs.getAssetBankConfig();
        return config != null && MapUtils.isNotEmpty(config.getAssetBankOptionMap());
    }

    /**
     * 该配置是否有效
     */
    public static boolean valid(Configs configs) {
        AssetBankConfig config = configs.getAssetBankConfig();
        return config != null && MapUtils.isNotEmpty(config.getAssetBankOptionMap());
    }

    /**
     * bg计算BizCode是否迁移
     */
    public static boolean bgBizCodeMigrate(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getBgBizCodeMigrate, configs);
    }

    /**
     * 是否通过决策路由选择扣款渠道
     */
    public static boolean repayChannelByRoute(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getRepayChannelByRoute, configs);
    }

    /**
     * 是否决策路由异常时不使用兜底扣款渠道
     */
    public static boolean repayChannelNotByBottom(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getRepayChannelNotByBottom, configs);
    }

    /**
     * 将入账结果推送到结算系统
     */
    public static boolean pushIncomeResultToAs(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getPushIncomeResultToAs, configs);
    }

    /**
     * 将实际分账结果推送到台账系统
     */
    public static boolean pushClearingResultToSb(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getPushClearingResultToSb, configs);
    }

    /**
     * 将入账结果推送到BG
     */
    public static boolean incomeNotify(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getIncomeNotify, configs);
    }
    /**
     * 入账结果无需推送到fundcore
     */
    public static boolean noneIncomeNotify(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getNoneIncomeNotify, configs);
    }

    /**
     * 入账结果推送到BG是否需要借款时金额信息
     */
    public static boolean incomeNotifyNeedLendAmt(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getIncomeNotifyNeedLendAmt, configs);
    }

    /**
     * FocusLoanCore资方特殊逻辑
     */
    public static boolean focusLoanCore(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getFocusLoanCore, configs);
    }

    /**
     * 是否插入还款试算单 <br />
     * 注：需要显式配置才可启用
     */
    public static boolean insertRepayTrialBill(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getInsertRepayTrialBill, configs);
    }

    /**
     * 三方分账判断 <br />
     * 注：需要显式配置才可启用
     */
    public static boolean threePartySplitAccount(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getThreePartySplitAccount, configs);
    }

    /**
     * 信托类是否全走docking扣款 如AJXT全走docking扣款 <br />
     * 注：需要显式配置才可启用
     */
    public static boolean deductByDocking(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getDockingDeductSupported, configs);
    }

    /**
     * 信托类是否全走docking扣款 如AJXT全走docking扣款 <br />
     * 注：需要显式配置才可启用
     */
    public static boolean deductByDocking(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getDockingDeductSupported, configs);
    }

    /**
     * vh310显示配置走preRepay校验
     * 注：需要显式配置才可启用
     */
    public static boolean preRepayChecked(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getPreRepayChecked, configs);
    }
    /**
     * 客账入账时需要资方入账明细
     * 注：需要显式配置才可启用
     */
    public static boolean needFundIncomeDetail(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getNeedFundIncomeDetail, configs);
    }

    /**
     * 需要资方先入账，(类大地模式)
     * 注：需要显式配置才可启用
     */
    public static boolean needFundIncomeEarly(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getNeedFundIncomeEarly, configs);
    }

    /**
     * 需要校验资方分账金额大小，
     * 扣款金额小于资方应分金额时,走兜底扣款
     */
    public static boolean needCheckBankShareAmt(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getNeedCheckBankShareAmt, configs);
    }

    /**
     * 资方多订单扣款
     */
    public static boolean fundMultiOrderRepay(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getFundMultiOrderRepay, configs);
    }

    /**
     * 策略新逻辑，输出资方扣、数禾扣
     */
    public static boolean newSplitDeductStrategy(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getNewSplitDeductStrategy, configs);
    }

    /**
     * 除银行卡支付外，需要进行preRepay校验的支付方式列表
     * 注：需要显式配置才可启用
     */
    public static List<String> getNeedPreRepayCheckPayTypeList(BankEnum assetBank, String assetId, Configs configs) {
        if (validatedAssetBankConfig(configs) && assetBank != null) {
            AssetBankSetting assetSetting = configs.getAssetBankConfig().getAssetBankOptionMap().get(assetBank.name() + "-" + assetId);
            if (assetSetting != null) {
                return assetSetting.getNeedPreRepayCheckPayTypeList();
            }
            AssetBankSetting assetBankSetting = configs.getAssetBankConfig().getAssetBankOptionMap().get(assetBank.name());
            if (assetBankSetting != null) {
                return assetBankSetting.getNeedPreRepayCheckPayTypeList();
            }
        }
        return null;
    }
    /**
     * 一笔扣
     *
     * @param assetBank
     * @param configs
     * @return
     */
    public static boolean deductByOnce(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getOnceDeductSupported, configs);
    }

    /**
     * 提前结清规则判断：若本息结清既认为提前结清 wcxd,njcb,xwyh,bobcfc 等 <br />
     * 注：需要显式配置才可启用
     */
    public static boolean principalFeeEarlySettle(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getPrincipalFeeEarlySettle, configs);
    }

    /**
     * 是否需要区分V2 V1 V3 此处是海尔特有
     * 注：需要显式配置才可启用
     */
    public static boolean judgeIsV2(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getJudgeIsV2, configs);
    }

    /**
     * 资方是否支持使用payment扣款<br />
     * 注：需要显式配置才可启用
     */
    public static boolean deductByPayment(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getPaymentDeductSupported, configs);
    }

    public static boolean deductByPaymentForBgFailed(BankEnum assetBank, String assetId, Configs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getDeductByPaymentForBgFailed, configs);
    }

    /**
     * 当前资方是否支持还款试算3.0
     * <p>note: 资方如果在不适用的试算3.0的资方列表
     * {@link AssetBankSetting#repayTrialV3NotContainList}
     * 找到，则说明当前资方不支持试算3.0，否则支持试算3.0
     * @param assetBank
     * @param assetId
     * @param configs
     * @return
     */
    public static Boolean repaymentTrialV3Supported(BankEnum assetBank, String assetId, Configs configs){
        if(assetBank != null && StringUtils.isNotBlank(assetId)){
            List<String> repayTrialV3NotContainList = Optional.ofNullable(configs.getAssetBankConfig()).map(AssetBankConfig::getAssetBankListOption).map(AssetBankSetting::getRepayTrialV3NotContainList).orElse(null);
            if(CollectionUtils.isNotEmpty(repayTrialV3NotContainList) && repayTrialV3NotContainList.contains(StringUtils.joinWith("-",assetBank.name(),assetId))){
                return false;
            }
        }
        return true;
    }

    /**
     * 是否需要从BG获取订单详情并透传至loan入账<br />
     * 注：需要显式配置才可启用
     */
    public static boolean transStageOrderToLoan(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getTransStageOrderFromBGToLoan, configs);
    }

    /**
     * 提前结清是否需要调用试算，用于处理对客不减免时将少收部分调整到担保费上<br />
     * 注：需要显式配置才可启用
     */
    public static boolean earlySettleFeecalculatorRepayTrial(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getEarlySettleFeecalculatorRepayTrial, configs);
    }


    /**
     * 提前结清手续费 docking 扣 <br />
     * 注：需要显式配置才可启用
     */
    public static boolean earlySettleDockingDeduct(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getEarlySettleDockingDeduct, configs);
    }

    /**
     * 提前结清两笔扣，如南京银行提前结清需要拆两笔扣 本息+担保费 <br />
     * 注：需要显式配置才可启用
     */
    public static boolean earlySettlePaymentSplitRepay(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getEarlySettlePaymentSplitRepay, configs);
    }

    /**
     * 是否需要走bg试算<br />
     * 注：需要显式配置才可启用
     */
    public static boolean bgRepayTrial(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getBgRepayTrial, configs);
    }


    /**
     * 是否需要走bg试算<br />
     * 注：需要显式配置才可启用
     */
    public static boolean fcRepayTrialActAndResultDiscriminated(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getFcRepayTrialActAndResultDiscriminated, configs);
    }

    /**
     * 走拆单子流程拆单<br />
     * 注：需要显式配置才可启用
     */
    public static boolean splitDeductUseFlow(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getSplitDeductUseFlow, configs);
    }


    /**
     * 逾期与非逾期是否单独拆分还款单
     * 注：需要显示配置才可启用
     */
    public static boolean splitRepaymentBillByExceedSupported(BankEnum assetBank, Configs configs) {
        return assetBankSettingEnabled(assetBank, AssetBankSetting::getSplitRepaymentBillByExceedSupported,
                configs);
    }



    /**
     * 是否显式开启指定配置
     */
    private static boolean assetBankSettingEnabled(BankEnum assetBank, Function<AssetBankConfig.AssetBankSetting, Boolean> assetBankFunction, Configs configs) {
        if (validatedAssetBankConfig(configs) && assetBank != null) {
            AssetBankSetting assetBankSetting = configs.getAssetBankConfig().getAssetBankOptionMap().get(assetBank.name());
            return assetBankSetting != null && BooleanUtils.isTrue(assetBankFunction.apply(assetBankSetting));
        }
        return false;
    }

    /**
     * 是否显式开启指定配置
     */
    private static boolean assetBankSettingEnabled(BankEnum assetBank, String assetId, Function<AssetBankConfig.AssetBankSetting, Boolean> assetBankFunction, Configs configs) {
        if (StringUtils.isBlank(assetId)) {
            return assetBankSettingEnabled(assetBank, assetBankFunction, configs);
        }

        if (validatedAssetBankConfig(configs) && assetBank != null) {
            AssetBankSetting assetBankSetting = configs.getAssetBankConfig().getAssetBankOptionMap().get(assetBank.name() + "-" + assetId);
            if (assetBankSetting == null) {
                return assetBankSettingEnabled(assetBank, assetBankFunction, configs);
            }
            Boolean resolvedValue = assetBankFunction.apply(assetBankSetting);
            if (resolvedValue == null) {
                return assetBankSettingEnabled(assetBank, assetBankFunction, configs);
            }
            return resolvedValue;
        }
        return false;
    }



    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AssetBankSetting {

        /**
         * 资方是否全走docking扣款
         */
        Boolean dockingDeductSupported;

        /**
         * 是否一笔扣款
         */
        Boolean onceDeductSupported;

        /**
         * 提前结清规则判断：若本息结清既认为提前结清
         */
        Boolean principalFeeEarlySettle;

        /**
         * 是否需要走bg试算
         */
        Boolean bgRepayTrial;

        /**
         * 是否不支持还款试算3.0
         */
        Boolean repaymentTrialV3NotSupported;

        /**
         * 不适用于还款试算3.0的资方list
         */
        List<String> repayTrialV3NotContainList;

        /**
         * 提前结清是否需要调用试算，用于处理对客不减免时将少收部分调整到担保费上
         */
        Boolean earlySettleFeecalculatorRepayTrial;

        /**
         * 是否需要区分V2 V1 V3 此处是海尔特有
         */
        Boolean judgeIsV2;

        /**
         * 资方是否支持使用payment扣款
         */
        Boolean paymentDeductSupported;

        /**
         * 资方扣款失败时，是否由payment扣款
         */
        Boolean deductByPaymentForBgFailed;

        /**
         * 提前结清两笔扣，如南京提前结清两笔扣，本息+担保费
         */
        Boolean earlySettlePaymentSplitRepay;

        /**
         * 从BG获取订单详情并透传至loan入账
         */
        Boolean transStageOrderFromBGToLoan;

        /**
         * 是否插入还款试算单
         */
        Boolean insertRepayTrialBill;

        /**
         * 资方是否需要判断三方分账
         */
        Boolean threePartySplitAccount;

        /**
         * 使用子流程拆单
         */
        Boolean splitDeductUseFlow;

        /**
         * 罚息滞纳金是否需通过payment扣款
         */
        Boolean lateFeeAndInterestPaymentDeduct;

        /**
         * 逾期与非逾期是否单独拆分还款单
         */
        Boolean splitRepaymentBillByExceedSupported;

        /**
         * 定时终结扣款单结果配置
         */
        DeductBillConfig deductBillConfig;

        /**
         * 提前结清手续费是否 docking 扣
         */
        Boolean earlySettleDockingDeduct;

        /**
         * 资方维度下的分期配置
         */
        StagePlanConfig stagePlanConfig;

        /**
         * feecalculator 还款试算判断提前结清是否需要区分行为和结果
         * true-是
         * false-否
         */
        Boolean fcRepayTrialActAndResultDiscriminated;

        /**
         * bg计算BizCode方式是否进行迁移
         */
        Boolean bgBizCodeMigrate;

        /**
         * 是否通过决策路由选择扣款渠道
         */
        Boolean repayChannelByRoute;

        /**
         * 是否决策路由异常时不使用兜底扣款渠道
         */
        Boolean repayChannelNotByBottom;

        /**
         * 将入账结果推送到结算系统
         */
        Boolean pushIncomeResultToAs;

        /**
         * 将实际分账结果推送到台账系统
         */
        Boolean pushClearingResultToSb;

        /**
         * 将入账结果推送到BG
         */
        Boolean incomeNotify;

        /**
         * 入账结果无需推送到fundcore
         */
        Boolean noneIncomeNotify;

        /**
         * 入账结果推送到BG是否需要借款时金额信息
         */
        Boolean incomeNotifyNeedLendAmt;

        /**
         * FocusLoanCore资方特殊逻辑
         */
        Boolean focusLoanCore;

        /**
         * vh310显示配置走preRepay校验
         */
        Boolean preRepayChecked;

        /**
         * 除银行卡支付外，需要进行preRepay校验的支付方式列表
         */
        List<String> needPreRepayCheckPayTypeList;

        /**
         * 客账入账时需要资方入账明细
         */
        Boolean needFundIncomeDetail;

        /**
         * 需要校验资方分账金额大小，
         * 扣款金额小于资方应分金额时,走兜底扣款
         */
        Boolean needCheckBankShareAmt;

        /**
         * 需要资方先入账，类大地模式
         */
        Boolean needFundIncomeEarly;

        /**
         * 资方多订单扣款
         */
        Boolean fundMultiOrderRepay;

        /**
         * 策略新逻辑，输出资方扣、数禾扣
         */
        Boolean newSplitDeductStrategy;

    }

    /**
     * 资方维度下的扣款单配置
     */
    @Builder
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DeductBillConfig {

        /**
         * 扣款单需要定时置为终态的支付渠道列表
         */
        private List<PayChannel> terminatedPayChannels;

        /**
         * 扣款单需要定时置为终结状态的时间间隔(从扣款单创建时间算起，以秒为单位)
         */
        private Long terminatedIntervalSeconds;

        /**
         * 扣款单需要定时置为终结状态的状态，与RepayQueryResult.RepayResult对应，待改造
         */
        private String terminatedDeductRepayResult;

    }

    /**
     * 资方维度下的分期配置
     */
    @Builder
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StagePlanConfig {

        /**
         * 分期入账前需要依据 PayChannel 调整的 Component 列表(需要调用调费试算的情况)
         */
        private Map<PayChannel, List<ComponentsEnum>> adjustAccountByPayChannelMap;
    }
}
