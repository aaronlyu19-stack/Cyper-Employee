package cn.caijiajia.fundcore.util.redisson;

import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @author liuchenglong
 * @date 2021/08/25 下午3:48
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DistributedLockUtil {

    private final DistributedLock distributedLock;

    /**
     * 加锁 -> 业务处理 -> 释放锁
     *
     * @param lockName   锁名称
     * @param handle     业务处理方法
     * @param errorMsg   需要打印的异常信息
     * @param errorParam 异常参数
     */
    public void lock(String lockName, VoidHandle handle, String errorMsg, Object... errorParam) {
        try {
            distributedLock.lock(lockName);
            handle.execute();
        } catch (Exception e) {
            if (StringUtils.isNotBlank(errorMsg)) {
                log.warn(errorMsg, errorParam, e);
            } else {
                log.warn("void 方法加锁处理异常， lockName:{}", lockName, e);
            }
            throw CommonExceptionFactory.systemException;
        } finally {
            distributedLock.unlock(lockName);
        }
    }

    /**
     * 加锁 -> 业务处理 -> 释放锁
     *
     * @param lockName   锁名称
     * @param handle     业务处理方法
     * @param errorMsg   需要打印的异常信息
     * @param errorParam 异常参数
     * @return 业务处理返回
     */
    public <T> T lock(String lockName, ReturnHandle<T> handle, String errorMsg, Object... errorParam) {
        try {
            distributedLock.lock(lockName);
            return handle.execute();
        } catch (Exception e) {
            if (StringUtils.isNotBlank(errorMsg)) {
                log.warn(errorMsg, errorParam, e);
            } else {
                log.warn("return 方法加锁处理异常， lockName:{}", lockName, e);
            }
            throw CommonExceptionFactory.systemException;
        } finally {
            distributedLock.unlock(lockName);
        }
    }
}
