package cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto;

import cn.caijiajia.feecalculator.common.constant.CalculatorVersionEnum;
import cn.caijiajia.feecalculator.common.constant.LoanCalcType;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author limingliang
 */
@Data
public class StageOrderBfAdaptInfo {

    @NotNull(message = "feeRate 不能为空")
    private BigDecimal feeRate;

    /**
     * 订单实际年化费率
     */
    @NotNull(message = "annualFeeRate 不能为空")
    private BigDecimal annualFeeRate;

    /**
     * 借款时的用户年化费率
     * 值为 null 时和说明,和订单实际年化费率相等
     *
     * @see #annualFeeRate
     */
    @NotNull(message = "originAnnualFeeRate 不能为空")
    private BigDecimal originAnnualFeeRate;

    @NotNull(message = "stagePlanFeeSum 不能为空")
    private Integer stagePlanFeeSum;

    @NotNull(message = "firstPlanAmount 不能为空")
    private Integer firstPlanAmount;

    @NotNull(message = "firstPlanRepaymentDate 不能为空")
    private Date firstPlanRepaymentDate;

    private Date firstInterestDate;

    private Date lastPlanRepaymentDate;
    /**
     * 名义年化
     */
    private BigDecimal interestAprRate;
    /**
     * 试算版本
     */
    private CalculatorVersionEnum calculatorVersion;

    /**
     * 费用挡板类型
     */
    private LoanCalcType costBaffleTypeFromSettleConfigs;

    /**
     * 资金成本IRR
     */
    private BigDecimal capitalIRR;
}
