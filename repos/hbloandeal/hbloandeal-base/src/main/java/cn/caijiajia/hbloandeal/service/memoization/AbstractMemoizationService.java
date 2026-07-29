package cn.caijiajia.hbloandeal.service.memoization;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Terry on 2019/1/15.
 */
public abstract class AbstractMemoizationService<P, T> implements Memoizationable<P, T> {
    private ThreadLocal<Map<P, T>> threadLocal = new ThreadLocal<>();

    @Override
    public final T get(P param) {
        T result = getFromCache(param);
        if (result == null) {
            result = this.calculation(param);
        }

        setToCache(param, result);
        return result;
    }

    @Override
    public void initialize() {
        threadLocal.set(new HashMap<P, T>());
    }

    @Override
    public void clear() {
        threadLocal.set(null);
    }

    protected abstract T calculation(P param);

    private T getFromCache(P param) {
        Map<P, T> map = threadLocal.get();
        if (map == null) {
            return null;
        }
        return map.get(param);
    }

    private void setToCache(P param, T result) {
        Map<P, T> map = threadLocal.get();
        if (map == null) {
            return;
        }

        map.put(param, result);
    }
}
