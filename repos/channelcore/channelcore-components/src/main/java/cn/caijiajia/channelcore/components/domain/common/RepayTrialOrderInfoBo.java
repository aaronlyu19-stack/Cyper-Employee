package cn.caijiajia.channelcore.components.domain.common;

import cn.caijiajia.channelcore.resp.RepayOrderSub;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 还款试算订单信息
 * @author gengzhuozhuo
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayTrialOrderInfoBo {

    /**
     * 小贷订单号
     */
    private String orderNo;

    /**
     * 本次还款总金额
     */
    private Integer orderRepayAmount;

    /**
     * 本次还款本金
     */
    private Integer repayPrincipal;

    /**
     * 本次还款利息
     */
    private Integer repayInterest;

    /**
     * 还款分期信息
     */
    private List<RepayTrialStagePlanInfoBo> repayTrialStagePlanInfoBoList;


    /**
     * 子订单试算明细
     */
    private List<RepayOrderSub> repayOrderSub;
}
