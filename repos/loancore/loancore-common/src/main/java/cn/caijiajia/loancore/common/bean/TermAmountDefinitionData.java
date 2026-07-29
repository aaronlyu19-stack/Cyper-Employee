package cn.caijiajia.loancore.common.bean;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermAmountDefinition;
import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.*;

/**
 * 组成金额定义
 */
@Getter
@AllArgsConstructor
@EqualsAndHashCode(of = {"componentType","amountType"})
public class TermAmountDefinitionData {
  private final TermComponentType componentType;
  private final ComponentAmountType amountType;

  /**
   * 创建
   *
   * @param definition 组成金额定义
   * @return 组成金额定义
   */
  public static TermAmountDefinitionData instance(TermAmountDefinition definition) {
    return new TermAmountDefinitionData(definition.componentType(), definition.amountType());
  }
}
