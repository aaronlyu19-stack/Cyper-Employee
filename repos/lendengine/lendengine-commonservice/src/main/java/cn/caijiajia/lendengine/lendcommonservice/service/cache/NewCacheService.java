package cn.caijiajia.lendengine.lendcommonservice.service.cache;

import cn.caijiajia.redis.client.RedisClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * Name: cn.caijiajia.lendengine.lendcommonservice.service.cache<br>
 * Date: 2020-07-21<br>
 * Time: 17:18<br>
 *
 * @author zhangzhiwei
 */
@Service
public class NewCacheService {

    @Resource(name = "lendengineRedisClient")
    private RedisClient redisClient;

    public void set(String key, String value, long timeout, TimeUnit unit){
        redisClient.getRedisOps().opsForValue().set(key, value, timeout, unit);
    }

    public void set(String key, String value, long timeoutSeconds){
        redisClient.getRedisOps().opsForValue().set(key, value, timeoutSeconds, TimeUnit.SECONDS);
    }



    public String get(String key){
        return redisClient.get(key);
    }

    public void set(String key, String value){
        redisClient.set(key, value);
    }

    public void delete(String[] keys){
        redisClient.delete(keys);
    }

    public void delete(String key){
        redisClient.delete(key);
    }

    public Long increment(String key,Long i){
        return redisClient.increment(key,i);
    }
}
