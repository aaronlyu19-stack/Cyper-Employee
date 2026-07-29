package cn.caijiajia.customercenter.base.util;

import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.redis.client.DistributedLock;

import java.util.function.Supplier;

/**
 * 锁工具类
 *
 * @author 付晓飞
 * @date 2024/5/20 3:30 下午
 */
public class LockUtil {

    private static final DistributedLock distributedLock;

    static {
        distributedLock = SpringBeanUtil.getBean(DistributedLock.class);
    }

    private static final String CUSTOMER_PROPERTY_LOCK_KEY = "CUSTOMER:PROPERTY:%s:%s";

    /**
     * 使用分布式锁执行特定操作。锁的键位创建用户的键
     *
     * @param supplier 操作
     * @param uid       uid
     * @param <T>       操作类型
     * @return 操作结果
     */
    public static <T> T createCustomerLock(Supplier<T> supplier, String uid) {
        return lock(getCreateLockKey(uid), supplier);
    }

    /**
     * 使用分布式锁执行特定操作，用于记录资产操作记录
     *
     * @param supplier     操作
     * @param uid          uid
     * @param <T>          操作类型
     * @param propertyEnum 资产类型
     * @return 操作结果
     */
    public static <T> T createCustomerPropertyLock(Supplier<T> supplier, String uid, PropertyEnum propertyEnum) {
        String lockKey = String.format(CUSTOMER_PROPERTY_LOCK_KEY, uid, propertyEnum.name());
        return lock(lockKey, supplier);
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
            throw e;
        } finally {
            // 无论操作执行结果如何，最终都释放分布式锁
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 生成用于更新操作的锁的键名。
     * <p>此函数基于请求对象生成一个唯一的键名，用于标识对特定用户更新操作的锁。这样做可以确保
     * 在并发环境下，针对同一个用户的更新操作是串行的，避免了数据的不一致性。</p>
     *
     * @param uid 用户id
     * @return 返回一个字符串形式的锁键名，格式为"CUSTOMERCENTER:UPDATE:" + 用户的Uid。
     */
    public static String getCreateLockKey(String uid) {
        // 生成并返回更新锁的键名
        return "CUSTOMERCENTER:CREATE:" + uid;
    }

}
