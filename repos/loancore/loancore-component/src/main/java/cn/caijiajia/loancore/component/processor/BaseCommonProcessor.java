package cn.caijiajia.loancore.component.processor;

import lombok.extern.slf4j.Slf4j;

/**
 * <pre>
 * 通用流程基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/30
 */
@Slf4j
public abstract class BaseCommonProcessor<T extends FeeFunctionContext> extends BaseFeeFunctionProcessor<T> {


  /**
   * 不保存快照
   *
   * @return
   */
  @Override
  protected boolean snapshot() {
    return false;
  }

  @Override
  protected void doSnapshot(T context) {
  }

  @Override
  protected boolean executeTime() {
    return false;
  }

}
