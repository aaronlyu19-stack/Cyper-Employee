package cn.caijiajia.loancore.function.bo.rule;

import cn.caijiajia.loancore.common.type.StmtRepayDayType;
import lombok.*;

import javax.validation.constraints.NotNull;

/**
 * desc: 账单日规则
 *
 * @author 1+7
 * @date 2024/9/4 1:46 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StmtAccountDayRule {

    /**
     * 账单日选项.
     */
    @NotNull(message = "stmtRepayDayType not null")
    private StmtRepayDayType stmtRepayDayType;
    /**
     * 账单日推算天数.
     */
    @NotNull(message = "minusDays not null")
    private int minusDays;
}
