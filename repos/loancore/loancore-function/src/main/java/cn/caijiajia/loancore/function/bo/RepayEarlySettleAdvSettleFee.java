package cn.caijiajia.loancore.function.bo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;

@Setter
@Getter
@Accessors(chain = true)
public class RepayEarlySettleAdvSettleFee {
  /**
   * 期数
   */
  private int termNo;
  /**
   * 每期应还款日
   */
  private LocalDate pmtDueDate;
  /**
   * 应还提前结清手续费
   */
  private BigDecimal preFee;
  /**
   * 未还提前结清手续费
   */
  private Integer unpaidPreFee;
  /**
   * 调整提前结清手续费
   */
  private Integer adjPreFee;
}
