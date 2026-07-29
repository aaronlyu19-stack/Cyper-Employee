package cn.caijiajia.loancore.function.enums;

import lombok.Getter;


public enum CouponAmtCalculateType {
  AVG_TERM("分期平均"),
      ;

  @Getter
  private String description;

  private CouponAmtCalculateType(String description) {
    this.description = description;
  }
}