package cn.caijiajia.accountingoperation.bo.reserverepay;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayReverseAdjustRuleInputBo {
  //操作人ID
  private String operatorId;
  //部门CODE
  private String departmentCode;
  //调账组别
  private String  adjustReasonGroup;
  //客户最大逾期天数
  private int customerExceedDays;
}
