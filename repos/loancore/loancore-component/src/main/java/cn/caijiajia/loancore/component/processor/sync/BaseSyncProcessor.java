package cn.caijiajia.loancore.component.processor.sync;

import cn.caijiajia.loancore.component.processor.BaseFeeFunctionProcessor;
import cn.caijiajia.loancore.component.processor.sync.context.SyncTermContext;

/**
 * 同步基础类
 *
 * @author wangtaotao
 */
public abstract class BaseSyncProcessor<T extends SyncTermContext> extends BaseFeeFunctionProcessor<T> {

    @Override
    protected void doSnapshot(T context) {
    }
}
