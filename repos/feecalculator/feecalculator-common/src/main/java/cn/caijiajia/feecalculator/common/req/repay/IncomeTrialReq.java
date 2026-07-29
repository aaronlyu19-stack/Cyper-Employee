package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.feecalculator.common.bo.DiscountCoupon;
import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/29 11:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IncomeTrialReq {

    @ApiModelProperty("还款流水号")
    private String repaySerial;

    @ApiModelProperty("还款日期")
    @NotNull
    private Date repayDate;

    @ApiModelProperty("优惠券信息")
    private DiscountCoupon coupon;

    @ApiModelProperty("还款入账明细")
    @NotEmpty
    @Valid
    private List<IncomeTrialByDeduct> incomeTrialByDeducts;

    @ApiModelProperty("还款订单列表-订单制还款使用")
    @NotEmpty
    @Valid
    private List<RepayTrialOrder> repayStageOrders;

    @ApiModelProperty("是否是账期制")
    @NotNull
    private Boolean isBill;

    @ApiModelProperty("入账试算计算方式")
    private IncomeTypeEnum incomeTypeEnum;
}
