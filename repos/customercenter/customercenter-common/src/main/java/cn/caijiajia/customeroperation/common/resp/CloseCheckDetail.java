package cn.caijiajia.customeroperation.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 注销校验详情
 *
 * @author 陈敬轩
 * @date 2025/8/15 17:12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("客户注销校验详情")
public class CloseCheckDetail {

    @ApiModelProperty("在贷订单列表")
    private List<LoanOrderDetail> loanOrders;

    @ApiModelProperty("非终态未入账订单列表")
    private List<UnrecordedOrderDetail> unrecordedOrders;

    @ApiModelProperty("待退款信息")
    private ReFundInfo refundInfo;

    @ApiModelProperty("非终态运营工单列表")
    private List<WorkOrder> workerOrders;

    @ApiModelProperty("非终态会员订单列表")
    private List<VipOrder> vipOrders;

    @ApiModelProperty("溢缴款金额(分)")
    private Long overpayAmount;

    @ApiModelProperty("非终态风险审核数量")
    private Integer unfinishedAuditNum;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("在贷订单详情")
    public static class LoanOrderDetail {
        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("资金包")
        private String assetId;

        @ApiModelProperty("待还金额(分)")
        private Long pendingAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("未入账订单详情")
    public static class UnrecordedOrderDetail {
        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("资金包")
        private String assetId;

        @ApiModelProperty("借款金额(分)")
        private Long loanAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("待退款信息")
    public static class ReFundInfo {
        @ApiModelProperty("退款订单号列表")
        private List<String> orderNos;

        @ApiModelProperty("待退款总金额(分)")
        private Long totalRefundAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("非终态工单信息")
    public static class WorkOrder {
        @ApiModelProperty("工单号")
        private String workOrderNo;

        @ApiModelProperty("工单类型")
        private String workOrderType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel("非终态会员订单信息")
    public static class VipOrder {

        @ApiModelProperty("产品类型")
        private String productClass;

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("订单状态")
        private String status;
    }

}
