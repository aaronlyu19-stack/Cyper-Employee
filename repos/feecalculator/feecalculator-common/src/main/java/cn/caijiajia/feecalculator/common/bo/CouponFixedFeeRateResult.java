package cn.caijiajia.feecalculator.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponFixedFeeRateResult {
    private BigDecimal calculationIRR;
    private BigDecimal fixedFeeRate;
}
