package cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.impl;

import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.ILendDistributedLock;
import cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.bo.TryLockResult;
import cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.constans.DistributedLockBizEnum;
import cn.caijiajia.redis.client.DistributedLock;
import org.redisson.RedissonRedLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
@Service
public class LendDistributedLockImpl implements ILendDistributedLock {

    @Autowired
    private DistributedLock distributedLock;

    @Override
    public <T> T lock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Function<String, T> function) {
        return lock(lockBizEnum, lockBizNo, null, function);
    }

    @Override
    public <T> T lock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Supplier<T> supplier) {
        return lock(lockBizEnum, lockBizNo, null, supplier);

    }

    @Override
    public void lock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Runnable runnable) {
        lock(lockBizEnum, lockBizNo, null, () -> {
            runnable.run();
            return null;
        });
    }

    private <T> T lock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Integer lockTimeout, Function<String, T> function) {
        String key = calcKey(lockBizEnum, lockBizNo);
        RedissonRedLock redissonRedLock = null;
        try {
            redissonRedLock = lock(key, lockTimeout);
            return function.apply(lockBizNo);

        } finally {
            if (redissonRedLock != null) {
                redissonRedLock.unlock();
            } else {
                unlock(key);
            }
        }
    }

    private <T> T lock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Integer lockTimeout, Supplier<T> supplier) {
        String key = calcKey(lockBizEnum, lockBizNo);
        RedissonRedLock redissonRedLock = null;
        try {
            redissonRedLock = lock(key, lockTimeout);
            return supplier.get();

        } finally {
            if (redissonRedLock != null) {
                redissonRedLock.unlock();
            } else {
                unlock(key);
            }
        }
    }

    @Override
    public <T> TryLockResult<T> tryLock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Supplier<T> supplier) {
        String key = calcKey(lockBizEnum, lockBizNo);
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

    /**
     * 最通用的加锁方式
     *
     * @param key 真实的加锁Key
     * @return 锁对象，可以调用解锁unlock
     */
    private RedissonRedLock lock(String key) {
        return distributedLock.lock(key);
    }

    /**
     * 可以设置超时时间的加锁方式
     *
     * @param key         真实的加锁Key
     * @param lockTimeout 超时时间，单位秒
     * @return 锁对象，可以调用解锁unlock
     */
    private RedissonRedLock lock(String key, Integer lockTimeout) {
        if (lockTimeout == null) {
            return lock(key);
        }
        return distributedLock.lock(key, lockTimeout);
    }

    /**
     * 尝试获取锁
     *
     * @param key 真实的加锁Key
     * @return 是否加锁成功
     */
    private boolean tryLock(String key) {
        return distributedLock.tryLock(key);
    }

    private void unlock(String key) {
        distributedLock.unlock(key);
    }

    /**
     * 计算真实的加锁Key
     *
     * @param lockBizEnum 分布式锁业务枚举，用于标识某个业务类型
     * @param lockBizNo   分布式锁业务编码，用于标识某个具体的业务处理
     * @return 真实的加锁Key
     */
    private String calcKey(DistributedLockBizEnum lockBizEnum, String lockBizNo) {
        return LEConstants.SYSTEM_UPPER + ":" + lockBizEnum + ":" + lockBizNo;
    }
}
