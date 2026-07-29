package cn.caijiajia.hbloandeal.service.lend.limit;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import cn.caijiajia.hbloandeal.util.IntegerUtils;
import cn.caijiajia.hbloandeal.util.Separators;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-12 10:47
 * @Description: 拆单借款限额计算
 */
public class SplitLendAmountLimitCalculator {

    /**
     * 默认最小借款金额
     */
    private static final PeriodAmountMapping DEFAULT_MIN_AMOUNT_MAPPING = PeriodAmountMapping.builder().minAmt(BigDecimal.valueOf(Integer.MIN_VALUE)).build();

    /**
     * <p>计算最低可借款金额</p>
     * <p>计算方式：min(max3(max(资方A最低额度,默认金额A),max(资方B最低额度,默认金额B),...,LD最低限额), max6, max12)</p>
     *
     * @param assetBanks              资方列表
     * @param effectiveStages         有效分期 3,6,12
     * @param routeAssetInfoMaps      路由到的资方拆单信息 key:资方名 value:分期列表和上下限
     * @param ldStageMinAmountMapping LD分期与最小额度映射
     * @param defaultAmountMaps       不同资方对应默认最低限额
     */
    public static int minLoanAmount(List<AssetBank> assetBanks, List<Integer> effectiveStages, Map<String, LendRule> routeAssetInfoMaps, Map<Integer, Integer> ldStageMinAmountMapping, Map<String, Integer> defaultAmountMaps) {
        int stageSize = effectiveStages.size();
        if (stageSize == 0) {
            return 0;
        }

        int[] stageMaxMinAmounts = new int[stageSize];
        for (int i = 0; i < stageSize; i++) {
            Integer stage = effectiveStages.get(i);
            List<Integer> maxAssetMinAmounts;
            if (CollectionUtils.isEmpty(assetBanks)) {
                maxAssetMinAmounts = Lists.newArrayList(defaultAmountMaps.get(BankConstants.DEFAULT_BANK_NAME));
            } else {
                maxAssetMinAmounts = assetBanks.stream().map(assetBank -> calCurrentBankAndStageMax(assetBank, stage, routeAssetInfoMaps, defaultAmountMaps)).collect(Collectors.toList());
            }
            int maxMinAmount = NumberUtils.max(IntegerUtils.mapToIntArray(maxAssetMinAmounts, ldStageMinAmountMapping.getOrDefault(stage, Integer.MIN_VALUE)));
            stageMaxMinAmounts[i] = maxMinAmount;
        }
        return NumberUtils.min(stageMaxMinAmounts);
    }

    /**
     * 计算当前资方、分期最大资方最低限额
     *
     * @param assetBank          当前资方
     * @param stage              当前分期
     * @param routeAssetInfoMaps 路由到的资方拆单信息
     * @param defaultAmountMaps  计算最低限额参数
     */
    private static int calCurrentBankAndStageMax(AssetBank assetBank, Integer stage, Map<String, LendRule> routeAssetInfoMaps, Map<String, Integer> defaultAmountMaps) {
        String bank = assetBank.getAssetBank();
        String assetProductId = assetBank.getAssetProductId();
        if (StringUtils.isEmpty(bank)) {
            return defaultAmountMaps.get(BankConstants.DEFAULT_BANK_NAME);
        }

        // 最低限额
        int defaultAmount = defaultAmountMaps.get(bank);

        // 筛选出当前分期的资方数据
        LendRule lendRule = routeAssetInfoMaps.get(bank + Separators.HORIZONTAL + assetProductId);
        if (lendRule == null || CollectionUtils.isEmpty(lendRule.getPeriodAmountMapping())) {
            return defaultAmount;
        }

        PeriodAmountMapping periodAmountMapping = lendRule.getPeriodAmountMapping().stream()
                .filter(amountMapping -> stage.equals(amountMapping.getPeriod())).findFirst()
                .orElse(DEFAULT_MIN_AMOUNT_MAPPING);

        // max(资方最低额度,默认金额)
        return NumberUtils.max(periodAmountMapping.getMinAmt().intValue() * 100, defaultAmount);
    }

    /**
     * <p>计算最大可借款金额</p>
     * <p>计算方式：min(max(min3(sum(资方A最大额度,资方B最大额度,...),sum(拆单资方A最大借款金额,拆单资方B最大借款金额,...),LD最大限额),min6,min12), 可用金额)</p>
     *
     * @param assetBanks                  资方列表
     * @param effectiveStages             有效分期 3,6,12
     * @param routeAssetInfoMaps          路由到的资方拆单信息 key:资方名 value:分期列表和上下限
     * @param assetLendSplitMaxAmountMaps 拆单资方借款最大限额
     * @param ldStageMaxAmountMapping     LD分期与最大额度映射
     * @param availableLimit              可用金额
     */
    public static int maxLoanAmount(List<AssetBank> assetBanks, List<Integer> effectiveStages, Map<String, LendRule> routeAssetInfoMaps,
                                    Map<String, Integer> assetLendSplitMaxAmountMaps, Map<Integer, Integer> ldStageMaxAmountMapping, Integer availableLimit) {
        int stageSize = effectiveStages.size();
        int[] stageMinAmounts = new int[stageSize];
        for (int i = 0; i < stageSize; i++) {
            Integer stage = effectiveStages.get(i);
            // LD最大限额
            Integer ldMaxLimitAmount = ldStageMaxAmountMapping.getOrDefault(stage, Integer.MAX_VALUE);
            int splitAssetMaxAmountSum = getSplitAssetMaxAmountSum(assetBanks, assetLendSplitMaxAmountMaps);
            boolean assetBankIsNullOrEmpty = CollectionUtils.isEmpty(assetBanks) || assetBanks.stream().map(AssetBank::getAssetBank).anyMatch(StringUtils::isEmpty);
            // 当前分期，资方最大额度总和与LD最大限额的最小值
            int stageMinAmount;
            if (assetBankIsNullOrEmpty) {
                stageMinAmount = NumberUtils.min(splitAssetMaxAmountSum, ldMaxLimitAmount);
            } else {
                int assetMaxAmountSum = getAssetMaxAmountSum(assetBanks, routeAssetInfoMaps, stage);
                //如果资方列表中存在未设定分期上线的数据时，只取ld的最大限额
                stageMinAmount = assetMaxAmountSum < 0 ? NumberUtils.min(splitAssetMaxAmountSum, ldMaxLimitAmount) : NumberUtils.min(assetMaxAmountSum, splitAssetMaxAmountSum, ldMaxLimitAmount);
            }
            stageMinAmounts[i] = stageMinAmount;
        }
        return NumberUtils.min(NumberUtils.max(stageMinAmounts), availableLimit);
    }

    // 指定分期的资方最大额度总和
    private static int getSplitAssetMaxAmountSum(List<AssetBank> assetBanks, Map<String, Integer> assetLendSplitMaxAmountMaps) {
        // 非拆单时，取最大int值
        if (MapUtils.isEmpty(assetLendSplitMaxAmountMaps)) {
            return Integer.MAX_VALUE;
        }
        return assetBanks.stream().mapToInt(assetBank -> assetLendSplitMaxAmountMaps.getOrDefault(assetBank.getAssetBank(), assetLendSplitMaxAmountMaps.get(BankConstants.DEFAULT_BANK_NAME))).sum();
    }

    // 指定分期的资方最大额度总和
    private static int getAssetMaxAmountSum(List<AssetBank> assetBanks, Map<String, LendRule> routeAssetInfoMaps, Integer stage) {
        int assetAmountSum = 0;
        for (AssetBank assetBank : assetBanks) {
            int currentStageMaxAmount = getCurrentStageMaxAmount(assetBank, stage, routeAssetInfoMaps);
            if (currentStageMaxAmount < 0) {
                assetAmountSum = currentStageMaxAmount;
                break;
            }
            assetAmountSum += currentStageMaxAmount;
        }
        return assetAmountSum;
    }

    /**
     * 筛选出当前分期的资方最大额度
     *
     * @param assetBank          资方信息
     * @param stage
     * @param routeAssetInfoMaps 路由到的资方拆单信息
     * @return
     */
    private static int getCurrentStageMaxAmount(AssetBank assetBank, Integer stage, Map<String, LendRule> routeAssetInfoMaps) {
        LendRule lendRule = routeAssetInfoMaps.get(assetBank.getAssetBank() + Separators.HORIZONTAL + assetBank.getAssetProductId());
        if (lendRule == null || CollectionUtils.isEmpty(lendRule.getPeriodAmountMapping())) {
            return Integer.MIN_VALUE;
        }
        return lendRule.getPeriodAmountMapping().stream()
                .filter(amountMapping -> stage.equals(amountMapping.getPeriod()))
                .mapToInt(amountMapping -> amountMapping.getMaxAmt().intValue() * 100)
                .findFirst().orElse(Integer.MIN_VALUE);
    }

}
