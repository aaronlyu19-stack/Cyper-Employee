package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather;

/**
 * @author liMingLiang
 */
public interface IBizCacheService<T, R> extends ILendBizCacheEnum, IBizCacheGather<T, R> {

    @Override
    default String getCaption() {
        return cacheEnum().getCaption();
    }
}
