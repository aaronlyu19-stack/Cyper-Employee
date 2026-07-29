package cn.caijiajia.loancore.function.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BigDecimalBuilder {
  private BigDecimal value;

  public BigDecimalBuilder(BigDecimal value) {
    this.value = value;
  }

  public static BigDecimalBuilder build(BigDecimal value){
    return new BigDecimalBuilder(value);
  }

  public BigDecimalBuilder add(BigDecimal val) {
    value = BigDecimalUtil.add(val, value);
    return this;
  }

  public BigDecimalBuilder subtract(BigDecimal val) {
    value = BigDecimalUtil.subtract(value, val);
    return this;
  }

  public BigDecimalBuilder multiply(BigDecimal val) {
    value = BigDecimalUtil.multiply(value, val);
    return this;
  }

  public BigDecimalBuilder divide(BigDecimal val) {
    val = (val == null ? new BigDecimal(1) : val);
    value = BigDecimalUtil.divide(value, val);
    return this;
  }

  public BigDecimal decimalScale() {
    return BigDecimalUtil.scale(value);
  }

  public BigDecimal intScale() {
    return BigDecimalUtil.intScale(value);
  }

  public Integer intValue() {
    return BigDecimalUtil.intScale(value).intValue();
  }


}
