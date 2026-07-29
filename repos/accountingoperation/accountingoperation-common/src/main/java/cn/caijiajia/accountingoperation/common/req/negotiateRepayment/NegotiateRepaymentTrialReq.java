package cn.caijiajia.accountingoperation.common.req.negotiateRepayment;

import cn.caijiajia.accountingoperation.common.constants.NegotiateRepayProcess;
import cn.caijiajia.accountingoperation.common.constants.NegotiateRepayTrialTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: Xia Yu
 * @Description: 协商还款试算请求体
 * @Date:Create: in 2023/11/16 11:39
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "协商还款试算请求体")
public class NegotiateRepaymentTrialReq implements Serializable {

    private static final long serialVersionUID = 5539424763979377615L;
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

    @ApiModelProperty(value = "试算类型")
    private NegotiateRepayTrialTypeEnum type;

    @ApiModelProperty(value = "经办id")
    private Long handleId;

    @ApiModelProperty(value = "内部经办id")
    private String internalHandleId;

    @ApiModelProperty(value = "调账类型")
    @Builder.Default
    private String adjustType = "特殊减免";

}
