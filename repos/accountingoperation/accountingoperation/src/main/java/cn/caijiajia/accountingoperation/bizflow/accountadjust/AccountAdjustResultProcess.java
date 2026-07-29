package cn.caijiajia.accountingoperation.bizflow.accountadjust;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.common.constants.ReserveErrorCodeEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveStoreService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 工单调账
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/30
 */
@Service("accountAdjustResultProcess")
@Slf4j
public class AccountAdjustResultProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {
  protected static final String KEY ="accountAdjustResultProcess";
  @Autowired
  private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;
  @Autowired
  private OfflineRepayReserveStoreService offlineRepayReserveStoreService;

  @Override
  protected ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                  OfflineRepayReserveContext context) {
    log.info("accountAdjustResultProcess start {} ",context.getReserveNo());
    OfflineRepayReserveProcess reserveProcess = context.getRepayReserveProcess();
    AccountAdjustWorkOrder adjustWorkOrder = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(reserveProcess.getAccountAdjustWorkNo());
    //入账成功
    if (WorkOrderStatusEnum.FINISHED.getBizName().equals(adjustWorkOrder.getStatus())) {
      return successWithTrueFlag(processContext, KEY);
    }
    //失败的场景
    if (WorkOrderStatusEnum.FAIL_SET.contains(adjustWorkOrder.getStatus())) {
      offlineRepayReserveStoreService.updateStatus(reserveProcess, ReserveStatusEnum.FAIL,
          ReserveErrorCodeEnum.ADJUST_REJECTED, ReserveErrorCodeEnum.ADJUST_REJECTED.getDesc());
      return successWithFalseFlag(processContext, KEY);
    }
    throw Checker.bizFlowRetryException(context.getReserveNo()+":需要重试查询调账结果");
  }

  @Override
  public String getName() {
    return "工单调账";
  }
}
