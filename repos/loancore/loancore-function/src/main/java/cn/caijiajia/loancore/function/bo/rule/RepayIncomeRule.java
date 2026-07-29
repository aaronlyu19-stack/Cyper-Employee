package cn.caijiajia.loancore.function.bo.rule;

import cn.caijiajia.loancore.common.type.RepayIncomeType;
import lombok.*;

import java.util.List;

/**
 * desc: 还款入账规则
 *
 * @author 1+7
 * @date 2024/9/24 8:03 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayIncomeRule {

    /**
     * 入账方向
     */
    private RepayIncomeType repayIncomeType;

    /**
     * 成分入账顺序
     */
    private List<RepayIncomeComponentOrder> incomeComponentOrders;
}
