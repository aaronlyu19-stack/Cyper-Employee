package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;


/**
 * 利率类型信息
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateTypeBo {

    @ApiModelProperty("利率类型")
    private String rateType;

    @ApiModelProperty("利率")
    private BigDecimal rate;
}
