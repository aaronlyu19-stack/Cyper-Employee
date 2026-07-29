package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 融担待还查询结果 业务对象
 *
 * @author liuchenglong
 * @date 2025-10-10 13:59
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeUnpaidQueryResultBO extends BaseBO {
    /**
     * 渠道
     */
    private String channel;
    /**
     * 内部订单号
     */
    private String orderNo;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 中禾信uid
     */
    private String uid;

    /**
     * 逾期天数
     */
    private Integer overdueDays;

    /**
     * 逾期待还本金
     */
    private Integer overdueUnpaidPrincipal;

    /**
     * 逾期待还利息
     */
    private Integer overdueUnpaidInterest;

    /**
     * 逾期待还罚息
     */
    private Integer overdueUnpaidPenalty;

    /**
     * 预期待还总金额
     */
    private Integer overdueUnpaidAmount;

    /**
     * 当期待还本金
     */
    private Integer currentPeriodUnpaidPrincipal;

    /**
     * 当期待还利息
     */
    private Integer currentPeriodUnpaidInterest;

    /**
     * 当期待还总金额
     */
    private Integer currentPeriodUnpaidAmount;

    /**
     * 最小还款金额：分期（逾期+当期）待还⾦额 ，单位：分
     */
    private Integer minRepayAmount;

    /**
     * 所有待还金额：分期（逾期+当期+未来期）待还金额，单位：分
     */
    private Integer totalUnpaidAmount;
}
