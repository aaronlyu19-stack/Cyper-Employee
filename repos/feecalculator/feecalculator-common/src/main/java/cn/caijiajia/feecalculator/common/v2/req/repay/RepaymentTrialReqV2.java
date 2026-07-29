package cn.caijiajia.feecalculator.common.v2.req.repay;

import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import cn.caijiajia.feecalculator.common.v2.bo.DiscountCoupon;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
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
public class RepaymentTrialReqV2 {

    @ApiModelProperty("还款流水号")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String bizSerialNo;

    @ApiModelProperty("uid")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    @ApiModelProperty("试算场景（动态视图）")
    private String flowScene;

    @ApiModelProperty("还款订单列表-订单制还款使用")
    @NotEmpty
    private List<RepayTrialOrderV2> repayTrialOrders;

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

    @ApiModelProperty("还款试算计算方式")
    private IncomeTypeEnum incomeTypeEnum;

}
