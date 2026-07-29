package cn.caijiajia.payment.service.middleware.distributedlock;

import cn.caijiajia.payment.service.middleware.distributedlock.bo.TryLockResult;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
public interface IPaymentDistributedLock {

    <T> T lock(String lockKey, String lockValue, Function<String, T> function);

    <T> T lock(String lockKey, String lockValue, Supplier<T> supplier);

    <T> TryLockResult<T> tryLock(String lockKey, String lockValue, Supplier<T> supplier);

    void lock(String lockKey, String lockValue, Runnable runnable);
}
