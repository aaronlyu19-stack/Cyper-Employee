package cn.sunline.cls.base.facility.util;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * <pre>
 * 业务锁相关工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/3/5
 */
public class LockUtils {
    private static Logger logger = LoggerFactory.getLogger(LockUtils.class);

    /**
     * 获取分布式锁
     *
     * @param distributedLock
     * @param lockKey
     * @return
     */
    public static String tryDistributedLock(DistributedLock distributedLock, String lockKey) {
        if (StringUtils.isNotBlank(lockKey) && distributedLock != null) {
            //获取分布式锁
            boolean tryLock = distributedLock.tryLock(lockKey);
            if (!tryLock) {
                logger.info("{} get lock failed : ", lockKey);
                RespCode.TIMEOUT.exception("获取分布式锁失败");
            }
            logger.info("{} get lock success : ", lockKey);
            return lockKey;
        }
        return null;
    }

    /**
     * 释放分布式锁
     *
     * @param distributedLock
     * @param lockKey
     */
    public static void releaseDistributedLock(DistributedLock distributedLock, String lockKey) {
        if (StringUtils.isNotBlank(lockKey) && distributedLock != null) {
            distributedLock.unlock(lockKey);
            logger.info("{} release lock  success", lockKey);
        }
    }
}
