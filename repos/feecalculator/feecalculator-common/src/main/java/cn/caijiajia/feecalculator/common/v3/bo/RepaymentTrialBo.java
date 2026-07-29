package cn.caijiajia.feecalculator.common.v3.bo;

import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-11-20 15:02
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("还款试算请求参数")
public class RepaymentTrialBo {

    @ApiModelProperty("还款日期")
    @NotNull
    private Date repayDate;

    @ApiModelProperty("试算类型，byAmount：根据传入的还款金额计算，byPlan:根据分期计划试算，上游不用关心还款金额")
    @NotNull
    private TrialTypeEnum trialType;

    @ApiModelProperty("试算单明细,仅入账试算时传入")
    private List<TrialDeductBo> trialDeducts;

    @ApiModelProperty("还款金额,byAmount必传")
    private Integer repayAmount;

    @ApiModelProperty("溢缴款金额")
    private OverPay overPay;

    @ApiModelProperty("优惠券信息")
    private List<RepayCoupon> coupons;

    @ApiModelProperty("订单信息")
    @NotEmpty(message = "订单信息不能为空")
    @Valid
    private List<OrderBo> orderList;

    /**
     * 对象为OrderConfigsBo
     * @see cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo
     */
    @ApiModelProperty("订单还款相关配置，入账试算时需传入，未传入时内部查询")
    private JSONObject repayTrialConfigsMap;



}
