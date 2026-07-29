package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.feecalculator.common.bo.DiscountCoupon;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/21 10:56
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("还款试算请求参数")
public class RepaymentTrialReq {

    @ApiModelProperty("还款订单列表-订单制还款使用")
    @NotEmpty
    private List<RepayTrialOrder> repayTrialOrders;

    @ApiModelProperty("还款日期")
    @NotNull
    private Date repayDate;

    @ApiModelProperty("优惠券信息")
    private List<DiscountCoupon> coupon;

    @ApiModelProperty("本次还款金额")
    @NotNull
    private Integer repayAmount;

    @ApiModelProperty("溢缴款金额")
    private Integer overPayAmount;

    @ApiModelProperty("是否是账期制")
    @NotNull
    private Boolean isBill;

}
