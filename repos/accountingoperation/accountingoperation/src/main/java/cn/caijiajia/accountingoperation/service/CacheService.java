package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.redis.client.RedisClient;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @program: accountingoperation-parent
 * @description: redis 操作类
 * @author: moruihai
 * @create: 2021-08-06 11:48
 **/

@Service
public class CacheService {

    @Resource(name = "${spring.application.name}")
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


    /**
     * 以增量方式存储long值（正值则自增，负值则自减）（计数器）
     *
     * @param redisKey
     * @param delta    自增的值
     * @param timeout  失效时间
     * @param unit     失效时间的单位
     * @return 已递增的值
     */
    public Long increment(String redisKey, long delta, long timeout, TimeUnit unit) {
        Long num = redisClient.getRedisOps().opsForValue().increment(redisKey, delta);
        redisClient.getRedisOps().expire(redisKey, timeout, unit);
        return num;
    }

    public void delete(String key) {
        redisClient.delete(key);
    }

    /**
     * 查询key是否存在
     * @param redisKey
     * @return
     */
    public boolean exists(String redisKey){
        if(StringUtils.isBlank(redisKey)){
            return false;
        }
        Boolean flag = redisClient.getRedisOps().hasKey(redisKey);
        return flag != null && flag;
    }

}
