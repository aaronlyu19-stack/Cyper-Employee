package cn.caijiajia.repayengine.service.factory;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.risktool.cache.RedisClientWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @desc：TODO
 * @date：2019-08-06 09:27
 * @author：lujie
 */
@Service
@Slf4j
public class RedisClientWrapperBeanFactory {

    @Resource(name = "repayengine")
    private RedisClient redisClient;

    /**
     * 防并发redis配置 bizflow为应用名称
     */
    @Bean(name = "redisClientWrapper")
    public RedisClientWrapper createRedisClientWrapper() {
        RedisClientWrapper redisClientWrapper = new RedisClientWrapper();
        redisClientWrapper.setRedisClient(redisClient);
        return redisClientWrapper;
    }
}
