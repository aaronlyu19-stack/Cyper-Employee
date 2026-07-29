package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.type.EarlySettleAdvSettleFeeCalcType;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
@Accessors(chain = true)
public class EarlySettleCalcAdvSettleFee {
  /**
   * 算法
   */
  @NotNull(message = "earlySettleAdvSettleFeeCalcType not null")
  private EarlySettleAdvSettleFeeCalcType earlySettleAdvSettleFeeCalcType;

  /**
   * 还款日期
   */
  @NotNull(message = "repayDay not null")
  private LocalDate repayDay;

  /**
   * 挡板分期计划
   */
  private List<TermPrincipalInterest> bafflePrincipleInterest;
}
