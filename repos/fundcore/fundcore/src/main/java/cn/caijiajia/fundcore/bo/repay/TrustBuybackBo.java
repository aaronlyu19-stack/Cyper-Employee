package cn.caijiajia.fundcore.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @desc ：信托回购成分对象
 * @auth ：mickey
 * @date ：2023/2/7
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class TrustBuybackBo {

    /**
     * 实还本金
     */
    private Integer totalActualPrincipal;
    /**
     * 实还利息
     */
    private Integer totalActualInterest;

    /**
     * 实还罚息
     */
    private Integer totalActualPenalty;

    /**
     * 当前实还本金
     */
    private Integer currActualPrincipal;

    /**
     * 当前实还利息
     */
    private Integer currActualInterest;

    /**
     * 当前实还罚息
     */
    private Integer currActualPenalty;


}
