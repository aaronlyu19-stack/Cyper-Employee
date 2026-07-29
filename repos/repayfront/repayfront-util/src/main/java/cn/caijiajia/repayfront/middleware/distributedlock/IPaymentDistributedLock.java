package cn.caijiajia.repayfront.middleware.distributedlock;

import cn.caijiajia.repayfront.middleware.distributedlock.bo.TryLockResult;
import cn.caijiajia.repayfront.middleware.distributedlock.constants.DistributedLockKeyCode;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
public interface IPaymentDistributedLock {

    <T> T lock(DistributedLockKeyCode lockKeyCode, String lockValue, Function<String, T> function);

    <T> T lock(DistributedLockKeyCode lockKeyCode, String lockValue, Supplier<T> supplier);

    <T> TryLockResult<T> tryLock(DistributedLockKeyCode lockKeyCode, String lockValue, Supplier<T> supplier);
}
