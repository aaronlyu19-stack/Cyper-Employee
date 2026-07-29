package cn.caijiajia.fundcore.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款减免信息
 *
 * @author liuchenglong
 * @date 2023/08/02/13:55
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayDerateInfo {

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 期数
     */
    private Integer stageNo;

    /**
     * 原始本金
     */
    private Integer originalPrincipal;

    /**
     * 原始利息
     */
    private Integer originalInterest;

    /**
     * 当前还款的本金
     */
    private Integer currentRepayPrincipal;

    /**
     * 当前还款的利息
     */
    private Integer currentRepayInterest;

    /**
     * 本次减免的本金
     */
    private Integer reducedPrincipal;

    /**
     * 本次减免的利息
     */
    private Integer reducedInterest;

}
