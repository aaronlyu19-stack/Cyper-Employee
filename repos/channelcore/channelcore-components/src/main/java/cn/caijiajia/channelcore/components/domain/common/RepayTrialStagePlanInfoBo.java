package cn.caijiajia.channelcore.components.domain.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 还款分期信息
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayTrialStagePlanInfoBo {

    /**
     * 期数
     */
    private Integer stageNo;

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 本次还款总金额
     */
    private Integer planRepayAmount;

    /**
     * 本次还款本金
     */
    private Integer repayPrincipal;

    /**
     * 本次还款利息
     */
    private Integer repayInterest;

    /**
     * 应还本金
     */
    private Integer scheduledPrincipal;

    /**
     * 应还利息
     */
    private Integer scheduledInterest;
}
