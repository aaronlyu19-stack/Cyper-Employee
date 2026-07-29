package cn.caijiajia.loancore.function.fee.repay.factory;

import cn.caijiajia.loancore.common.type.EarlySettleAdvSettleFeeCalcType;
import cn.caijiajia.loancore.common.type.EarlySettleGuaranteeFeeCalcType;
import cn.caijiajia.loancore.common.type.EarlySettleInterestCalcType;
import cn.caijiajia.loancore.function.fee.repay.factory.impl.*;
import com.google.common.collect.Maps;

import java.util.Map;

public class EarlySettleFactory {
    private static final Map<EarlySettleAdvSettleFeeCalcType, IEarlySettleAdvSettleFeeCalculator> ADV_SETTLE_FEE_MAP = Maps.newHashMap();
    private static final Map<EarlySettleInterestCalcType, IEarlySettleInterestCalculator> INTEREST_MAP = Maps.newHashMap();
    private static final Map<EarlySettleGuaranteeFeeCalcType, IEarlySettleGuaranteeFeeCalculator> GURANTEE_FEE_MAP = Maps.newHashMap();


    static {
        ADV_SETTLE_FEE_MAP.put(EarlySettleAdvSettleFeeCalcType.BAFFLE_DAY_RATE,
                new EarlySettleIAdvSettleFeeCalculatorBaffleDayRateImpl());
        ADV_SETTLE_FEE_MAP.put(EarlySettleAdvSettleFeeCalcType.BAFFLE_MONTH_RATE,
                new EarlySettleIAdvSettleFeeCalculatorBaffleMonthRateImpl());

        INTEREST_MAP.put(EarlySettleInterestCalcType.FULL,
                new EarlySettleInterestCalculatorFullImpl());
        INTEREST_MAP.put(EarlySettleInterestCalcType.ORDER_RATE,
                new EarlySettleInterestCalculatorOrderRateImpl());
        INTEREST_MAP.put(EarlySettleInterestCalcType.ACCOUNTING_AMT,
                new EarlySettleInterestWithAcctingImpl());

        GURANTEE_FEE_MAP.put(EarlySettleGuaranteeFeeCalcType.FULL,
                new EarlySettleGuaranteeFeeCalculatorFullImpl());
        GURANTEE_FEE_MAP.put(EarlySettleGuaranteeFeeCalcType.DIFF,
                new EarlySettleGuaranteeFeeCalculatorDiffImpl());

    }


    public static IEarlySettleAdvSettleFeeCalculator getAdvSettleFeeCalculator(EarlySettleAdvSettleFeeCalcType advSettleFeeCalcType) {
        if (!ADV_SETTLE_FEE_MAP.containsKey(advSettleFeeCalcType)) {
            throw new UnsupportedOperationException();
        }
        return ADV_SETTLE_FEE_MAP.get(advSettleFeeCalcType);
    }

    public static IEarlySettleInterestCalculator getInterestCalculator(EarlySettleInterestCalcType interestCalcType) {
        if (!INTEREST_MAP.containsKey(interestCalcType)) {
            throw new UnsupportedOperationException();
        }
        return INTEREST_MAP.get(interestCalcType);
    }

    public static IEarlySettleGuaranteeFeeCalculator getGuaranteeFeeCalculator(EarlySettleGuaranteeFeeCalcType guaranteeCalcType) {
        if (!GURANTEE_FEE_MAP.containsKey(guaranteeCalcType)) {
            throw new UnsupportedOperationException();
        }
        return GURANTEE_FEE_MAP.get(guaranteeCalcType);
    }

}
