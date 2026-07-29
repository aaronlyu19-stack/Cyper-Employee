package cn.caijiajia.loancore.function.enums;

import lombok.Getter;

public enum RepayDateAdjustFeeType {
  DAY("按日计算"),
      ;

  @Getter
  private String description;

  private RepayDateAdjustFeeType(String description) {
    this.description = description;
  }
  }