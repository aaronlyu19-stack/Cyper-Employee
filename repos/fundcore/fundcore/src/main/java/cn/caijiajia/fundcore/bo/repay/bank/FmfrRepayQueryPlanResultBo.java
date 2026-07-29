package cn.caijiajia.fundcore.bo.repay.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @desc ：富民还款查询结果
 * @auth ：mickey
 * @date ：2022/12/27
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FmfrRepayQueryPlanResultBo {

    private Integer termNo;

    /**
     * 本金
     */
    private String principalAmount;

    /**
     * 利息
     */
    private String interestAmount;

    /**
     * 罚息
     */
    private String penaltyIntAmount;

    /**
     * 总额
     */
    private String totalAmount;
}
