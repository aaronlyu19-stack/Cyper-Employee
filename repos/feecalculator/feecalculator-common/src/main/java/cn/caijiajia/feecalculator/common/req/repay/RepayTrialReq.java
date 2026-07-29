package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.feecalculator.common.bo.Coupon;
import cn.caijiajia.feecalculator.common.constant.RepayTrialTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


/**
 * @author lujie
 * @desc:还款试算请求参数
 * @date 2019-07-08 16:59:52
 */


@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@ApiModel("还款试算请求参数")
public class RepayTrialReq {

    @ApiModelProperty("还款总金额")
    private Integer repayAmount;

    @ApiModelProperty("还款金额成分列表")
    private List<ComponentsEnum> repayComponents;

    @ApiModelProperty("优惠券信息")
    private Coupon coupon;

    @ApiModelProperty("还款订单列表-订单制还款使用")
    private List<RepayStageOrder> repayStageOrders;

    @ApiModelProperty("还款账单列表-账单制还款使用")
    private List<RepayBill> repayBills;

    @ApiModelProperty("还款方式-订单制/账单制")
    private RepayTrialTypeEnum repayTrialType;

    @Builder(builderClassName = "ByOrderBuilder", builderMethodName = "byOrderBuilder")
    public RepayTrialReq(Integer repayAmount, List<ComponentsEnum> repayComponents, Coupon coupon, List<RepayStageOrder> repayStageOrders, RepayTrialTypeEnum repayTrialType) {
        this.repayAmount = repayAmount;
        this.repayComponents = repayComponents;
        this.coupon = coupon;
        this.repayStageOrders = repayStageOrders;
        this.repayTrialType = repayTrialType;
    }

    @Builder(builderClassName = "ByBillBuilder", builderMethodName = "byBillBuilder")
    public RepayTrialReq(List<RepayBill> repayBills, Integer repayAmount, List<ComponentsEnum> repayComponents, Coupon coupon, RepayTrialTypeEnum repayTrialType) {
        this.repayAmount = repayAmount;
        this.repayComponents = repayComponents;
        this.coupon = coupon;
        this.repayBills = repayBills;
        this.repayTrialType = repayTrialType;
    }

}
