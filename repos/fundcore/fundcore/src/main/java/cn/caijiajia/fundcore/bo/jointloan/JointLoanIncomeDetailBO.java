package cn.caijiajia.fundcore.bo.jointloan;


import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 联合贷款入账明细BO
 *
 * @author huchen
 * @date 2025/07/29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JointLoanIncomeDetailBO implements IBaseResult {

    /**
     * 结果
     */
    private StatusEnum status;
    /**
     * 结果码
     */
    private String retCode;
    /**
     * 错误信息
     */
    private String retMsg;
    /**
     * 联合贷主订单号
     */
    private String orderNo;
    /**
     * 联合贷本次还款总金额
     */
    private Integer repayTotalAmount;
    /**
     * 联合贷本次还款总本金
     */
    private Integer repayPrincipal;
    /**
     * 联合贷本次还款总利息
     */
    private Integer repayInterest;
    /**
     * 联合贷本次还款总保费
     */
    private Integer repayGuaranteeFee;
    /**
     * 联合贷本次还款总罚息
     */
    private Integer repayPen;
    /**
     * 联合贷子借据入账明细
     */
    private List<SubLoanIncomeDetailBO> subLoanIncomeDetails;

}
