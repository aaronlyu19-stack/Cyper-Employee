package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;



@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendCouponExhibitionSparklingResponse {

    @ApiModelProperty("文案")
    private String message;

    @ApiModelProperty("按钮名称")
    private String buttonName;

    @ApiModelProperty("最终减免金额: 单位分（如果需要计算，此值应当是计算后的结果）")
    private Integer discountAmount;

    @ApiModelProperty("最小门槛: 单位分")
    private Integer minLoan;

    @ApiModelProperty("最大门槛: 单位分")
    private Integer maxLoan;

    @ApiModelProperty("最大可借金额: 单位分")
    private Integer maxLendAmount;
}
