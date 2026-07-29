package cn.caijiajia.accountingoperation.common.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayPlanInfoDto {

    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("分期号")
    private String planNo;
    @ApiModelProperty("分期数")
    private String stageNo;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("资金包")
    private String assetId;
    @ApiModelProperty("资方")
    private String bank;
    @ApiModelProperty("剩余应还金额")
    private Integer leftAmount;
    @ApiModelProperty("还款日期")
    private Date repaymentDate;
    @ApiModelProperty("逾期状态")
    private String exceedStatus;
    @ApiModelProperty("获取标")
    private String obtainedLabel;
    @ApiModelProperty("是否置灰")
    private boolean setGray;
}
