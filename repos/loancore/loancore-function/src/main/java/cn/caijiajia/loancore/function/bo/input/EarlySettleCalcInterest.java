package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.type.EarlySettleInterestCalcType;
import cn.caijiajia.loancore.function.bo.RepayInterest;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
@Accessors(chain = true)
public class EarlySettleCalcInterest {
  /**
   * 算法
   */
  @NotNull(message = "earlySettleInterestCalcType not null")
  private EarlySettleInterestCalcType earlySettleInterestCalcType;

  /**
   * 结息日
   */
  @NotNull(message = "interestDay not null")
  private LocalDate interestDay;

  /**
   * 还款日期
   */
  @NotNull(message = "repayDay not null")
  private LocalDate repayDay;

  /**
   * 放款日期
   */
  @NotNull(message = "withdrawDay not null")
  private LocalDate withdrawDay;

  /**
   * 订单年化
   */
  @NotNull(message = "annualRate not null")
  private BigDecimal annualRate;

  /**
   * 调整前分期应还
   */
  @NotNull(message = "repayInterests not null")
  private List<RepayInterest> repayInterests;

  /**
   * 本次还款分期列表
   */
  @NotNull(message = "repayTermIds not null")
  private List<Integer> repayTermNos;

}
