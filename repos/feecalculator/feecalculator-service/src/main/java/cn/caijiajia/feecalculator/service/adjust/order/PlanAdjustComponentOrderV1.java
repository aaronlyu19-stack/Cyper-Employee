package cn.caijiajia.feecalculator.service.adjust.order;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class PlanAdjustComponentOrderV1 implements Comparable<PlanAdjustComponentOrderV1> {

  private ComponentsEnum component;
  private Integer order;

  @Override
  public int compareTo(PlanAdjustComponentOrderV1 o) {
    return this.getOrder() - o.getOrder();
  }
}