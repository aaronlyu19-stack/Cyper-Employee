package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.contants.RepaymentWay;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("还款方式信息")
public class RepaymentWayBo {

    @ApiModelProperty("还款方式title")
    private String title;

    @ApiModelProperty("还款方式说明")
    private String tips;

    @ApiModelProperty("是否默认选中")
    private Boolean defaultSelected;

    @ApiModelProperty("是否可用")
    private Boolean disabled;

    @ApiModelProperty("还款方式")
    private RepaymentWay repaymentWayType;

    @ApiModelProperty("tub")
    private String iconUrl;

    @ApiModelProperty("还款方式说明展示位置")
    private String tipsDisplayLocation;

    @ApiModelProperty("息费说明标题")
    private String interestRateTitle;

    @ApiModelProperty("息费说明")
    private String interestRateDesc;
}
