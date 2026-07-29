package cn.caijiajia.channelcore.components.common;


import cn.caijiajia.channelcore.constants.GlobalConstants;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.customercenter.sdk.SpringBeanUtil;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * 锁工具类
 * @date 2024/8/20 3:30 下午
 */
@Slf4j
public class LockUtil {

    private static final DistributedLock distributedLock;

    static {
        distributedLock = SpringBeanUtil.getBean(DistributedLock.class);
    }


    /**
     * 使用分布式锁执行特定操作。
     * 本方法首先尝试获取指定锁键的分布式锁，获取成功后执行给定的操作，并在操作完成后释放锁。
     * 这确保了在分布式环境下，对于同一锁键的操作是按顺序执行的，避免了并发冲突。
     *
     * @param lockKey   分布式锁的键，用于标识需要加锁的资源或操作。
     * @param supplier  需要加锁执行的操作，封装在Optional中。操作应为不可变的，且不应产生副作用，
     *                  以确保在加锁环境下执行的安全性。
     * @param <T>       操作的返回类型。
     * @return 执行操作后的结果，类型为T。
     */
    public static <T> T lock(String lockKey, Supplier<T> supplier) {
        if (supplier == null) {
            throw new IllegalArgumentException("操作不能为空");
        }
        // 尝试获取分布式锁
        distributedLock.lock(lockKey);
        try {
            // 执行封装在Supplier中的操作
            return supplier.get();
        } catch (Exception e) {
            log.info("分布式锁执行操作失败", e);
            throw  e;
        } finally {
            // 无论操作执行结果如何，最终都释放分布式锁
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 获取锁键
     * @param bizSceneEnum 场景
     * @param applyNo 进件号
     * @return 锁键
     */
    public static String getLockKey(BizSceneEnum bizSceneEnum, String applyNo) {
        return GlobalConstants.DISTRIBUTE_LOCK_PREFIX.concat(bizSceneEnum.name()).concat(GlobalConstants.COLON).concat(applyNo);
    }
}

