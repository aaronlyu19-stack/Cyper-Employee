package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;



@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponMarket {

    @ApiModelProperty("展示文案")
    private String message;

    @ApiModelProperty("推荐金额")
    private Integer lendAmount;

    @ApiModelProperty("推荐期数")
    private Integer stage;

    @ApiModelProperty("按钮文案")
    private String buttonText;
}
