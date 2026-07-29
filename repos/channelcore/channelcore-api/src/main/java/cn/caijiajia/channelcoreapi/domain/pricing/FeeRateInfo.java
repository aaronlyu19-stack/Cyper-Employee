package cn.caijiajia.channelcoreapi.domain.pricing;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@Accessors(chain = true)
public class FeeRateInfo {
    /** 期数 **/
    private Integer stage;

    /** <strong>实际月费率</strong>
     *  * 月费率是通过 excel pmt公式计算得来
     *  * 月费率不适用于对客展示
     *  * 实际年化费率 = 实际月费率 * 12 * 1.8
     *  **/
    private BigDecimal feeRate;

    /** <strong>实际日费率</strong>
     *  * 实际日费率 = 实际月费率 / 30
     *  **/
    private BigDecimal dayFeeRate;

    /** <strong>名义年化费率</strong>
     *  * 对客展示年化费率
     *  * 除以12展示月费率
     *  **/
    private BigDecimal annualFeeRate;
}