package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

/**
 * @author shehong
 * @date 2019/8/9
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayAmountBo {
    private Integer actualTotalAmount;
    private Integer earlySettleFee;
    private Integer discountEarlySettleFee;
    private Integer checkAmount;
}
