package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather;

/**
 * @author liMingLiang
 */
@FunctionalInterface
public interface IBizCacheGather<T, R> {

    R fetch(T t);
}
