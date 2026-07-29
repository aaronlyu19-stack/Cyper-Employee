package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;

import java.util.Optional;

/**
 * @author limingliang
 */
@FunctionalInterface
public interface ILendBizCacheFetchStrategy {

    /**
     * 缓存组件数据获取策略
     */
    <T, R> Optional<R> bizGet(String bizSerial, LendBizCacheEnum key, T req);

}
