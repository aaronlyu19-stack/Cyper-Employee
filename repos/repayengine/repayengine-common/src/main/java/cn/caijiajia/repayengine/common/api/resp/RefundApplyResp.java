package cn.caijiajia.repayengine.common.api.resp;

import cn.caijiajia.repayengine.common.enums.RefundResultStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 退款申请响应
 *
 * @author wangtaotao
 * @date 2026/03/31
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "退款申请响应")
public class RefundApplyResp {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("退款结果")
    private RefundResultStatus refundResult;

    @ApiModelProperty("退款流水号")
    private String refundSerNo;

    @ApiModelProperty("失败原因")
    private String failReason;
}
