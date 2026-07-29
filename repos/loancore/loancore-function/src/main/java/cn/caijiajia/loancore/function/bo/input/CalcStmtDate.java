package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.function.bo.rule.StmtAccountDayRule;
import cn.caijiajia.loancore.function.bo.rule.StmtRepayDayRule;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/4 10:55 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CalcStmtDate {
    /**
     * 开户日期
     */
    @NotNull(message = "openAccountDate not null")
    private LocalDate openAccountDate;

    /**
     * 还款日规则
     */
    private StmtRepayDayRule stmtRepayDayRule;

    /**
     * 出账日规则
     */
    @NotNull(message = "stmtAccountDayRule not null")
    private StmtAccountDayRule stmtAccountDayRule;


}
