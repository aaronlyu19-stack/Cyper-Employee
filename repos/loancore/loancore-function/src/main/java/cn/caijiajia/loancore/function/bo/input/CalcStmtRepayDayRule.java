package cn.caijiajia.loancore.function.bo.input;


import cn.caijiajia.loancore.function.bo.StmtRepayDay;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Setter
@Getter
public class CalcStmtRepayDayRule {
    /**
     * 贷款日期
     */
    @NotNull(message = "lendDate not null")
    private LocalDate lendDate;
    /**
     * 根据账单日调整
     */
    @NotNull(message = "stmtRepayDayRule not null")
    @Valid
    private StmtRepayDay stmtRepayDayRule;
}
