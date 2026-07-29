package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

/**
 * @author limingliang
 */
@Service
public class LendBizCacheOperationImpl implements ILendBizCacheOperation {

    @Autowired
    private LendBizCacheCollector lendBizCacheCollector;

    /**
     * 清理所有缓存
     */
    @Override
    public <T> T clearAll(Supplier<T> supplier) {
        try {
            return supplier.get();
        } finally {
            clearAll();
        }
    }

    /**
     * 清理所有缓存
     */
    @Override
    public void clearAll(Runnable function) {
        try {
            function.run();
        } finally {
            clearAll();
        }
    }

    /**
     * 清理所有缓存
     */
    private void clearAll() {
    }

    /**
     * 清理指定业务缓存对象
     */
    @Override
    public void clear(String bizSerial, LendBizCacheEnum key) {
        lendBizCacheCollector.clear(bizSerial, key);
    }

    /**
     * 在缓存组件中存入指定的业务对象
     */
    @Override
    public <T, R> void save(String bizSerial, LendBizCacheEnum key, T req, R resp) {
        lendBizCacheCollector.save(bizSerial, key, req, resp);
    }

}
