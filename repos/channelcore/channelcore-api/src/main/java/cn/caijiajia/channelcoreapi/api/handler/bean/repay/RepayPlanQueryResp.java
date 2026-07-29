package cn.caijiajia.channelcoreapi.api.handler.bean.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.constants.loan.PlanStatus;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 借据查询返回
 *
 * @author: wuqingwu
 * @create: 2025/02/11 20:33
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepayPlanQueryResp extends BaseResp {
    private static final long serialVersionUID = 7831256381937792471L;

    /**
     * 订单列表
     */
    private List<LoanInfo> loanList;

    /**
     * 还款查询结果（当请求参数传入channelRepaySerial时，返回该结果）
     */
    private RepayQueryResp repayQueryResp;

    @Getter
    @Setter
    @ToString
    public static class LoanInfo {

        /**
         * 权益信息
         */
        private EquityOrderInfoBO equityOrderInfo;
        /**
         * 渠道权益订单号
         */
        private String equityOrderNo;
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
         * 借款金额
         */
        private String lendAmount;
        /**
         * 订单状态，描述该笔贷款当前所处的状态。
         */
        private OrderStatus orderStatus;
        /**
         * 是否可以提前结清，若为 true 表示该订单允许提前结清，否则不允许。
         */
        private boolean canPrepay;
        /**
         * 是否可以提前还当期，若为 true 表示该订单允许提前结清，否则不允许。
         */
        private boolean canAdvanceRepay;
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
         * 订单年化利率 例如：23.99
         */
        private BigDecimal annualFeeRate;
        /**
         * 借款时的用户年化费率
         * 值为 null 时和说明,和订单实际年化费率相等
         * 例如：23.99
         *
         * @see #annualFeeRate
         */
        private BigDecimal originAnnualFeeRate;
        /**
         * 借款本金，该笔贷款的初始借款金额。
         */
        private Integer loanPrincipal;
        /**
         * 还款分期列表，包含了该笔贷款每一期的还款计划信息。
         */
        private List<StagePlan> stagePlanList;
        /**
         * 创建时间
         */
        private LocalDateTime createdAt;
        /**
         * 起息日
         */
        private LocalDate firstInterestDate;
        /**
         * 起息日时间戳
         */
        private Long firstInterestDateStamp;
    }

    @Getter
    @Setter
    @ToString
    public static class StagePlan {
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
        private Long repaymentDate;
        /**
         * 结清时间
         */
        private Long paidOutTime;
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
         * 优惠总金额，单位为分
         */
        private Integer couponAmount;
        /**
         * 优惠本金，单位为分
         */
        private Integer couponPrincipal;
        /**
         * 优惠利息，单位为分
         */
        private Integer couponInterest;
        /**
         * 优惠担保费，单位为分
         */
        private Integer couponGuaranteeFee;
        /**
         * 调整总金额，单位为分
         */
        private Integer adjustAmount;
        /**
         * 调整本金，单位为分
         */
        private Integer adjustPrincipal;
        /**
         * 调整利息，单位为分
         */
        private Integer adjustInterest;
        /**
         * 调整担保费，单位为分
         */
        private Integer adjustGuaranteeFee;
        /**
         * 调整罚息，单位为分
         */
        private Integer adjustPen;
        /**
         * 调整提前结清手续费，单位为分
         */
        private Integer adjustPreFee;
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
         * 扣款类型
         */
        private String deductType;
    }
}
