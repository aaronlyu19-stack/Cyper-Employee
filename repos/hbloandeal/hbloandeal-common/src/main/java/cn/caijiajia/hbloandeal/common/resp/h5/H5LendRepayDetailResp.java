package cn.caijiajia.hbloandeal.common.resp.h5;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;


@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "借还详情返回参数")
public class H5LendRepayDetailResp {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("订单Id")
    private String orderId;

    @ApiModelProperty("订单状态")
    private String orderStatus;

    @ApiModelProperty("订单状态展示")
    private String orderStatusDesc;

    @ApiModelProperty("剩余订单本金，单位元")
    private String remainLendAmount;

    @ApiModelProperty("总分期")
    private Integer totalStage;

    @ApiModelProperty("借款详情")
    private LendDetail lendDetail;

    @ApiModelProperty("还款详情")
    private RepayDetail repayDetail;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendDetail {
        @ApiModelProperty("借款金额，单位元")
        private String lendAmount;
        @ApiModelProperty("还款方式")
        private String repayType;
        @ApiModelProperty("合同开始日期")
        private Date contractStartDate;
        @ApiModelProperty("合同结束日期")
        private Date contractEndDate;
        @ApiModelProperty("合同url")
        private String contractUrl;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayDetail {
        @ApiModelProperty("已还本金，单位元")
        private String repayPrincipal;

        @ApiModelProperty("已还利息，单位元")
        private String repayInterest;

        @ApiModelProperty("已还担保费，单位元")
        private String repayGuaranteeFee;

        @ApiModelProperty("已还罚息，单位元")
        private String repayPenaltyFee;
    }
}
