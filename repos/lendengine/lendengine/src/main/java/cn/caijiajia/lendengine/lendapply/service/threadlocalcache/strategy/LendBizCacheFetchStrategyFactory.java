package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.impl.LendBizCacheFetchStrategyDefault;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.impl.LendBizCacheFetchStrategyOnlyFetchCache;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.impl.LendBizCacheFetchStrategyOnlyFetchRemote;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.impl.LendBizCacheFetchStrategyOnlyFetchWithoutCacheRemote;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author limingliang
 */
@Service
public class LendBizCacheFetchStrategyFactory {

    @Resource(type = LendBizCacheFetchStrategyDefault.class)
    private ILendBizCacheFetchStrategy lendBizCacheFetchStrategyDefault;

    @Resource(type = LendBizCacheFetchStrategyOnlyFetchCache.class)
    private ILendBizCacheFetchStrategy lendBizCacheFetchStrategyOnlyFetchCache;

    @Resource(type = LendBizCacheFetchStrategyOnlyFetchRemote.class)
    private ILendBizCacheFetchStrategy lendBizCacheFetchStrategyOnlyFetchRemote;

    @Resource(type = LendBizCacheFetchStrategyOnlyFetchWithoutCacheRemote.class)
    private ILendBizCacheFetchStrategy lendBizCacheFetchStrategyOnlyFetchWithoutCacheRemote;

    public ILendBizCacheFetchStrategy getStrategy(LendBizCacheFetchStrategyEnum strategyEnum) {
        if (strategyEnum == null) {
            return lendBizCacheFetchStrategyDefault;
        }
        switch (strategyEnum) {
            case ONLY_FETCH_CACHE:
                return lendBizCacheFetchStrategyOnlyFetchCache;
            case ONLY_FETCH_REMOTE:
                return lendBizCacheFetchStrategyOnlyFetchRemote;
            case ONLY_FETCH_REMOTE_WITHOUT_CACHE:
                return lendBizCacheFetchStrategyOnlyFetchWithoutCacheRemote;
            default:
                return lendBizCacheFetchStrategyDefault;
        }
    }
}
