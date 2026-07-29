package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.constants.loan.PlanStatus;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class RepayQuerGuaranteePlansGwResponse extends BaseChannelGwResult {

    /**
     * 融担查询渠道分期计划
     */
    private List<LoanInfo> loanList;

    @Getter
    @Setter
    @ToString
    public static class LoanInfo{
        /**
         * 渠道订单号，用于唯一标识该笔贷款订单。
         */
        private String channelLoanId;
        /**
         * 渠道借款流水号
         */
        private String channelLendSerial;
        /**
         * 总分期数，即该笔贷款需要分多少期进行偿还。
         */
        private Integer totalStage;
        /**
         * 订单贷款开始日
         */
        private LocalDate orderStartDate;
        /**
         * 订单贷款到期日
         */
        private LocalDate orderEndDate;
        /**
         * 借款金额
         */
        private Integer lendAmount;
        /**
         * 订单状态，描述该笔贷款当前所处的状态。
         */
        private OrderStatus orderStatus;
        /**
         * 逾期天数，记录该笔贷款当前逾期的天数。
         */
        private Integer overDueDays;
        /**
         * 结清时间，记录该笔贷款完成结清操作的具体时间。
         */
        private LocalDate paidOutDate;
        /**
         * 订单年化利率，该笔贷款的年化利息率。
         */
        private BigDecimal interestRate;
        /**
         * 借款本金，该笔贷款的初始借款金额。
         */
        private Integer loanPrincipal;
        /**
         * 还款分期列表，包含了该笔贷款每一期的还款计划信息。
         */
        private List<StagePlan> stagePlanList;
    }

    @Getter
    @Setter
    @ToString
    public static class StagePlan{
        /**
         * 期数
         */
        private Integer stageNo;
        /**
         * 分期状态
         */
        private PlanStatus planStatus;
        /**
         * 逾期状态
         */
        private String exceedStatus;
        /**
         * 还款日
         */
        private LocalDate repaymentDate;
        /**
         * 结清时间
         */
        private LocalDate paidOutTime;
        /**
         * 逾期天数
         */
        private Integer overdueDays;
        /**
         * 总应还金额，单位为分
         */
        private Integer amount;
        /**
         * 总应还本金，单位为分
         */
        private Integer principal;
        /**
         * 总应还利息，单位为分
         */
        private Integer interest;
        /**
         * 总应还担保费，单位为分
         */
        private Integer guaranteeFee;
        /**
         * 总应还罚息，单位为分
         */
        private Integer pen;
        /**
         * 总应还提前结清手续费，单位为分
         */
        private Integer preFee;
        /**
         * 已还总金额，单位为分
         */
        private Integer paidAmount;
        /**
         * 已还本金，单位为分
         */
        private Integer paidPrincipal;
        /**
         * 已还利息，单位为分
         */
        private Integer paidInterest;
        /**
         * 已还担保费，单位为分
         */
        private Integer paidGuaranteeFee;
        /**
         * 已还罚息，单位为分
         */
        private Integer paidPen;
        /**
         * 已还提前结清手续费，单位为分
         */
        private Integer paidPreFee;
        /**
         * 未还总金额，单位为分
         */
        private Integer unpaidAmount;
        /**
         * 未还本金，单位为分
         */
        private Integer unpaidPrincipal;
        /**
         * 未还利息，单位为分
         */
        private Integer unpaidInterest;
        /**
         * 未还担保费，单位为分
         */
        private Integer unpaidGuaranteeFee;
        /**
         * 未还罚息，单位为分
         */
        private Integer unpaidPen;
        /**
         * 未还提前结清手续费，单位为分
         */
        private Integer unpaidPreFee;
        /**
         * 贷款开始日
         */
        private LocalDate orderStartDate;
        /**
         * 贷款到期日
         */
        private LocalDate orderEndDate;
    }
}
