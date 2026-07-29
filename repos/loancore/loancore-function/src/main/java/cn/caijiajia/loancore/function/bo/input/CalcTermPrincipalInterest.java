package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.type.CalcInterestType;
import cn.caijiajia.loancore.common.type.CycleType;
import cn.caijiajia.loancore.common.type.RepayMethod;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/2 7:00 PM
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CalcTermPrincipalInterest {
  /**
   * 放款日期
   */
  @NotNull(message = "lendingDate not null")
  private LocalDate lendingDate;
  /**
   * 贷款本金
   */
  @NotNull(message = "loanPrincipal not null")
  private BigDecimal loanPrincipal;
  /**
   * 贷款期数
   */
  @Min(value = 1, message = "loanTerm min 1")
  private int loanTerm;
  /**
   * 还款方式
   */
  @NotNull(message = "repayMethod not null")
  private RepayMethod repayMethod;
  /**
   * 年利率
   */
  @NotNull(message = "annualRate not null")
  private BigDecimal annualRate;
  /**
   * 周期类型
   */
  @NotNull(message = "cycleType not null")
  private CycleType cycleType;
  /**
   * 周期间隔
   */
  @Min(value = 1, message = "cycleIntervalValue min 1")
  private int cycleIntervalValue;

  /**
   * 首期是否按日计息
   */
  private boolean firstCalcInterestByDay;
  /**
   * 计息方式
   */
  private CalcInterestType calcInterestType = CalcInterestType.BY_TERM;
  /**
   * 每期实际天数,按日计息时必传
   */
  private Map<Integer,Integer> termDaysMap;
}
