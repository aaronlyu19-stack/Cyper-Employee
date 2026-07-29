package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 查询权益订单信息
 *
 * @author shaowei.duan
 * @date 2025-07-30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XykdLendQuery2Data implements Serializable{
    private static final long serialVersionUID = 1062962437357237925L;

    /**
     * 权益包名称
     */
    private String benefitName;
    /**
     * 权益包总价格
     */
    private Long benefitPrice;
    /**
     * 权益包分期支付总期数
     */
    @Builder.Default
    private Integer benefitInstalmentPeriod = 1;
    /**
     * 权益订单状态
     * UN_EFFECTIVE 待激活：已创建权益订单，待放款成功后激活
     * CANCEL  已取消：已创建权益订单，且放款失败
     * EFFECTIVE 权益生效中：已创建权益订单，且放款成功，且未过权益有效期
     * EXPIRED 已过期：已过权益有效期
     * REFUNDING 退款中：权益退款中
     * REFUND_ALL  已全额退款：权益已退款
     * REFUND_PART  已部分退款：权益部分退款
     */
    private String benefitStatus;
    /**
     * 开通时间
     */
    private Long effectTime;
    /**
     * 到期时间
     */
    private Long expireTime;
    /**
     * 创建时间
     */
    private Long createTime;
    /**
     * 权益账单信息
     */
    private BenefitBill benefitBill;

    /**
     * 权益账单信息
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BenefitBill {
        /**
         * 当期应还账单是第几期
         */
        @Builder.Default
        private Integer currentTermNo = 1;
        /**
         * 当前剩余应还账单金额
         */
        private Long toRepayAmount;
        /**
         * 权益账单全部结清时间
         */
        private Long payoffTime;
        /**
         * 账单支付类型
         *
         * api:走api支付；h5:走合作方h5页面支付；no_pay:账单不展示支付入口
         */
        @Builder.Default
        private String billPayType = "no_pay";
        /**
         * 行权页面链接
         */
        private String benefitUsePage;
        /**
         * 还款计划
         */
        private List<RepayPlanInfo> repayPlanInfoList;
    }

    /**
     * 分期计划
     *
     * @author shaowei.duan
     * @date 2025-07-29
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlanInfo {
        /**
         * 期数
         */
        @Builder.Default
        private Integer termNo = 1;
        /**
         * 状态
         * NO_BILL(待出账：当期账单还未到出账单日)
         * WAIT_PAY(待支付: 当期应还账单已出账单，未到权益最后支付日期)
         * PAYING(支付中：当期账单支付处理中)
         * OVERDUE(已逾期：已超当期账单最后支付日期)
         * PAYOFF(已支付：当期账单已支付完成)
         */
        private String termStatus;
        /**
         * 计划应还金额
         */
        private String planPayAmount;
        /**
         * 计划应还日期
         * yyyy-MM-dd
         */
        private String planPayDate;
        /**
         *计划应还最后支付日期
         * yyyy-MM-dd
         */
        private String planPayLastDate;
        /**
         * 实际已还金额
         */
        private Long paidAmount;
        /**
         * 实际支付成功时间
         */
        private Long paidTime;
        /**
         * 退款金额
         */
        private Long refundAmount;
        /**
         * 退款时间
         */
        private Long refundTime;
        /**
         * 逾期天数
         */
        private Integer exceedDays;
    }
}