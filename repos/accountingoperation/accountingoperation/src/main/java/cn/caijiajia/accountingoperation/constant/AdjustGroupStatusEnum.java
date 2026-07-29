package cn.caijiajia.accountingoperation.constant;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Optional;

public enum AdjustGroupStatusEnum {
  DISABLE("已禁用"), ENABLE("已启用");

  private String description;

  AdjustGroupStatusEnum(String description) {
    this.description = description;
  }

  private String getDescription() {
    return description;
  }

  private void setDescription(String description) {
    this.description = description;
  }

  public static Optional<AdjustGroupStatusEnum> instance(String name){
    if(StringUtils.isBlank(name)){
      return Optional.empty();
    }
    return Arrays.stream(values()).filter(it->name.equals(it.name())).findFirst();
  }
}