package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

/**
 * 还款规则说明bo
 *
 * @author 陈烨婷
 * @date 2023/9/25 3:33 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayRuleBo {
    /**
     * 还款规则说明
     */
    private String title;

    /**
     * 资方说明
     */
    private String bankNameDesc;

    /**
     * 每日不支持还款时间段:
     */
    private String repayDarkDesc;

    /**
     * 还款规则明细:
     */
    private String repayRuleDetailTips;

    /**
     * 一、按期还款
     */
    private String repayPlanTitle;

    /**
     * 二、提前结清
     */
    private String earlySettleTitle;

    /**
     * 放款日%s日不得还款
     */
    private String repayLimitByRepayPlanDesc;

    /**
     * 放款后%s天内不得提前结清
     */
    private String repayLimitByEarlySettleDesc;

    /**
     * 当0
     */
    private String repayLimitByRepayPlanByZeroDesc;

    /**
     * 当0
     */
    private String repayLimitByEarlySettleByZeroDesc;


    /**
     * 提前结清将收回已享受优惠
     */
    private String earlySettleTips;
}
