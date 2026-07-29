package cn.caijiajia.accountingoperation.bizflow;

import cn.caijiajia.accountingoperation.util.BizFlowRetryException;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;


/**
 * <pre>
 * 业务流程基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/12/10
 */
@Slf4j
public abstract class BaseMyBizFlowProcess<T> extends BaseBizFlowProcess<T> {


  @Override
  protected ProcessResult doProcess(ProcessContext<T> processContext, T t) {
    try {
      return process(processContext, t);
    }catch (BizFlowRetryException ex) {
      log.warn(String.format("BizFlow occur error by bizSerial %s", processContext.getBizSerial()), ex);
      return createPausedProcessResult(errorMsg(ex));
    } catch(Exception ex) {
      log.warn(String.format("BizFlow occur error by bizSerial %s", processContext.getBizSerial()), ex);
      return createErrorProcessResult(errorMsg(ex));
    }
  }

  private String errorMsg(Exception ex){
    if(StringUtils.isBlank(ex.getMessage())){
      return "SystemError";
    }
    return StringUtils.left(ex.getMessage(),300);
  }

  protected ProcessResult successWithTrueFlag(ProcessContext<T> processContext, String key) {
    processContext.getFacts().put(key, "Y");
    return createSuccessProcessResult();
  }

  protected ProcessResult successWithFalseFlag(ProcessContext<T> processContext, String key) {
    processContext.getFacts().put(key, "N");
    return createSuccessProcessResult();
  }

  /**
   * process真正执行方法
   *
   * @param processContext
   * @param t
   * @return
   */
  protected abstract ProcessResult process(ProcessContext<T> processContext, T t);

}
