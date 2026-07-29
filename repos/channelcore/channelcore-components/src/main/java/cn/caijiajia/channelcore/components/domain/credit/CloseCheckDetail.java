package cn.caijiajia.channelcore.components.domain.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 客户注销校验详情
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ApiModel("客户注销校验详情")
public class CloseCheckDetail {

    @ApiModelProperty("在贷订单列表")
    private List<OrderDetail> orders;

    @ApiModelProperty("退款订单号列表")
    private List<String> orderNos;

    @ApiModelProperty("待退款总金额(分)")
    private Long totalRefundAmount;

    @ApiModelProperty("未终态运营工单ID列表")
    private List<String> taskIds;

    @ApiModelProperty("未终态权益订单号列表")
    private List<String> benefitOrderNos;

    @ApiModelProperty("未终态会员账号列表")
    private List<String> vipAccountNos;

    @ApiModelProperty("溢缴款金额(分)")
    private Long overpayAmount;

    @Getter
    @Setter
    @ApiModel("订单详情")
    public static class OrderDetail {

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("资金包")
        private String assetId;

        @ApiModelProperty("待还金额(分)")
        private Long pendingAmount;
    }
}
