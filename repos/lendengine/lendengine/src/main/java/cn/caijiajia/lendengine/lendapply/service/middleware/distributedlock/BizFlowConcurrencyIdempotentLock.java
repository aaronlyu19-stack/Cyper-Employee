package cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock;

import cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.ILendDistributedLock;
import cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.constans.DistributedLockBizEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * @author liMingLiang
 * @date 2020/1/2
 */
@Component
public class BizFlowConcurrencyIdempotentLock {

    @Autowired
    private ILendDistributedLock distributedLock;

    public <T> T supplier(String bizSerial, Supplier<T> supplier) {
        return distributedLock.lock(DistributedLockBizEnum.BIZFLOW_CONCURRENCY, bizSerial, supplier);
    }

    public void run(String bizSerial, Runnable runnable) {
        distributedLock.lock(DistributedLockBizEnum.BIZFLOW_CONCURRENCY, bizSerial, runnable);
    }
}
