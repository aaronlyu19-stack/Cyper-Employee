package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseFeeFunctionProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;

/**
 * <pre>
 * 还款流程基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/17
 */
public abstract class BaseRepayProcessor<T extends RepayContext> extends BaseFeeFunctionProcessor<T> {

    @Override
    protected void doSnapshot(T context) {
        context.getSnapshotTermMap().put(this.processName(), LoanQueryMapper.INSTANCE.snapshotTermMap(context.getCurrentTermMap()));
    }

    @Override
    protected boolean executeTime() {
        return false;
    }
}
