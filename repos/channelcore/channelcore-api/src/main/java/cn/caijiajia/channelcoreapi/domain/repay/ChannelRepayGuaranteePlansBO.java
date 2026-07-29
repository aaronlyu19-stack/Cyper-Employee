package cn.caijiajia.channelcoreapi.domain.repay;

import java.time.LocalDate;
import java.util.List;

import cn.caijiajia.channelcoreapi.domain.BaseBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 渠道融担还款分期计划BO
 * 
 * @author shaowei.duan
 * @date 2025-07-11
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ChannelRepayGuaranteePlansBO extends BaseBO{
    /**
     * 中禾信UID
     */
    private String uid ;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 内部订单号
     */
    private List<String> orderNo;
    /**
     * 外部订单号
     */
    private List<String> channelLoanId;
    
    /**
     * 渠道分期计划
     */
    @ApiModelProperty("分期计划")
    private List<LoanPlanInfo> loanPlans;

    @Getter
    @Setter
    @ToString
    @Accessors(chain = true)
    public static class LoanPlanInfo {
        /**
         * 内部订单号
         * 例如：FGO202507071000001
         */
        private String orderNo;
        /**
         * 中禾信uid
         */
        private String uid;
        /**
         * 渠道订单号
         */
        private String channelLoanId;
        /**
         * 渠道流水号
         */
        private String channelLendSerial;
        /**
         * 总分期数
         */
        private Integer totalStage;
        /**
         * 借款金额（分）
         */
        private Integer lendAmount;
        /**
         * 订单状态
         * CREATED（放款中）、LENDING（放款中）、PAY_OFF（已还清）、
         * EXCEED（逾期）、LOAN_DENIED（借款失败）、CANCELLED（借款取消）、
         * WRITE_OFF（核销）、SOLD（出让）
         */
        private String orderStatus;
        /**
         * 逾期天数
         */
        private Integer overDueDays;
        /**
         * 分期计划
         */
        private List<StagePlanInfo> stagePlanList;
    }
    @Getter
    @Setter
    @ToString
    @Accessors(chain = true)
    public static class StagePlanInfo {
        /**
         * 期数
         */
        private Integer stageNo;
        /**
         * 分期状态
         * CREATED（待还款）、PAID（已还）、OVERDUE（逾期）、
         * CANCELLED（取消）、WRITTEN_OFF（核销）、SOLD（出让）
         */
        private String planStatus;
        /**
         * 还款时间
         */
        private LocalDate repaymentDate;
        /**
         * 结清时间（渠道不一定有）
         */
        private LocalDate paidOutTime;
        /**
         * 逾期天数
         */
        private Integer overdueDays;
        /**
         * 应还金额，单位为分
         */
        private Integer amount;
        /**
         * 应还本金，单位为分
         */
        private Integer principal;
        /**
         * 应还利息，单位为分
         */
        private Integer interest;
        /**
         * 应还担保费，单位为分
         */
        private Integer guaranteeFee;
        /**
         * 应还罚息，单位为分
         */
        private Integer pen;
        /**
         * 应还提前结清手续费，单位为分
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
