package cn.caijiajia.repayengine.common.api.resp;

import cn.caijiajia.repayengine.common.enums.RefundResultStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 批量退款申请响应
 * <p>
 * 批量退款支持部分成功，调用方需遍历 results 逐笔检查 refundResult 状态，对失败的笔做相应处理。
 * </p>
 *
 * @author wangtaotao
 * @date 2026/04/02
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "批量退款申请响应")
public class BatchRefundApplyResp {

    @ApiModelProperty("退款流水号")
    private String refundSerNo;

    @ApiModelProperty("退款结果列表")
    private List<BatchRefundItemResp> results;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(description = "批量退款明细结果")
    public static class BatchRefundItemResp {

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("退款结果")
        private RefundResultStatus refundResult;

        @ApiModelProperty("失败原因")
        private String failReason;
    }
}