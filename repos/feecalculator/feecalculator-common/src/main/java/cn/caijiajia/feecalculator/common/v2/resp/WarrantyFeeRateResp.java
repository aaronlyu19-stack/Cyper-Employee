package cn.caijiajia.feecalculator.common.v2.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author yinjiaqi
 * @Date 2018/7/12 下午6:24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WarrantyFeeRateResp {
    /**
     * 首期保费费率
     */
    private BigDecimal firstWarrantyFeeRate;
    /**
     * 余期保费费率
     */
    private BigDecimal remainingWarrantyFeeRate;
}
