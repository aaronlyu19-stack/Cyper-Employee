package cn.caijiajia.feecalculator.common.v2.req.repay;

import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import cn.caijiajia.feecalculator.common.v2.bo.DiscountCoupon;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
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
public class IncomeTrialReqV2 {

    @ApiModelProperty("uid")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    @ApiModelProperty("试算场景（动态视图）")
    private String flowScene;

    @ApiModelProperty("还款流水号")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String repaySerial;

    @ApiModelProperty("还款日期")
    @NotNull(message = "还款日期不能为空")
    private Date repayDate;

    @ApiModelProperty("优惠券信息")
    private DiscountCoupon coupon;

    @ApiModelProperty("还款入账明细")
    @NotEmpty(message = "还款入账明细不能为空")
    @Valid
    private List<IncomeTrialByDeduct> incomeTrialByDeducts;

    @ApiModelProperty("还款订单列表-订单制还款使用")
    @NotEmpty(message = "订单信息不能为空")
    @Valid
    private List<RepayTrialOrderV2> repayStageOrders;

    @ApiModelProperty("是否是账期制")
    @NotNull(message = "是否是账期制不能为空")
    private Boolean isBill;

    @ApiModelProperty("入账试算计算方式")
    private IncomeTypeEnum incomeTypeEnum;
}
