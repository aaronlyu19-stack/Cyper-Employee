package cn.caijiajia.accountingoperation.common.bo.repayreserve;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RepayReverseApproveRuleItemBo {
  //最小减免金额 闭区间 单位：分
  private int minAdjustAmt;
  //最大减免金额 闭区间 单位：分
  private int maxAdjustAmt;
  //审批流程的code
  private String approveCode;
}
