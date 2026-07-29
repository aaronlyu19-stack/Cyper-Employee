package cn.caijiajia.accountingoperation.bizflow;

import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
public class OfflineRepayReserveContext {
  private final OfflineRepayReserveProcess repayReserveProcess;
  private final OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail;
  private final boolean newMatchChargeUpLogSwitch;
  public OfflineRepayReserveContext(OfflineRepayReserveProcess repayReserveProcess,
                                    OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail, boolean newMatchChargeUpLogSwitch) {
    this.repayReserveProcess = repayReserveProcess;
    this.repayDetail = repayDetail;
    this.newMatchChargeUpLogSwitch = newMatchChargeUpLogSwitch;
  }

  public OfflineRepayReserveContext(OfflineRepayReserveProcess repayReserveProcess,
                                    OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail) {
    this.repayReserveProcess = repayReserveProcess;
    this.repayDetail = repayDetail;
    this.newMatchChargeUpLogSwitch = false;
  }


  public String getReserveNo() {
    return repayReserveProcess.getReserveNo();
  }


  public Map<String, List<OfflineRepayReserveDetailItem>> repayOrders() {
    List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems
        = repayDetail.getOfflineRepayReserveDetailItems();
    return offlineRepayReserveDetailItems.stream().collect(Collectors.groupingBy(it -> it.getOrderNo()));
  }
}
