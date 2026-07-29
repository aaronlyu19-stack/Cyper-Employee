package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy;

/**
 * @author limingliang
 */
public enum LendBizCacheFetchStrategyEnum {

    /**
     * 通过缓存组件获取指定业务对象，缓存为空时从远端获取
     */
    DEFAULT,

    /**
     * 直接从缓存获取
     */
    ONLY_FETCH_CACHE,

    /**
     * 直接从远端获取，并更新缓存
     */
    ONLY_FETCH_REMOTE,

    /**
     * 直接从远端获取，无操作缓存相关逻辑
     */
    ONLY_FETCH_REMOTE_WITHOUT_CACHE,

}
