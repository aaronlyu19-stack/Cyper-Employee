package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.constants.loan.PlanStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 渠道放款结果通知
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendLoanedNotifyBO {
    /**
     * 渠道借款流水号
     */
    private String channelLendSerial;
    /**
     * 渠道订单号
     */
    private String channelLoanId;
    /**
     * 内部交易流水号
     */
    private String lendSerial;
    /**
     * 放款状态
     */
    private String loanStatus;
    /**
     * 借款开始日
     */
    private LocalDate dueStartDate;
    /**
     * 借款到期日
     */
    private LocalDate dueEndDate;
    /**
     * 放款时间
     */
    private LocalDateTime lendTime;

    /**
     * 借款总期数
     */
    private Integer totalStage;

    /**
     * 借款金额
     */
    private Integer lendAmount;
    /**
     * 渠道个性化字段
     */
    private Map<String, Object> extInfo;

    /**
     * 渠道
     */
    private String channel;
    /**
     * 用户Uid
     */
    private String uid;
    /**
     * 渠道用户Uid
     */
    private String cuid;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 订单年化利率
     */
    private BigDecimal interestRate;

    /**
     * 渠道放款计划
     */
    private List<StagePlan> stagePlanList;

    /**
     * 渠道放款计划
     */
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
         * 还款日
         */
        private LocalDate repaymentDate;
        /**
         * 结清时间
         */
        private LocalDate paidOutTime;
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
    }
}
