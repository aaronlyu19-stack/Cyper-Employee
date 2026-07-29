package cn.caijiajia.accountingoperation.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 查询处理中工单响应
 *
 * @author: wuqingwu
 * @create: 2025/09/02 17:29
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "查询工单响应参数")
public class WorkOrderQueryResp {

    @ApiModelProperty("用户标识")
    private String uid;
    @ApiModelProperty("工单列表")
    private List<WorkOrderDetailVo> workOrderDetailVoList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WorkOrderDetailVo {
        @ApiModelProperty("订单号")
        private String orderNo;
        @ApiModelProperty("工单号")
        private String workOrderNo;
        @ApiModelProperty("工单类型，REFUND-退款，REPAY_REVERSE-还款冲销，RECREATE_ORDER-重建订单")
        private String workOrderType;
    }
}
