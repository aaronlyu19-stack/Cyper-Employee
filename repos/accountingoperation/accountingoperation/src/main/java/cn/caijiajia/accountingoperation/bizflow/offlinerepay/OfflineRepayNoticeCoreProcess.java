package cn.caijiajia.accountingoperation.bizflow.offlinerepay;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.service.repayreserve.NoticeCoreService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 通知核心
 * </pre>
 *
 * @author xiajiyun
 * @date 2021/7/1
 */
@Service("offlineRepayNoticeCoreProcess")
@Slf4j
public class OfflineRepayNoticeCoreProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {

  @Autowired
  private NoticeCoreService noticeCoreService;

  @Override
  protected ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                  OfflineRepayReserveContext context) {
    try {
      log.info("offlineRepayNoticeCoreProcess start {} ", context.getReserveNo());
      noticeCoreService.process(processContext, context);
    } catch (Exception ex) {
      throw Checker.bizFlowRetryException(context.getReserveNo()+":重试通知核心");
    }
    return createSuccessProcessResult();
  }

  @Override
  public String getName() {
    return "通知核心";
  }
}
