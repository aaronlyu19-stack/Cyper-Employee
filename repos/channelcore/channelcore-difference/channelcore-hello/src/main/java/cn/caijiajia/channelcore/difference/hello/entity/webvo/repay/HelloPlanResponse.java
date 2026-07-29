package cn.caijiajia.channelcore.difference.hello.entity.webvo.repay;

import java.util.Date;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloPlanResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563520L;

    /**
     * 期次
     **/
    private Integer period;

    /**
     * 应还金额单位:分
     **/
    private Integer preAmt;

    /**
     * 应还本金单位:分
     **/
    private Integer prePrincipal;

    /**
     * 应还利息单位:分
     **/
    private Integer preInterest;

    /**
     * 应还费用单位:分
     **/
    private Integer preFee;

    /**
     * 应还罚息单位:分
     **/
    private Integer preOverdue;

    /**
     * 应还滞纳金单位:分
     **/
    private Integer preLateFee;

    /**
     * 还款日
     **/
    private String repayDate;

    /**
     * 剩余应还金额单位:分
     **/
    private Integer leftAmt;

    /**
     * 剩余应还本金单位:分
     **/
    private Integer leftPrincipal;

    /**
     * 剩余应还利息单位:分
     **/
    private Integer leftInterest;

    /**
     * 剩余应还费用单位:分
     **/
    private Integer leftFee;

    /**
     * 剩余应还罚息单位:分
     **/
    private Integer leftOverdue;

    /**
     * 剩余应还滞纳金单位:分
     **/
    private Integer leftLateFee;

    /**
     * 还款计划状态1:待还款2:已还清
     **/
    private Integer repayPlanStatus;

    /**
     * 还清时间
     **/
    private String payOffTime;

    public HelloPlanResponse convertFrom(RepayPlanResponse.PlanResponse planResponse) {
        this.period = planResponse.getPeriodNo();
        this.preAmt = planResponse.getAmount();
        this.prePrincipal = planResponse.getPrincipal();
        this.preInterest = planResponse.getFee();
        this.preFee = planResponse.getWarrantyFee();
        this.preOverdue = planResponse.getInterest();
        this.preLateFee = planResponse.getLateFee();
        this.repayDate = DateUtil.convert2Str(new Date(planResponse.getDueTime()), DateUtil.STANDARD_DATE_FORMAT);
        this.leftAmt = planResponse.getAmount() - planResponse.getActAmount();
        this.leftPrincipal = planResponse.getPrincipal() - planResponse.getActPrincipal();
        this.leftInterest = planResponse.getFee() - planResponse.getActFee();
        this.leftFee = planResponse.getWarrantyFee() - planResponse.getActWarrantyFee();
        this.leftOverdue = planResponse.getInterest() - planResponse.getActInterest();
        this.leftLateFee = planResponse.getLateFee() - planResponse.getActLateFee();
        this.repayPlanStatus = planResponse.getBillStatus() == 2 ? 2 : 1;
        if(planResponse.getPayOffTime()!=null){
            this.payOffTime = DateUtil.convert2Str(new Date(planResponse.getPayOffTime()), DateUtil.STANDARD_DATE_TIME_FORMAT);
        }
        return this;
    }

}
