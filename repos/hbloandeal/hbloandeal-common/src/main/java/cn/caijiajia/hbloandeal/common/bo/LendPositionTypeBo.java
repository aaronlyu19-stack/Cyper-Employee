package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.common.enums.LendRatePositionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;



/**
 * 利率位置类型信息
 *
 * @author gyk
 * @date 2023-03-13
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendPositionTypeBo {

    @ApiModelProperty("模版文案")
    private String templateMessage;

    @ApiModelProperty("利率位置信息")
    private LendRatePositionEnum ratePositionEnum;
}
