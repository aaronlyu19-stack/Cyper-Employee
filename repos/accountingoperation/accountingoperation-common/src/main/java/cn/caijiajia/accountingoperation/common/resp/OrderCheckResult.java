package cn.caijiajia.accountingoperation.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 单订单校验结果
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("单订单校验结果")
public class OrderCheckResult {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("校验结果: NORMAL/CHECK_NOT_PASS/REFUNDING/REFUND_SUCCESS/REFUND_FAILED")
    private String checkResult;

    @ApiModelProperty("拦截编码")
    private String interceptCode;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("退款金额（分）")
    private Integer refundAmount;

    @ApiModelProperty("退款流水号")
    private String refundSerNo;
}
