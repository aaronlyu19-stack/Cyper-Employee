package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 融担渠道待还查询网关返回结果
 *
 * @author liuchenglong
 * @date 2025-10-10 14:27
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeUnpaidQueryGwResult extends BaseChannelGwResult {

    /**
     * 渠道订单号
     */
    private String channelLoanId;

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
