package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@Getter
@AllArgsConstructor
public enum EarlySettleGuaranteeFeeCalcType {
  FULL("全收"),
  FIX_AMT("固定金额收取"),

  PERCENT("按比例收取"),
  DIFF("按差额收取"),
  ;
  private String description;

  public static EarlySettleGuaranteeFeeCalcType instance(GuaranteeFeeCalcMethod guaranteeFeeCalcMethod) {
    return Arrays.stream(values()).filter(it -> it.name().equalsIgnoreCase(guaranteeFeeCalcMethod.name())).findFirst().orElse(null);
  }

}
