package cn.caijiajia.repayengine.common.api.req;

import cn.caijiajia.repayengine.common.enums.RefundScene;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 批量退款申请请求
 *
 * @author wangtaotao
 * @date 2026/04/02
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "批量退款申请请求")
public class BatchRefundApplyReq {

    @ApiModelProperty("用户ID")
    @NotBlank(message = "用户ID不能为空")
    private String uid;

    @ApiModelProperty("退款流水号（幂等键）")
    @NotBlank(message = "退款流水号不能为空")
    private String refundSerNo;

    @ApiModelProperty("请求来源，非必传")
    private String requestSource;

    @ApiModelProperty("退款场景")
    @NotNull(message = "退款场景不能为空")
    private RefundScene refundScene;

    @ApiModelProperty("退款明细列表")
    @NotEmpty(message = "退款明细列表不能为空")
    @Valid
    private List<BatchRefundItem> refundItems;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(description = "批量退款明细项")
    public static class BatchRefundItem {

        @ApiModelProperty("订单号")
        @NotBlank(message = "订单号不能为空")
        private String orderNo;

        @ApiModelProperty("退款金额（分），非必传，未传时自动调用feecalculator试算获取退款金额")
        private Integer refundAmount;

        @ApiModelProperty("是否仅退款，仅退款时退款金额必传，不调用试算，不推送loancore记应退")
        private Boolean refundOnly;
    }
}