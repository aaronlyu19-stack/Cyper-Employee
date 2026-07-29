package cn.caijiajia.payment.service.middleware.distributedlock.impl;

import cn.caijiajia.payment.service.middleware.distributedlock.IPaymentDistributedLock;
import cn.caijiajia.payment.service.middleware.distributedlock.bo.TryLockResult;
import cn.caijiajia.redis.client.DistributedLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
@Service
public class PaymentDistributedLockImpl implements IPaymentDistributedLock {

    @Autowired
    private DistributedLock distributedLock;

    @Override
    public <T> T lock(String lockKey, String lockValue, Function<String, T> function) {
        String key = calcKey(lockKey, lockValue);
        try {
            lock(key);
            return function.apply(lockValue);

        } finally {
            unlock(key);
        }
    }

    @Override
    public <T> T lock(String lockKey, String lockValue, Supplier<T> supplier) {
        String key = calcKey(lockKey, lockValue);
        try {
            lock(key);
            return supplier.get();

        } finally {
            unlock(key);
        }
    }

    @Override
    public <T> TryLockResult<T> tryLock(String lockKey, String lockValue, Supplier<T> supplier) {
        String key = calcKey(lockKey, lockValue);
        TryLockResult<T> result = new TryLockResult<>();
        try {
            result.setTryLock(tryLock(key));
            if (result.isTryLock()) {
                result.setPayLoad(supplier.get());
            }
            return result;

        } finally {
            if (result.isTryLock()) {
                unlock(key);
            }
        }
    }

    @Override
    public void lock(String lockKey, String lockValue, Runnable runnable) {
        String key = calcKey(lockKey, lockValue);
        try {
            lock(key);
            runnable.run();
        } finally {
            unlock(key);
        }
    }

    private void unlock(String key) {
        distributedLock.unlock(key);
    }

    private void lock(String key) {
        distributedLock.lock(key);
    }

    private boolean tryLock(String key) {
        return distributedLock.tryLock(key);
    }

    private String calcKey(String lockKey, String lockValue) {
        return "PAYMENT:" + lockKey + ":" + lockValue;
    }
}
