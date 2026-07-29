package cn.caijiajia.channelcoreapi.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.BooleanUtils;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * <pre>
 * 借款模式枚举
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/9/17
 */
@Getter
@AllArgsConstructor
public enum LendMode {

    /**
     * 36定价
     */
    PRICE36(false, BigDecimal.valueOf(35.99)),
    /**
     * 36定价+权益
     */
    PRICE36_WITH_EQUITY(true, BigDecimal.valueOf(23.99)),
    /**
     * 24定价
     */
    PRICE24(false, BigDecimal.valueOf(23.99));

    /**
     * 是否支持权益
     */
    private final boolean supportEquityLend;

    /**
     * 最大年化费率
     */
    private final BigDecimal maxAnnualFeeRate;

    /**
     * 根据借款年化费率获取支持的借款模式
     *
     * @param lendFeeRate              借款年化费率
     * @param channelSupportEquityLend 是否使用权益
     * @param supportLendModelList     渠道支持的借款模式
     * @return 借款模式
     */
    public static LendMode getByMaxAnnualFeeRate(BigDecimal lendFeeRate, Boolean channelSupportEquityLend, List<LendMode> supportLendModelList) {
        // 根据用户借款定价过滤支持模式
        return supportLendModelList.stream()
                .filter(lendMode -> lendMode.getMaxAnnualFeeRate().compareTo(lendFeeRate) <= 0)
                .filter(lendMode ->
                        // 选择权益并且存在支持权益的模式
                        (BooleanUtils.isTrue(channelSupportEquityLend) && lendMode.isSupportEquityLend()) ||
                                // 不选择权益并且存在不支持权益的模式
                                (!BooleanUtils.isTrue(channelSupportEquityLend) && !lendMode.isSupportEquityLend()))
                .max(Comparator.comparing(LendMode::getMaxAnnualFeeRate))
                .orElse(null);
    }
}
