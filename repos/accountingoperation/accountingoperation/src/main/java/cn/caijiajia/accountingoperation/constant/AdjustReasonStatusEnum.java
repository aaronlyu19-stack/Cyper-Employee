package cn.caijiajia.accountingoperation.constant;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Optional;

public enum AdjustReasonStatusEnum {
  DISABLE("已禁用"), ENABLE("已启用");

  private String description;

  AdjustReasonStatusEnum(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public static Optional<AdjustReasonStatusEnum> instance(String name){
    if(StringUtils.isBlank(name)){
      return Optional.empty();
    }
    return Arrays.stream(values()).filter(it->it.name().equals(name)).findFirst();
  }
}