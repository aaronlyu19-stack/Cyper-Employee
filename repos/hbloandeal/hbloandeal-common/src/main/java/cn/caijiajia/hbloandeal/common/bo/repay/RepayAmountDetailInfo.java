package cn.caijiajia.hbloandeal.common.bo.repay;

import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayAmountDetailInfo {

    /** 息费 */
    private Integer fee;

    /** 本金 */
    private Integer principal;

    /** 滞纳金 */
    private Integer interest;

    /** 提前结清手续费 */
    private Integer earlySettleFee;

    /** 实际还款总金额 */
    private Integer amount;

    /** 减免金额 */
    private Integer reduceInterestAmount;

    /** 罚息 */
    private Integer lateFee;

    /** 担保费 */
    private Integer warrantyFee;

    /** 优惠券失效金额 */
    private Integer couponLoseAmount;

    //现金贷提前结清折扣后的手续费
    private Integer discountEarlySettleFee;

    private boolean seamless = false;

    private boolean repayAny = false;

    /** 应还款总金额 */
    private Integer totalAmount;

    private boolean earlySettle = false;

    List<RepayTrialResp.PlanRepayTrial> planRepayTrialList;
}
