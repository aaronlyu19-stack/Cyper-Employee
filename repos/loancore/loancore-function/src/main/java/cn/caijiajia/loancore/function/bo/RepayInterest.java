package cn.caijiajia.loancore.function.bo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;

@Setter
@Getter
@Accessors(chain = true)
public class RepayInterest {
  /**
   * 期数
   */
  private Integer termNo;
  /**
   * 每期应还款日
   */
  private LocalDate pmtDueDate;
  /**
   * 应还本金
   */
  private BigDecimal principal;
  /**
   * 未还本金
   */

  private BigDecimal unpaidPrincipal;
  /**
   * 调整本金
   */
  private BigDecimal adjustPrincipal;
  
  /**
   * 应还利息
   */
  private BigDecimal interest;
  
  /**
   * 未还利息
   */
  private BigDecimal unpaidInterest;

  /**
   * 调整利息
   */
  private BigDecimal adjustInterest;

  /**
   * 计提利息
   */
  private BigDecimal acctingInterest;


}
