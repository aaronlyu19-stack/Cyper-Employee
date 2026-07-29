package cn.caijiajia.channelcore.service.util;

import cn.caijiajia.redis.client.RedisClient;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * redis 操作类
 **/

@Service
public class RedisUtil {

    @Resource(name = "channelcore")
    private RedisClient redisClient;


    public void set(String key, String value, long timeout, TimeUnit unit) {
        redisClient.getRedisOps().opsForValue().set(key, value, timeout, unit);
    }


    public String get(String key) {
        return redisClient.get(key);
    }


    /**
     * 以增量方式存储long值
     *
     * @param redisKey
     * @param delta    自增的值
     * @param timeout  失效时间
     * @param unit     失效时间的单位
     * @return 已递增的值
     */
    public Long increment(String redisKey, long delta, long timeout, TimeUnit unit) {
        delta++;
        set(redisKey, String.valueOf(delta), timeout, unit);
        // increment自增有问题，每次都是delta*2的返回值
//        Long num = redisClient.getRedisOps().opsForValue().increment(redisKey, delta);
//        redisClient.getRedisOps().expire(redisKey, timeout, unit);
        return delta;
    }


    /**
     * 查询key是否存在
     *
     * @param redisKey
     * @return
     */
    public boolean exists(String redisKey) {
        if (StringUtils.isBlank(redisKey)) {
            return false;
        }
        Boolean flag = redisClient.getRedisOps().hasKey(redisKey);
        return flag != null && flag;
    }

}
