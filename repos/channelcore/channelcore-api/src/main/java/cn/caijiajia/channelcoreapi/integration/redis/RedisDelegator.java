package cn.caijiajia.channelcoreapi.integration.redis;

import cn.caijiajia.channelcoreapi.integration.BaseDelegator;
import cn.caijiajia.redis.client.RedisClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * <pre>
 * 调用Redis应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component("apiRedisDelegator")
public class RedisDelegator extends BaseDelegator {

    @Autowired(required = false)
    @Qualifier("redisClientService")
    private RedisClient redisClient;

    /**
     * 查询redis key是否存在
     *
     * @param key redisKey
     * @return 是否存在
     */
    public Boolean hasKey(String key) {
        return super.apply(() -> redisClient.getRedisOps().hasKey(key));
    }

    /**
     * 查询redis key对应值
     *
     * @param key redisKey
     * @return String
     */
    public String get(String key) {
        return super.apply(() -> redisClient.get(key));
    }

    /**
     * 设置redis key对应值
     *
     * @param key     redisKey
     * @param value   值
     * @param timeout 缓存时间
     * @param unit    缓存时间单位
     */
    public void set(String key, String value, long timeout, TimeUnit unit) {
        super.apply(() -> redisClient.getRedisOps().opsForValue().set(key, value, timeout, unit));
    }

    /**
     * 删除redis key
     *
     * @param key redisKey
     */
    public void delete(String key) {
        super.apply(() -> redisClient.delete(key));
    }


    @Override
    protected String callError() {
        return null;
    }
}
