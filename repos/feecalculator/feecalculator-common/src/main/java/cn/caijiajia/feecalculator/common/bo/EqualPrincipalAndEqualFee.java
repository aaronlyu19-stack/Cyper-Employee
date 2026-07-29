package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class EqualPrincipalAndEqualFee extends BaseLendingTrial {

    @NotNull
    @Size(min = 1, max = 1)
    private Map<RateType, BigDecimal> rate;

    /**
     * 资金成本IRR
     */
    private BigDecimal capitalIRR;
    /**
     * 对客IRR,用户年化费率
     */
    private BigDecimal annualFeeRate;
    /**
     * 倍数
     */
    private BigDecimal multiple;

    /**
     * 优惠券只调减保费
     */
    private Boolean couponAdjustWarrantyFee;


}
