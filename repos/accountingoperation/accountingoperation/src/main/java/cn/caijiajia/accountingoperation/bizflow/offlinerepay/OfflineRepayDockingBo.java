package cn.caijiajia.accountingoperation.bizflow.offlinerepay;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OfflineRepayDockingBo {
  private String orderNo;
  private Boolean earlySettle;
  private String stagePlanNo;
  private String bizSerial;
  private String result;
}

