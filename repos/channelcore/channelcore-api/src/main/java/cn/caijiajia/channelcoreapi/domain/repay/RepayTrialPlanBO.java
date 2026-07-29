package cn.caijiajia.channelcoreapi.domain.repay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 还款试算结果分期对象
 *
 * @author: wuqingwu
 * @create: 2025/02/11 20:21
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayTrialPlanBO {

    /**
     * 分期号
     */
    private String stagePlanNo;
    /**
     * 期数，标识当前还款所属的期次。
     */
    private Integer stageNo;
    /**
     * 本次还款总金额
     */
    private Integer repayAmount;
    /**
     * 本次还款本金
     */
    private Integer repayPrincipal;
    /**
     * 本次还款利息
     */
    private Integer repayInterest;
    /**
     * 本次还款担保费
     */
    private Integer repayGuaranteeFee;
    /**
     * 本次还款罚息
     */
    private Integer repayPen;
    /**
     * 本次还款提前结清手续费
     */
    private Integer repayPreFee;
    /**
     * 本次还款滞纳金
     */
    private Integer repayLateFee;
}
