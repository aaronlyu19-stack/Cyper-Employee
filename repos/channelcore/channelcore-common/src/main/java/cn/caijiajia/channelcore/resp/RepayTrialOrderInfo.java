package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 还款试算订单信息
 * @author gengzhuozhuo
 */
@ApiModel("还款订单")
@Getter
@Setter
public class RepayTrialOrderInfo {

    @ApiModelProperty("小贷订单号")
    private String orderNo;

    @ApiModelProperty("本次还款总金额")
    private Integer repayAmount;

    @ApiModelProperty("本次还款本金")
    private Integer repayPrinciple;

    @ApiModelProperty("本次还款利息")
    private Integer repayInterest;

    @ApiModelProperty("还款分期")
    private List<RepayTrialStagePlanInfo> repayTrialStagePlanInfoList;

    @ApiModelProperty("子订单试算明细")
    private List<RepayOrderSub> repayOrderSub;
}
