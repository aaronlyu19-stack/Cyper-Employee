package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeRule;
import lombok.*;

import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/24 1:43 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayIncomeBO {

    /**
     * 订单号
     */
    private String billNo;

    /**
     * 还款计划
     */
    private List<TermBO> termBOS;

    /**
     * 还款入账规则
     */
    private RepayIncomeRule repayIncomeRule;

    /**
     * 还款待入账金额
     */
    private int leftRepayAmount;

}
