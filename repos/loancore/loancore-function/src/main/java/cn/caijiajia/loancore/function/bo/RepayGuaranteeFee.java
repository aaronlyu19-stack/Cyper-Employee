package cn.caijiajia.loancore.function.bo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Setter
@Getter
@Accessors(chain = true)
public class RepayGuaranteeFee extends RepayInterest{
  /**
   * 应还担保费
   */
  private BigDecimal guaranteeFee;
  /**
   * 未还担保费
   */
  private BigDecimal unpaidGuaranteeFee;
  /**
   * 调整担保费
   */
  private BigDecimal adjustGuaranteeFee;
}
