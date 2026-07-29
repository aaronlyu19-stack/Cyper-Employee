package cn.caijiajia.loancore.springbatch.ext;

import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;

/**
 * 空处理器
 * @author zfl
 * @date 2024/11/1 11:36
 */
public class EmptyBatchJobDataItemProcess<T> extends AbstractBatchJobDataItemProcess<T, T> {
    @Override
    public T doProcess(T t) {
        return t;
    }
}
