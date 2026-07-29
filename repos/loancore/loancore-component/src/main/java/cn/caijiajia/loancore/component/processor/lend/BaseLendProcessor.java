package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseFeeFunctionProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;

/**
 * 借款处理基类
 *
 * @author wangtaotao
 */
public abstract class BaseLendProcessor<T extends LendContext> extends BaseFeeFunctionProcessor<T> {

    @Override
    protected void doSnapshot(T context) {
        context.getSnapshotTermMap().put(this.processName(), LoanQueryMapper.INSTANCE.snapshotTermList(context.getCurrentTermList()));
    }
}
