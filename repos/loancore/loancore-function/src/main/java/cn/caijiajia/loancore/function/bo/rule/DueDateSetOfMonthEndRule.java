package cn.caijiajia.loancore.function.bo.rule;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/7/29 8:34 PM
 */
@Getter
@Setter

public class DueDateSetOfMonthEndRule {

    /**
     * 还款日
     */
    @NotNull(message = "repayDay not null")
    private Integer repayDay;

    /**
     * 放款日
     */
    @NotNull(message = "loanDays not null")
    private List<Integer> loanDays;
}
