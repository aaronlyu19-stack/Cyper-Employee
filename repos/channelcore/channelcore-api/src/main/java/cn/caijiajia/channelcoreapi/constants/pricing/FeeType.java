package cn.caijiajia.channelcoreapi.constants.pricing;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 费率类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/4
 */
@Getter
@AllArgsConstructor
public enum FeeType {

    /**
     * 年化利率
     */
    ANNUAL_FEE_RATE("annualFeeRate"),
    /**
     * 等本等费-月利率
     */
    FEE_RATE("feeRate");

    private final String code;
}
