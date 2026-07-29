package cn.caijiajia.fundcore.bo.common;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RepayPushInfoResult extends CommonResult implements CommonPushInfoResult{
  private Integer amount;
}
