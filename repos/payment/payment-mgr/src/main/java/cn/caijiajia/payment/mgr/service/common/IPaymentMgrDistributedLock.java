package cn.caijiajia.payment.mgr.service.common;

import cn.caijiajia.payment.mgr.bo.common.TryLockMgrResult;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 分布式锁相关服务
 */
public interface IPaymentMgrDistributedLock {

    <T> T lock(String lockKey, String lockValue, Function<String, T> function);

    <T> T lock(String lockKey, String lockValue, Supplier<T> supplier);

    <T> TryLockMgrResult<T> tryLock(String lockKey, String lockValue, Supplier<T> supplier);

    void lock(String lockKey, String lockValue, Runnable runnable);
}
