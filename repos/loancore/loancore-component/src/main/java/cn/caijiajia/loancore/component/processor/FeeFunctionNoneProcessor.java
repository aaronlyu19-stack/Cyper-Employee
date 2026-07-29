package cn.caijiajia.loancore.component.processor;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 息费计算空实现节点
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class FeeFunctionNoneProcessor<T extends FeeFunctionContext> extends BaseFeeFunctionProcessor<T> {
  @Override
  protected void doSnapshot(T context) {

  }

  @Override
  protected ExecuteStatus doProcess(T context) {
    return ExecuteStatus.CONTINUE;
  }

  @Override
  protected boolean snapshot() {
    return false;
  }

  @Override
  protected boolean executeTime() {
    return false;
  }
}
