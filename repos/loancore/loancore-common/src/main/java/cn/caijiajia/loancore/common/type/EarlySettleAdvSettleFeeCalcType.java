package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EarlySettleAdvSettleFeeCalcType {
  BAFFLE_DAY_RATE("按挡板按日计算", true),
  BAFFLE_MONTH_RATE("按挡板按期计算", true),
  ;
  private String description;
  private boolean baffleTerm;

}
