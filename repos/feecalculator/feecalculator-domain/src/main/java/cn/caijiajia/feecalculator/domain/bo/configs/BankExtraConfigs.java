package cn.caijiajia.feecalculator.domain.bo.configs;

import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankExtraConfigs {

    // 资方放款上限利率
    private RateUpperLimit rateUpperLimit;

    // 非提前结清资方退款挡板
    private Map<String, SettleUpperLimit> settleUpperLimitByAssetId;

    /**
     * 低费率场景,保费切线兼容策略
     */
    private String lowRateCutLineStrategy;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RateUpperLimit {
        // 利率口径：APR/IRR
        private String valType;
        // 利率值
        private BigDecimal value;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SettleUpperLimit{
        //  利率值(IRR口径)
        private BigDecimal value;
        // 开始时间
        private Date startDate;

    }

    public enum LowRateDealStrategy{
        // 和用户定价取小
        MIN_WITH_RATE

    }

}

