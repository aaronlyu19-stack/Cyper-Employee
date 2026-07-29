package cn.caijiajia.loancore.component.processor.repay.earlysettle.context;

import cn.caijiajia.loancore.common.type.EarlySettleAdvSettleFeeCalcType;
import cn.caijiajia.loancore.common.type.EarlySettleGuaranteeFeeCalcType;
import cn.caijiajia.loancore.common.type.EarlySettleInterestCalcType;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.config.parameter.type.EarlySettleType;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

@Setter
@Getter
@Accessors(chain = true)
public class EarlySettleContext extends FeeFunctionContext {
  /**
   * 订单信息
   */
  private RepayOrderContext repayOrderContext;

  /**
   * 利息计算方式
   */
  public EarlySettleInterestCalcType earlySettleInterestCalcType() {
    return repayOrderContext.getRepayConfig().getEarlySettleParameter().getEarlySettleType().getEarlySettleInterestCalcType();
  }

  /**
   * 保费计算方式
   */
  public EarlySettleGuaranteeFeeCalcType earlySettleGuaranteeFeeCalcType() {
    EarlySettleType earlySettleType = repayOrderContext.getRepayConfig().getEarlySettleParameter().getEarlySettleType();
    if (earlySettleType == EarlySettleType.FULL) {
      return EarlySettleGuaranteeFeeCalcType.FULL;
    }
    return EarlySettleGuaranteeFeeCalcType.instance(repayOrderContext.getLendConfig().getGuaranteeFeeCalcMethod());
  }

  /**
   * 提前结清手续费计算方式
   */
  public EarlySettleAdvSettleFeeCalcType earlySettleAdvSettleFeeCalcType() {
    return repayOrderContext.getRepayConfig().getEarlySettleParameter().getEarlySettleType().getEarlySettleAdvSettleFeeCalcType();
  }

  /**
   * 变更后的分期
   */
  private List<TermWihBigDecimalBO> termWihBigDecimalBOS;

}
