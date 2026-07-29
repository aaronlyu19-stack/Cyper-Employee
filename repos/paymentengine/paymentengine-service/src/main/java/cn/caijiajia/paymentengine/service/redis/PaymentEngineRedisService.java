package cn.caijiajia.paymentengine.service.redis;

import cn.caijiajia.redis.client.RedisClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/09/09 15:15
 */
@Service
public class PaymentEngineRedisService {

    @Resource(name = "paymentengine")
    private RedisClient redisClient;


    public String getString(String key) {
        return redisClient.get(key);
    }

    public void setString(String key,String value,long timeout){
        redisClient.getRedisOps().opsForValue().set(key,value,timeout, TimeUnit.HOURS);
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
}
