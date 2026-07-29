package cn.caijiajia.lendengine.base.bizflow;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service.LendBizCacheCollector;

/**
 * @author limingliang
 */
public class RunnableForBizFlow implements Runnable {

    private final Runnable runnable;

    public RunnableForBizFlow(Runnable runnable) {
        this.runnable = runnable;
    }

    @Override
    public void run() {
        try {
            runnable.run();
        } finally {
            LendBizCacheCollector.clearAll();
        }
    }
}
