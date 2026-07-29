package cn.caijiajia.channelcore.difference.hello.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloRepayPlanPush extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563518L;

    /**
     * 期次
     **/
    private Integer period;

    /**
     * 实还金额单位:分
     **/
    private Integer amount;

    /**
     * 实还本金单位:分
     **/
    private Integer principal;

    /**
     * 实还利息单位:分
     **/
    private Integer interest;

    /**
     * 实还费用单位:分
     **/
    private Integer fee;

    /**
     * 实还罚息单位:分
     **/
    private Integer overdue;

    /**
     * 实还滞纳金单位:分
     **/
    private Integer lateFee;

    /**
     * 还清时间
     **/
    private String repayTime;

    public HelloRepayPlanPush convertFrom(OrderPlanResp planResponse) {
        this.period = planResponse.getStageNo();
        this.amount = planResponse.getAmount();
        this.principal = planResponse.getPrincipal();
        this.interest = planResponse.getFee();
        this.fee = planResponse.getWarrantyFee();
        this.overdue = planResponse.getInterest();
        this.lateFee = planResponse.getLateFee();
        this.repayTime = DateUtil.convert2Str(planResponse.getRepaidAt(), DateUtil.STANDARD_DATE_TIME_FORMAT);
        return this;
    }

}
