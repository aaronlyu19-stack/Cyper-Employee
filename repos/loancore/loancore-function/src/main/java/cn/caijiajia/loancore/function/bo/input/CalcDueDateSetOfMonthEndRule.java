package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.function.bo.rule.DueDateSetOfMonthEndRule;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;


@Setter
@Getter
public class CalcDueDateSetOfMonthEndRule {
  /**
   * 借款日期。
   */
  @NotNull(message = "lendingDate not null")
  private LocalDate lendingDate;
  /**
   * 默认首期还款日。
   */
  @NotNull(message = "defaultFirstTermDueDate not null")
  private LocalDate defaultFirstTermDueDate;
  /**
   * 根据月末调整
   */
  @NotNull(message = "dueDateSetOfMonthEndRule not null")
  @Valid
  private DueDateSetOfMonthEndRule dueDateSetOfMonthEndRule;

}
