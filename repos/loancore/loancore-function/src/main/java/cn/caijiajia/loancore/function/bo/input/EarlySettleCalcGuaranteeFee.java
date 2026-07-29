package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.type.EarlySettleGuaranteeFeeCalcType;
import cn.caijiajia.loancore.function.bo.RepayGuaranteeFee;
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
public class EarlySettleCalcGuaranteeFee {
  /**
   * 算法
   */
  @NotNull(message = "earlySettleGuaranteeFeeCalcType not null")
  private EarlySettleGuaranteeFeeCalcType earlySettleGuaranteeFeeCalcType;

  /**
   * 计息日
   */
  @NotNull(message = "interestDay not null")
  private LocalDate interestDay;

  /**
   * 还款日期
   */
  @NotNull(message = "repayDay not null")
  private LocalDate repayDay;

  /**
   * 订单年化
   */
  @NotNull(message = "annualRate not null")
  private BigDecimal annualRate;

  /**
   * 调整前保费
   */
  @NotNull(message = "repayGuaranteeFees not null")
  private List<RepayGuaranteeFee> repayGuaranteeFees;

  /**
   * 还款的分期
   */
  @NotNull(message = "repayTermNos not null")
  private List<Integer> repayTermNos;

}
