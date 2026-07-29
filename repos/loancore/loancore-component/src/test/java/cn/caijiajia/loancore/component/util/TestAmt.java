package cn.caijiajia.loancore.component.util;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermAmountDefinition;
import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TestAmt extends TestBaseAmt {
  @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD)
  private Integer amt5 = 5;
  @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.SCHD)
  private Integer amt6;
}
