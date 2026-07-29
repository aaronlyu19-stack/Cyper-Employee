package cn.caijiajia.accountingoperation.bo.reserverepay;

import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class RepayReverseAdjustStageBo {
  private int adjustTotalAmt;
  private int adjustLeftAmt;
  private List<AccountAdjustPlanInfoDto> planInfos;

}
