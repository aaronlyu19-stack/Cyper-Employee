package cn.caijiajia.lendengine.lendapply.service.threadlocalcache;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;

import java.util.function.Supplier;

/**
 * @author limingliang
 */
public interface ILendBizCacheOperation {
    /**
     * 清理所有缓存
     */
    <T> T clearAll(Supplier<T> supplier);

    /**
     * 清理所有缓存
     */
    void clearAll(Runnable function);

    /**
     * 清理指定业务缓存对象
     */
    void clear(String bizSerial, LendBizCacheEnum key);

    /**
     * 在缓存组件中存入指定的业务对象
     */
    <T, R> void save(String bizSerial, LendBizCacheEnum key, T req, R resp);
}
