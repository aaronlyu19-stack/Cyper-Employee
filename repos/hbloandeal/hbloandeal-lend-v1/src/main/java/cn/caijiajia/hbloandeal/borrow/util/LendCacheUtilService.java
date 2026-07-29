package cn.caijiajia.hbloandeal.borrow.util;

import cn.caijiajia.redis.client.RedisClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * Created by chencheng on 2018/1/23.
 */
@Service
public class LendCacheUtilService {

    @Resource(name = "hbloandealRedisClient")
    private RedisClient redisClient;

    public void set(String key, String value, long timeout, TimeUnit unit) {
        redisClient.getRedisOps().opsForValue().set(key, value, timeout, unit);
    }

    public void set(String key, String value, long timeout) {
        redisClient.getRedisOps().opsForValue().set(key, value, timeout);
    }

    public String get(String key) {
        return redisClient.get(key);
    }

    public void set(String key, String value) {
        redisClient.set(key, value);
    }

    public void delete(String[] keys) {
        redisClient.delete(keys);
    }
}
