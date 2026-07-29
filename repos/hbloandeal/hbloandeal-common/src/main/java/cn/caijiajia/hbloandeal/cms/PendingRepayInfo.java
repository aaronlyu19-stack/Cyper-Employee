package cn.caijiajia.hbloandeal.cms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * Created by Terry on 2019/11/5.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "近期待还信息")
public class PendingRepayInfo {
    @ApiModelProperty("待还标题描述")
    private String title ;

    @ApiModelProperty("待还金额描述,如轻资产,则不给具体金额")
    private String repaymentTip;

    @ApiModelProperty("距离待还订单的天数")
    private int daysToCalculatePendingRepay;

    @ApiModelProperty("用户近期是否有待还")
    private boolean hasPendingRepay;

    @ApiModelProperty("是否包含轻资产待还")
    private boolean containsLightAssetRepay;

    @ApiModelProperty("是否逾期")
    private boolean exceeded;

    @ApiModelProperty("还款金额, 单位: 分")
    private Integer repayAmount;

    @ApiModelProperty("逾期部分的金额, 单位:分")
    private Integer exceededAmount;
}
