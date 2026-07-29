package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.impl;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service.LendBizCacheCollector;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.ILendBizCacheFetchStrategy;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author limingliang
 */
@Service
public class LendBizCacheFetchStrategyDefault implements ILendBizCacheFetchStrategy {

    @Autowired
    private LendBizCacheCollector lendBizCacheCollector;

    @Override
    public <T, R> Optional<R> bizGet(String bizSerial, LendBizCacheEnum key, T req) {
        Args.notBlank(bizSerial, "bizSerial");
        Pair<Boolean, Optional<R>> pair = lendBizCacheCollector.fetchAndArrangeCache(bizSerial, key, req);
        if (pair.getKey()) {
            return pair.getValue();
        }
        return lendBizCacheCollector.getByRemoteAndSaveCache(bizSerial, key, req);
    }
}
