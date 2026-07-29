package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum LoanRoundingMode {
  ROUND_UP("进位"),
  ROUND_DOWN("截位"),
  HALF_UP("四舍五入");

  private String description;
}
