package cn.caijiajia.hbloandeal.service.memoization;

/**
 * Created by Terry on 2019/1/15.
 */
public interface Memoizationable<P, T> {

    void initialize();

    void clear();

    T get(P param);
}
