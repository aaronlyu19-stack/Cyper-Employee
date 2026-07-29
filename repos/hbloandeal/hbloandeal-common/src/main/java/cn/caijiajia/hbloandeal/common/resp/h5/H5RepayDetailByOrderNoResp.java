package cn.caijiajia.hbloandeal.common.resp.h5;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款详情by订单号")
public class H5RepayDetailByOrderNoResp {

    private String orderNo;

    private List<RepayDetail> repayDetailList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayDetail {
        @ApiModelProperty("已还总金额，单位元")
        private String repayAmount;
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
