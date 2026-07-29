package cn.caijiajia.accountingoperation.common.bo.repayreserve;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RepayReverseAdjustComponentRuleBo {
  private ComponentsEnum component;
  private int percent;

}
