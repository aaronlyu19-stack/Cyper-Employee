package cn.caijiajia.repayengine.service.test.mock.redis;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.risktool.cache.RedisClientWrapper;
import com.google.common.collect.Maps;
import org.mockito.Mockito;

import java.util.concurrent.ConcurrentMap;

/**
 * @author liMingLiang
 * @date 2020/7/24
 */
public class RedisMock {

    private static final ConcurrentMap<String, String> map = Maps.newConcurrentMap();

    public static void stab(RedisClient redisClient) {
        Mockito.doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String value = invocation.getArgument(1);
            map.put(key, value);
            return null;
        }).when(redisClient).set(Mockito.any(), Mockito.any());

        Mockito.when(redisClient.get(Mockito.any())).then(mock -> map.get((String) mock.getArgument(0)));
    }

    public static void stab(RedisClientWrapper redisClientWrapper) {
        Mockito.when(redisClientWrapper.setIfAbsent(Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(mock -> true);
    }
}
