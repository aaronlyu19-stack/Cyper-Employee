package cn.caijiajia.loancore.function.bo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class LoanRate {
  /**
   * 年利率
   */
  private BigDecimal annualRate;

  /**
   * 月利率
   */
  private BigDecimal monthRate;
  /**
   * 日利率
   */
  private BigDecimal dayRate;
  /**
   * 期利率
   */
  private BigDecimal termRate;
}
