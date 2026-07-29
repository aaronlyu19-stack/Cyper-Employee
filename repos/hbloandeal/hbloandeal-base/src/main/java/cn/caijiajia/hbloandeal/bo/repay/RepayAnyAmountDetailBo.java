package cn.caijiajia.hbloandeal.bo.repay;

import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayAnyAmountDetailBo {

    private Integer principal;
    private Integer fee;
    private Integer lateFee;
    private Integer interest;
    private Integer earlySettleFee;
    private Integer amount;
    private Integer reduceInterestAmount;

    //现金贷提前结清折扣后的手续费
    private Integer discountEarlySettleFee;

    List<RepayTrialResp.PlanRepayTrial> planRepayTrialList;
}
