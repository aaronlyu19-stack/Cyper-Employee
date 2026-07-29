package cn.caijiajia.repayengine.service.redis;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.repayengine.util.DateUtil;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 还款引擎 Redis 访问服务，封装扣款操作时间和代扣计数等缓存读写能力。
 */
@Service
public class RedisService {

    @Resource(name = "repayengine")
    private RedisClient redisClient;


    public String getDeductBillOperationTime(String key){
        return redisClient.get(key);
    }

    public void setDeductBillOperationTime(String key, String value, long timeout){
        redisClient.getRedisOps().opsForValue().set(key, value, timeout, TimeUnit.HOURS);
    }


    public Integer getNotFullWithHoldCount(String key){
        return Integer.valueOf(ObjectUtils.defaultIfNull(redisClient.get(key), "0"));
    }

    private void setNotFullWithHoldCount(String key, String num, long timeout, TimeUnit timeUnit){
        redisClient.getRedisOps().opsForValue().set(key, num, timeout, timeUnit);
    }

    /**
     * 非足额代扣次数+1
     */
    public void numAdd(String key, long increment){
        redisClient.getRedisOps().opsForValue().increment(key, ObjectUtils.defaultIfNull(increment, 1L));
        long seconds = getRedisSaveTime();
        redisClient.getRedisOps().expire(key,seconds,TimeUnit.SECONDS);
    }
    /**
     * 缓存保存时间
     */
    private long getRedisSaveTime() {
        int random = (int)((1 + Math.random()) * 600);
        long seconds = DateUtil.getLeftTimeofDay(ChronoUnit.SECONDS);
        return seconds + (long) random;
    }

    public String getString(String key) {
        return redisClient.get(key);
    }
    public void setString(String key,String value,long timeout){
        redisClient.getRedisOps().opsForValue().set(key,value,timeout,TimeUnit.HOURS);
    }
    public void delete(String key) {
        redisClient.delete(key);
    }
    public void setString(String key,String value){
        redisClient.getRedisOps().opsForValue().set(key,value);
    }
    public void setStringMinutes(String key,String value,long timeout){
        redisClient.getRedisOps().opsForValue().set(key,value,timeout,TimeUnit.MINUTES);
    }

    /**
     * 写入字符串缓存，并按秒设置过期时间。
     *
     * @param key 缓存 key
     * @param value 缓存值
     * @param timeout 过期时间，单位秒
     */
    public void setStringSeconds(String key, String value, long timeout) {
        redisClient.getRedisOps().opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
    }

    public Boolean setIfAbsentSeconds(String key, String value, long timeout) {
        return redisClient.getRedisOps().opsForValue().setIfAbsent(key, value, timeout, TimeUnit.SECONDS);
    }

    public Boolean hasKey(String key) {
        return redisClient.getRedisOps().hasKey(key);
    }

    public Long listLeftPush(String key, String value) {
        return redisClient.getRedisOps().opsForList().leftPush(key, value);
    }

    public String listRightPop(String key) {
        return redisClient.getRedisOps().opsForList().rightPop(key);
    }

    public Long listSize(String key) {
        return redisClient.getRedisOps().opsForList().size(key);
    }
}
