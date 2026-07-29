package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayTrialDto;
import cn.caijiajia.feecalculator.common.v2.bo.NegotiateStagePlan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/23 19:06
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "协商还款申请信息")
public class NegotiateRepayInfoBo implements Serializable {
    private static final long serialVersionUID = -6296440641035790112L;

    @ApiModelProperty(value = "用户ID")
    private String uid;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "协商还款金额")
    private Integer negotiateAmount;

    @ApiModelProperty(value = "协商还款期数")
    private Integer negotiateStage;

    @ApiModelProperty(value = "首次还款日期")
    private Date firstRepaymentDate;

    @ApiModelProperty(value = "申请流水号")
    private String bizSerial;

    @ApiModelProperty(value = "经办id")
    private Long handleId;

    @ApiModelProperty(value = "内部经办id")
    private String internalHandleId;

    @ApiModelProperty(value = "调账类型")
    @Builder.Default
    private String adjustType = "特殊减免";

    @ApiModelProperty(value = "调账工单号")
    private String adjustWorkOrderNo;

    @ApiModelProperty(value = "订单剩余未还总金额")
    private Integer leftAmount;

    @ApiModelProperty(value = "协商还款计划")
    private List<NegotiateRepayTrialDto.NegotiateStagePlanInfo> negotiateStagePlan;
}
