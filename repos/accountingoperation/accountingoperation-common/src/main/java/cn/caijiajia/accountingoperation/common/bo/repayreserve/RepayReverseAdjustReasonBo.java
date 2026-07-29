package cn.caijiajia.accountingoperation.common.bo.repayreserve;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RepayReverseAdjustReasonBo {
  private String adjustReasonCode;
  private String adjustReasonName;
  private String status;
  private Date updatedAt;
  private String updatedBy;
}
