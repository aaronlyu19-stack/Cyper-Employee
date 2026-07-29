package cn.caijiajia.hbloandeal.service.cache;

import cn.caijiajia.hbloandeal.bo.RedisScanResultBo;
import cn.caijiajia.redis.client.RedisClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.stereotype.Service;
import redis.clients.jedis.ScanParams;
import redis.clients.jedis.ScanResult;
import redis.clients.jedis.commands.JedisCommands;
import redis.clients.jedis.commands.MultiKeyCommands;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author chencheng
 * @date 2018/1/23
 */
@Service
@Slf4j
public class CacheService {

    @Resource(name = "hbloandealRedisClient")
    private RedisClient redisClient;

    public void set(String key, String value, long timeout, TimeUnit unit) {
        redisClient.getRedisOps().opsForValue().set(key, value, timeout, unit);
    }

    public void set(String key, String value, long timeout) {
        redisClient.getRedisOps().opsForValue().set(key, value, timeout);
    }

    public void multiSet(Map<String, String> map){
        redisClient.getRedisOps().opsForValue().multiSet(map);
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


    public void deleteKey(String key) {
        redisClient.delete(key);
    }

    public Long rightPushAll(String key, List<String> value) {
        return redisClient.getRedisOps().opsForList().rightPushAll(key, value);
    }

    public Long rightPushAll(String key, List<String> value, long timeout, TimeUnit unit) {
        ListOperations<String, String> listOperations = redisClient.getRedisOps().opsForList();
        listOperations.getOperations().expire(key, timeout, unit);
        return listOperations.rightPushAll(key, value);
    }

    public Long rightPush(String key, String value) {
        return redisClient.getRedisOps().opsForList().rightPush(key, value);
    }

    public Long rightPush(String key, String value, long timeout, TimeUnit unit) {
        ListOperations<String, String> listOperations = redisClient.getRedisOps().opsForList();
        listOperations.getOperations().expire(key, timeout, unit);
        return listOperations.rightPush(key, value);
    }

    public List<String> getAll(String key) {
        return redisClient.getRedisOps().opsForList().range(key, 0, -1);
    }

    /**
     * 使用 UNLINK 命令异步删除 Redis keys
     * <p>
     * UNLINK 与 DEL 的区别：
     * - DEL: 同步阻塞删除，会阻塞 Redis 主线程，大 key 删除时可能导致性能问题
     * - UNLINK: 异步非阻塞删除，先解除 key 引用，后台线程回收内存，不阻塞主线程
     * <p>
     * 适用场景：删除大 key（大 List、大 Hash、大 Set 等）或批量删除时推荐使用 UNLINK
     *
     * @param keys 待删除的 key 数组
     * @return 成功删除的 key 数量，失败时返回 0
     */
    public Long unlink(String[] keys) {
        // 参数校验
        if (keys == null || keys.length == 0) {
            log.warn("unlink 方法接收到空的 keys 数组");
            return 0L;
        }

        return redisClient.getRedisOps().execute((RedisCallback<Long>) connection -> {
            try {
                // 执行 UNLINK 命令
                MultiKeyCommands multiKeyCommands = (MultiKeyCommands) connection.getNativeConnection();
                Long result = multiKeyCommands.unlink(keys);

                log.debug("UNLINK 命令执行成功，删除 key 数量: {}/{}", result, keys.length);
                return result == null ? 0L : result;

            } catch (ClassCastException e) {
                log.error("Redis 原生连接类型转换失败", e);
                // 降级方案：使用 DEL 命令
                return 0L;
            } catch (Exception e) {
                log.error("UNLINK 命令执行失败，keys 数量: {}", keys.length, e);
                return 0L;
            }
        });
    }

    /**
     * 使用 SCAN 命令扫描 Redis keys（批量获取模式）
     * 注意：此方法模拟分批扫描，通过 cursor 和 scanCount 控制返回的 key 范围
     *
     * @param pattern   key 匹配模式（例如 "user:*"、"cache:*"）
     * @param cursor    偏移量位置，首次扫描传入 0，后续传入上次返回的游标值
     * @param scanCount 每批次返回的数量
     * @return RedisScanResultBo 包含本批次扫描到的 keys 集合和下次扫描的游标（游标为 0 表示扫描结束）
     */
    public RedisScanResultBo scanKeys(String pattern, String cursor, Integer scanCount) {

        // 1. 入参校验：处理 scanCount 为 null 的情况
        int count = scanCount == null ? 500 : scanCount;
        // 处理 cursor 为 null 的情况（首次扫描默认传 "0"）
        String startCursor = cursor == null ? "0" : cursor;

        return redisClient.getRedisOps().execute((RedisCallback<RedisScanResultBo>) connection -> {
            try {
                // 2. 兼容原生连接：增加类型判断，避免强转异常
                if (!(connection.getNativeConnection() instanceof JedisCommands)) {
                    log.error("Redis 底层客户端不是 Jedis，不支持当前 scan 实现");
                    return new RedisScanResultBo(false, "0", Collections.emptyList());
                }

                JedisCommands commands = (JedisCommands) connection.getNativeConnection();
                MultiKeyCommands multiKeyCommands = (MultiKeyCommands) commands;

                // 3. 构建 Scan 参数
                ScanParams scanParams = new ScanParams();
                scanParams.match(pattern);
                scanParams.count(count); // 使用校验后的 count

                // 4. 执行 SCAN 命令
                ScanResult<String> scan = multiKeyCommands.scan(startCursor, scanParams);

                // 5. 空指针防护：避免 scan.getResult() 返回 null
                List<String> keys = scan.getResult() == null ? Collections.emptyList() : scan.getResult();
                String nextCursor = scan.getCursor();

                return new RedisScanResultBo(true, nextCursor, keys);

            } catch (ClassCastException e) {
                log.error("Redis 原生连接强转 JedisCommands 失败", e);
                return new RedisScanResultBo(false, "0", Collections.emptyList());
            } catch (Exception e) {
                log.error("Redis scan 命令执行失败，pattern: {}, cursor: {}", pattern, startCursor, e);
                return new RedisScanResultBo(false, "0", Collections.emptyList());
            }
        });
    }
}
