package cn.caijiajia.feecalculator.common.v3.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel("订单信息")
public class RepaymentOrderVirtuallyV3 {

    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("还款分期")
    private List<RepaymentStagePlanVirtuallyV3> repayStagePlanList;
    @ApiModelProperty("本金")
    private Integer principal;
    @ApiModelProperty("总期数")
    private Integer totalStage;
    @ApiModelProperty("风险费率-用户原始费率")
    private BigDecimal riskIntRate;
    @ApiModelProperty("产品代码")
    private String productCd;
    @ApiModelProperty("子产品代码")
    private String productSubCd;
    @ApiModelProperty("借款费率")
    private BigDecimal annualFeeRate;
    @ApiModelProperty(value = "资金利率")
    private BigDecimal fundCostIntRate;
    @ApiModelProperty("起息日")
    private Date firstInterestDate;
    @ApiModelProperty("资方")
    private String bank;
    @ApiModelProperty("资金包")
    private String assetId;
    @ApiModelProperty("渠道")
    private String channel;
    @ApiModelProperty("优惠券类型")
    private String couponType;

}
