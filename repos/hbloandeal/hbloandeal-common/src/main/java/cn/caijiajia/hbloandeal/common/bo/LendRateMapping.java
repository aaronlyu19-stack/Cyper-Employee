package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 利率映射
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateMapping {

    @ApiModelProperty("日利率百分号")
    private String dayPercent;

    @ApiModelProperty("期利率百分号")
    private String stagePercent;

    @ApiModelProperty("年利率百分号")
    private String yearPercent;

    @ApiModelProperty("日利率千分号")
    private String dayThousand;

    @ApiModelProperty("期利率千分号")
    private String stageThousand;

    @ApiModelProperty("年利率千分号")
    private String yearThousand;

    @ApiModelProperty("日利率小数点")
    private String dayNumber;

    @ApiModelProperty("期利率小数点")
    private String stageNumber;

    @ApiModelProperty("年利率小数点")
    private String yearNumber;

    @ApiModelProperty("日利率千元文案")
    private String dayThousandMessage;

    @ApiModelProperty("日利率万元文案")
    private String dayTenThousandMessage;

    @ApiModelProperty("日利率文案")
    private String dayMessage;

    @ApiModelProperty("日息费文案")
    private String dayInterestMessage;

}
