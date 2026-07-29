package cn.caijiajia.hbloandeal.component.task;

import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;

import java.util.concurrent.Callable;

/**
 * @author Terry
 * @date 2019/11/8
 */
public abstract class BaseTask<V> implements Callable<V> {
    private CommonReqParams commonReqParams;

    protected BaseTask() {
        super();
        commonReqParams = CommonReqParams.newInstanceCurrentThread();
    }

    @Override
    public final V call() {
        commonReqParams.applyToCurrentThread();
        return calculate();
    }

    /**
     * 计算方法
     *
     * @return
     */
    protected abstract V calculate();
}
