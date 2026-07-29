package cn.caijiajia.feecalculator.service.adjust.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class AdjustOrderContext {
  //计划调整金额
  private Integer amount;
  //剩余调整金额
  private Integer leftAmount;
  //实际可以调整金额
  private Integer actualAmount;

  public AdjustOrderContext(Integer amount) {
    this.amount = amount;
    this.leftAmount = amount;
    this.actualAmount = 0;
  }
}
