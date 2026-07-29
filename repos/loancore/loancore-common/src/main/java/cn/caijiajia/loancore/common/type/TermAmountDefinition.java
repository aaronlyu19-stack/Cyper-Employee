package cn.caijiajia.loancore.common.type;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 金额描述。
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface TermAmountDefinition {

  /**
   * 成份类型
   */
  TermComponentType componentType();

  /**
   * 成份金额类型
   */
  ComponentAmountType amountType();

}
