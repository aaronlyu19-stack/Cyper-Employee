package cn.caijiajia.accountingoperation.bizflow.accountadjust;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.common.constants.ReserveErrorCodeEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.service.repayreserve.AccountAdjustApplyService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveStoreService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 工单调账发起
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/30
 */
@Service("accountAdjustApplyProcess")
@Slf4j
public class AccountAdjustApplyProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {
  protected static final String KEY ="accountAdjustApplyProcess";

  @Autowired
  protected AccountAdjustApplyService accountAdjustApplyService;
  @Autowired
  private OfflineRepayReserveStoreService offlineRepayReserveStoreService;

  @Override
  public ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                  OfflineRepayReserveContext reserveProcess) {
    log.info("accountAdjustApplyProcess start {} ",reserveProcess.getReserveNo());
    try {
      offlineRepayReserveStoreService.updateAdjust(reserveProcess.getRepayReserveProcess(), ReserveStatusEnum.ADJUST_PROCESSING, null, null, null);
      String adjustNo = accountAdjustApplyService.applyAdjust(reserveProcess);
      offlineRepayReserveStoreService.updateAdjust(reserveProcess.getRepayReserveProcess(), ReserveStatusEnum.ADJUST_APPROVING, null, null, adjustNo);
      return successWithTrueFlag(processContext,KEY);
    } catch (Exception ex) {
      log.error("AccountAdjustApplyProcess error {} ",reserveProcess.getReserveNo(),ex);

      ReserveErrorCodeEnum codeEnum = ReserveErrorCodeEnum.ADJUST_FAIL;
      String message = ReserveErrorCodeEnum.ADJUST_FAIL.getDesc();
      if (ex instanceof CjjClientException) {
        codeEnum = ReserveErrorCodeEnum.DATA_CHANGED;
        message = ReserveErrorCodeEnum.DATA_CHANGED.getDesc();
        if (StringUtils.isNotBlank(ex.getMessage()) && ex.getMessage().length() < 100) {
          message = ex.getMessage();
        }
      }
      offlineRepayReserveStoreService.updateAdjust(reserveProcess.getRepayReserveProcess(), ReserveStatusEnum.FAIL,
          codeEnum,message,null);
      return successWithFalseFlag(processContext,KEY);
    }
  }
  @Override
  public String getName() {
    return "工单调账发起";
  }
}
