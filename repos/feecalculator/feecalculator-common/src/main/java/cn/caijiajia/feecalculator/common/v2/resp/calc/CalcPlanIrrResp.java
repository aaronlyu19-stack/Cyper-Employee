package cn.caijiajia.feecalculator.common.v2.resp.calc;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;

/**
 * @author zhangxin
 * @date 2019-09-20 13:50
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CalcPlanIrrResp {

    @ApiModelProperty("名义年化费率")
    private BigDecimal nameAnnualFeeRate;

    @ApiModelProperty("实际年化费率")
    private BigDecimal realAnnualFeeRate;
}
