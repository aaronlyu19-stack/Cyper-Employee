package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.productconfig.common.constant.RateType;
import lombok.*;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class EqualPrincipalAndFeeByDay extends BaseLendingTrial {

    @NotNull
    @Size(min = 1, max = 1)
    private Map<RateType, BigDecimal> rate;

    /**
     * 起息日
     */
    private Date initInterestDate;

    /**
     * 算息天数
     */
    private Integer interestDays;

}
