package cn.caijiajia.feecalculator.domain.bo.configs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 账务相关配置（包含资金、产品、渠道等）
 *
 * @author 1+7
 * @date 2024/1/29 上午11:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountingConfigBo {

    /**
     * 保费切割点 0.2399、0.3599....
     */
    private BigDecimal guaranteeFeePointcut;

    /**
     * 保费切割点（by分期）
     * key:期数
     * val：切割点，0.2399、0.3599....
     */
    private Map<Integer, BigDecimal> guaranteeFeeRateByStage;

    /**
     * 扣款方式
     */
    private String paymentModel;

    /**
     * 是否AMC模式
     */
    private boolean amcFeeMode;

    /**
     * AMC模式切线
     */
    private BigDecimal amcFeePointCut;
}
