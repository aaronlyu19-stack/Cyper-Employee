package cn.caijiajia.feecalculator.common.v2.req.rtngoods;

import cn.caijiajia.feecalculator.common.v2.bo.RtnGoodsStagePlanDom;
import cn.caijiajia.productconfig.common.bo.Coupon;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2020/5/9 14:53
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("退货试算请求")
public class RtnGoodsTrailReq {
    @NotNull(message = "订单号不能为空")
    @ApiModelProperty("订单号")
    private String orderNo;
    @NotNull(message = "资方不能为空")
    @ApiModelProperty("资方")
    private String bank;
    @NotNull(message = "资方资产编号不能为空")
    @ApiModelProperty("资方资产编号")
    private String assetId;
    @NotNull(message = "产品编号")
    @ApiModelProperty("产品编号")
    private String product;
    @ApiModelProperty("订单借款优惠券信息")
    private Coupon lendCoupon;
    @ApiModelProperty("退货订单的所有分期信息")
    @NotEmpty
    @Valid
    private List<RtnGoodsStagePlanDom> stagePlanDomList;
    @NotNull(message = "申请退货金额不能为空")
    @ApiModelProperty("申请退货金额")
    @Min(0)
    private Integer applyRtnGoodsPrincipal;
    @NotNull(message = "总分期数不能为空")
    @ApiModelProperty("总分期数")
    @Min(1)
    private Integer totalStage;
    @NotNull(message = "申请退货日不能为空")
    @ApiModelProperty("申请退货日")
    private Date applyRtnGoodsDay;

    @ApiModelProperty("订单借款申请金额（无交易满减券时，与借据本金相同）")
    @Min(1)
    private Integer applyLoanPrincipal;

    @ApiModelProperty("订单历史总申请退货金额")
    @Min(0)
    private Integer allApplyRtnGoodsPrincipal;

}
