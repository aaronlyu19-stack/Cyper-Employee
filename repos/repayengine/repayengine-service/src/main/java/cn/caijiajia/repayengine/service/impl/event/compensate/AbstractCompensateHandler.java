package cn.caijiajia.repayengine.service.impl.event.compensate;

import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liMingLiang
 * @date 2020/11/30
 */
@Slf4j
public abstract class AbstractCompensateHandler<T> {

    private static final RELog RE_LOG = RELog.of(log);

    protected abstract void saveEvent(T t);

    public abstract void simpleHandle(T t);

    protected abstract CompensateHandlerEnum handlerEnum();

    protected void commonHandle(T t) {
        try {
            simpleHandle(t);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("接口调用发生异常" + getClass().getSimpleName(), t));
            saveEvent(t);
        }
    }
}
