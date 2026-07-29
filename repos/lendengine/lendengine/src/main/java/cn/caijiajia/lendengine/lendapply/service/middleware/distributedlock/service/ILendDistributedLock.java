package cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service;

import cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.bo.TryLockResult;
import cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.constans.DistributedLockBizEnum;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
public interface ILendDistributedLock {

    /**
     * @param lockBizEnum 分布式锁业务枚举，用于标识某个业务类型
     * @param lockBizNo   分布式锁业务编码，用于标识某个具体的业务处理
     * @param function    分布式锁保护的业务代码逻辑
     * @param <T>         响应类型
     * @return 响应值
     */
    <T> T lock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Function<String, T> function);

    /**
     * @param lockBizEnum 分布式锁业务枚举，用于标识某个业务类型
     * @param lockBizNo   分布式锁业务编码，用于标识某个具体的业务处理
     * @param supplier    分布式锁保护的业务代码逻辑
     * @param <T>         响应类型
     * @return 响应值
     */
    <T> T lock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Supplier<T> supplier);

    /**
     * @param lockBizEnum 分布式锁业务枚举，用于标识某个业务类型
     * @param lockBizNo   分布式锁业务编码，用于标识某个具体的业务处理
     * @param runnable    分布式锁保护的业务代码逻辑
     */
    void lock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Runnable runnable);

    /**
     * @param lockBizEnum 分布式锁业务枚举，用于标识某个业务类型
     * @param lockBizNo   分布式锁业务编码，用于标识某个具体的业务处理
     * @param supplier    分布式锁保护的业务代码逻辑
     * @param <T>         响应类型
     * @return 相应值
     */
    <T> TryLockResult<T> tryLock(DistributedLockBizEnum lockBizEnum, String lockBizNo, Supplier<T> supplier);
}
