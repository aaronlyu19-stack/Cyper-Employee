package cn.caijiajia.accountingoperation.common.constants;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ReserveAdjustTypeEnum {
  ADJUST("调账"),
  NO_ADJUST("不调账");
  private String desc;

}
