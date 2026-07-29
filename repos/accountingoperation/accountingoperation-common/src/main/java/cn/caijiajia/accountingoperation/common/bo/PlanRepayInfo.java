package cn.caijiajia.accountingoperation.common.bo;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class PlanRepayInfo {

    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 分期号
     */
    private String planNo;

    /**
     * 分期数
     */
    private Integer planNum;

    /**
     * 在该下挂帐记录下的还款金额
     */
    private int repayAmount;
}
