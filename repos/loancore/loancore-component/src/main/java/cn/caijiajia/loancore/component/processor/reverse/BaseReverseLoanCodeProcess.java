package cn.caijiajia.loancore.component.processor.reverse;

import cn.caijiajia.loancore.component.processor.BaseFeeFunctionProcessor;
import cn.caijiajia.loancore.component.processor.reverse.context.BaseReverseLoanCodeContext;

/**
 * BaseReverseLoanCodeProcess
 * 反向tc冲销基础处理类
 * @description: BaseReverseLoanCodeProcess
 * @author: zfl
 * @create: 2025-10-23 15:25
 **/

public abstract class BaseReverseLoanCodeProcess <T extends BaseReverseLoanCodeContext> extends BaseFeeFunctionProcessor<T> {

    @Override
    protected void doSnapshot(T context) {

    }

}
