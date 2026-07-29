package cn.caijiajia.lendengine.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 功能: 借款订单装填校验返回
 *
 * @author 陈敬轩
 * @date 2025/7/15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderStatusCheckResp {

    @ApiModelProperty("是否可注销,true 可注销, false 不可注销")
    private Boolean canClose;

    @ApiModelProperty("校验未通过订单列表")
    private List<OrderInfo> unfinishedOrders;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class OrderInfo {
        @ApiModelProperty("订单编号/流水号")
        private String orderNo;
        @ApiModelProperty("资金包")
        private String assetId;
        @ApiModelProperty("借款金额")
        private Long lendAmount;
        @ApiModelProperty("校验未通过原因")
        private String refuseReason;
    }

}
