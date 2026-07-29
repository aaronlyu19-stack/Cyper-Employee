package cn.caijiajia.accountingoperation.bizflow;

import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OfflineRepayReserveBuilderService {
  @Autowired
  private OfflineReserveRepayClientProxy reserveRepayClientProxy;

  /**
   * 构建上下文
   * @param process 预约单
   * @param newMatchChargeUpLogSwitch 灰度开关
   * @return OfflineRepayReserveContext
   */
  public OfflineRepayReserveContext build(OfflineRepayReserveProcess process, boolean newMatchChargeUpLogSwitch) {

    OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail
        = reserveRepayClientProxy.queryOfflineRepayReserveInfo(process.getReserveNo());

    return new OfflineRepayReserveContext(process, repayDetail,newMatchChargeUpLogSwitch);
  }
}
