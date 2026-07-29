package cn.caijiajia.lendengine.service.lend.v4.service.passmodel;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.redis.client.RedisClient;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

/**
 * PassModelCacheService 单元测试
 *
 * @author Claude Code
 */
public class PassModelCacheServiceTest extends BaseMockTest {

    @InjectMocks
    private PassModelCacheService passModelCacheService;

    @Mock
    private RedisClient redisClient;

    @Mock
    private Configs configs;

    @Mock
    private LendRouteV4Config lendRouteV4Config;

    @Mock
    private RedisOperations<String, String> redisOperations;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private static final String TEST_UID = "test_uid_123";
    private static final String TEST_MODEL_RESULT = "PASS";
    private static final String EXPECTED_CACHE_KEY = "LE:pm:test_uid_123";
    private static final Long DEFAULT_TIMEOUT = 300L;

    @Before
    public void setUp() {
        // 设置默认的配置
        Mockito.when(configs.getLendRouteV4Config()).thenReturn(lendRouteV4Config);
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheTimeout()).thenReturn(DEFAULT_TIMEOUT);
        Mockito.when(redisClient.getRedisOps()).thenReturn(redisOperations);
        Mockito.when(redisOperations.opsForValue()).thenReturn(valueOperations);
    }

    /**
     * 测试获取通过率模型缓存 - 缓存存在
     */
    @Test
    public void testGetPassModelCache_CacheExists() {
        // Given
        String cachedValue = "PASS";
        Mockito.when(redisClient.get(EXPECTED_CACHE_KEY)).thenReturn(cachedValue);

        // When
        String result = passModelCacheService.getPassModelCache(TEST_UID);

        // Then
        Assert.assertEquals(cachedValue, result);
        Mockito.verify(redisClient, Mockito.times(1)).get(EXPECTED_CACHE_KEY);
    }

    /**
     * 测试获取通过率模型缓存 - 缓存不存在
     */
    @Test
    public void testGetPassModelCache_CacheNotExists() {
        // Given
        Mockito.when(redisClient.get(EXPECTED_CACHE_KEY)).thenReturn(null);

        // When
        String result = passModelCacheService.getPassModelCache(TEST_UID);

        // Then
        Assert.assertNull(result);
        Mockito.verify(redisClient, Mockito.times(1)).get(EXPECTED_CACHE_KEY);
    }

    /**
     * 测试获取通过率模型缓存 - 缓存为空字符串
     */
    @Test
    public void testGetPassModelCache_CacheIsEmpty() {
        // Given
        Mockito.when(redisClient.get(EXPECTED_CACHE_KEY)).thenReturn("");

        // When
        String result = passModelCacheService.getPassModelCache(TEST_UID);

        // Then
        Assert.assertNull(result);
        Mockito.verify(redisClient, Mockito.times(1)).get(EXPECTED_CACHE_KEY);
    }

    /**
     * 测试获取通过率模型缓存 - 缓存为空白字符串
     */
    @Test
    public void testGetPassModelCache_CacheIsBlank() {
        // Given
        Mockito.when(redisClient.get(EXPECTED_CACHE_KEY)).thenReturn("   ");

        // When
        String result = passModelCacheService.getPassModelCache(TEST_UID);

        // Then
        Assert.assertNull(result);
        Mockito.verify(redisClient, Mockito.times(1)).get(EXPECTED_CACHE_KEY);
    }

    /**
     * 测试保存通过率模型缓存 - 正常情况
     */
    @Test
    public void testSavePassModelCache_Success() {
        // When
        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);

        // Then
        Mockito.verify(configs, Mockito.times(1)).getLendRouteV4Config();
        Mockito.verify(lendRouteV4Config, Mockito.times(1)).getLendRoutePassModelCacheTimeout();
        Mockito.verify(redisClient, Mockito.times(1)).getRedisOps();
        Mockito.verify(redisOperations, Mockito.times(1)).opsForValue();
        Mockito.verify(valueOperations, Mockito.times(1)).set(
                Mockito.eq(EXPECTED_CACHE_KEY),
                Mockito.eq(TEST_MODEL_RESULT),
                Mockito.eq(DEFAULT_TIMEOUT),
                Mockito.eq(TimeUnit.SECONDS)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 模型结果为null
     */
    @Test
    public void testSavePassModelCache_ModelResultIsNull() {
        // When
        passModelCacheService.savePassModelCache(TEST_UID, null);

        // Then
        // 不应该调用 Redis 操作
        Mockito.verify(redisClient, Mockito.never()).getRedisOps();
        Mockito.verify(valueOperations, Mockito.never()).set(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyLong(),
                Mockito.any(TimeUnit.class)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 模型结果为空字符串
     */
    @Test
    public void testSavePassModelCache_ModelResultIsEmpty() {
        // When
        passModelCacheService.savePassModelCache(TEST_UID, "");

        // Then
        // 不应该调用 Redis 操作
        Mockito.verify(redisClient, Mockito.never()).getRedisOps();
        Mockito.verify(valueOperations, Mockito.never()).set(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyLong(),
                Mockito.any(TimeUnit.class)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 模型结果为空白字符串
     */
    @Test
    public void testSavePassModelCache_ModelResultIsBlank() {
        // When
        passModelCacheService.savePassModelCache(TEST_UID, "   ");

        // Then
        // 不应该调用 Redis 操作
        Mockito.verify(redisClient, Mockito.never()).getRedisOps();
        Mockito.verify(valueOperations, Mockito.never()).set(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyLong(),
                Mockito.any(TimeUnit.class)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 使用自定义超时时间
     */
    @Test
    public void testSavePassModelCache_CustomTimeout() {
        // Given
        Long customTimeout = 600L;
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheTimeout()).thenReturn(customTimeout);

        // When
        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);

        // Then
        Mockito.verify(valueOperations, Mockito.times(1)).set(
                Mockito.eq(EXPECTED_CACHE_KEY),
                Mockito.eq(TEST_MODEL_RESULT),
                Mockito.eq(customTimeout),
                Mockito.eq(TimeUnit.SECONDS)
        );
    }

    /**
     * 测试获取缓存时 Redis 抛出异常
     */
    @Test(expected = RuntimeException.class)
    public void testGetPassModelCache_RedisException() {
        // Given
        Mockito.when(redisClient.get(EXPECTED_CACHE_KEY)).thenThrow(new RuntimeException("Redis connection error"));

        // When
        passModelCacheService.getPassModelCache(TEST_UID);

        // Then - 期望抛出异常
    }
//
//    /**
//     * 测试保存缓存时 Redis 抛出异常
//     */
//    @Test(expected = RuntimeException.class)
//    public void testSavePassModelCache_RedisException() {
//        // Given
//        Mockito.when(valueOperations.set(
//                Mockito.anyString(),
//                Mockito.anyString(),
//                Mockito.anyLong(),
//                Mockito.any(TimeUnit.class)
//        )).thenThrow(new RuntimeException("Redis connection error"));
//
//        // When
//        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);
//
//        // Then - 期望抛出异常
//    }

    /**
     * 测试缓存key格式正确性
     */
    @Test
    public void testCacheKeyFormat() {
        // Given
        String uid1 = "user_123";
        String uid2 = "user_456";
        String expectedKey1 = "LE:pm:user_123";
        String expectedKey2 = "LE:pm:user_456";

        // 设置 mock 行为，捕获实际的 key
        Mockito.when(redisClient.get(Mockito.anyString())).thenAnswer(invocation -> {
            String actualKey = invocation.getArgument(0);
            if (actualKey.equals(expectedKey1)) {
                return "PASS";
            } else if (actualKey.equals(expectedKey2)) {
                return "REJECT";
            }
            return null;
        });

        // When
        String result1 = passModelCacheService.getPassModelCache(uid1);
        String result2 = passModelCacheService.getPassModelCache(uid2);

        // Then
        Assert.assertEquals("PASS", result1);
        Assert.assertEquals("REJECT", result2);
        Mockito.verify(redisClient, Mockito.times(1)).get(expectedKey1);
        Mockito.verify(redisClient, Mockito.times(1)).get(expectedKey2);
    }

    /**
     * 测试缓存复杂对象
     */
    @Test
    public void testSavePassModelCache_ComplexObject() {
        // Given
        String complexModelResult = "{\"result\":\"PASS\",\"score\":0.85,\"reason\":\"good credit\"}";

        // When
        passModelCacheService.savePassModelCache(TEST_UID, complexModelResult);

        // Then
        Mockito.verify(valueOperations, Mockito.times(1)).set(
                Mockito.eq(EXPECTED_CACHE_KEY),
                Mockito.eq(complexModelResult),
                Mockito.eq(DEFAULT_TIMEOUT),
                Mockito.eq(TimeUnit.SECONDS)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 缓存超时时间为0
     */
    @Test
    public void testSavePassModelCache_TimeoutIsZero() {
        // Given
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheTimeout()).thenReturn(0L);

        // When
        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);

        // Then
        // 不应该调用 Redis 操作，因为超时时间为0
        Mockito.verify(redisClient, Mockito.never()).getRedisOps();
        Mockito.verify(valueOperations, Mockito.never()).set(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyLong(),
                Mockito.any(TimeUnit.class)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 缓存超时时间为负数
     */
    @Test
    public void testSavePassModelCache_TimeoutIsNegative() {
        // Given
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheTimeout()).thenReturn(-100L);

        // When
        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);

        // Then
        // 不应该调用 Redis 操作，因为超时时间为负数
        Mockito.verify(redisClient, Mockito.never()).getRedisOps();
        Mockito.verify(valueOperations, Mockito.never()).set(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyLong(),
                Mockito.any(TimeUnit.class)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 启用当天失效（配置超时时间更小）
     */
    @Test
    public void testSavePassModelCache_CurrentDayEnabled_ConfigTimeoutSmaller() {
        // Given
        // 配置超时时间为100秒，当天剩余时间假设为10000秒
        Long configTimeout = 100L;
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheTimeout()).thenReturn(configTimeout);
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheCurrentDay()).thenReturn(true);

        // When
        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);

        // Then
        // 应该使用配置的超时时间（100秒），因为它小于当天剩余时间
        Mockito.verify(valueOperations, Mockito.times(1)).set(
                Mockito.eq(EXPECTED_CACHE_KEY),
                Mockito.eq(TEST_MODEL_RESULT),
                Mockito.eq(configTimeout),
                Mockito.eq(TimeUnit.SECONDS)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 启用当天失效（当天剩余时间更小）
     * 注意：此测试依赖于当前实际时间，可能在不同时间点有不同结果
     */
    @Test
    public void testSavePassModelCache_CurrentDayEnabled_DayEndSmaller() {
        // Given
        // 配置超时时间为86400秒（24小时），远大于一天剩余时间
        Long configTimeout = 86400L;
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheTimeout()).thenReturn(configTimeout);
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheCurrentDay()).thenReturn(true);

        // When
        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);

        // Then
        // 实际使用的超时时间应该小于等于配置的超时时间
        // 因为当天剩余时间一定小于86400秒（除非在00:00:00执行）
        Mockito.verify(valueOperations, Mockito.times(1)).set(
                Mockito.eq(EXPECTED_CACHE_KEY),
                Mockito.eq(TEST_MODEL_RESULT),
                Mockito.longThat(timeout -> timeout > 0 && timeout <= configTimeout),
                Mockito.eq(TimeUnit.SECONDS)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 未启用当天失效
     */
    @Test
    public void testSavePassModelCache_CurrentDayDisabled() {
        // Given
        Long configTimeout = 600L;
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheTimeout()).thenReturn(configTimeout);
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheCurrentDay()).thenReturn(false);

        // When
        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);

        // Then
        // 应该使用配置的超时时间，不受当天剩余时间影响
        Mockito.verify(valueOperations, Mockito.times(1)).set(
                Mockito.eq(EXPECTED_CACHE_KEY),
                Mockito.eq(TEST_MODEL_RESULT),
                Mockito.eq(configTimeout),
                Mockito.eq(TimeUnit.SECONDS)
        );
    }

    /**
     * 测试保存通过率模型缓存 - lendRoutePassModelCacheCurrentDay 为 null
     */
    @Test
    public void testSavePassModelCache_CurrentDayNull() {
        // Given
        Long configTimeout = 600L;
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheTimeout()).thenReturn(configTimeout);
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheCurrentDay()).thenReturn(null);

        // When
        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);

        // Then
        // BooleanUtils.isTrue(null) 返回 false，应该使用配置的超时时间
        Mockito.verify(valueOperations, Mockito.times(1)).set(
                Mockito.eq(EXPECTED_CACHE_KEY),
                Mockito.eq(TEST_MODEL_RESULT),
                Mockito.eq(configTimeout),
                Mockito.eq(TimeUnit.SECONDS)
        );
    }

    /**
     * 测试保存通过率模型缓存 - 配置超时时间为0且启用当天失效
     */
    @Test
    public void testSavePassModelCache_TimeoutZeroWithCurrentDay() {
        // Given
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheTimeout()).thenReturn(0L);
        Mockito.when(lendRouteV4Config.getLendRoutePassModelCacheCurrentDay()).thenReturn(true);

        // When
        passModelCacheService.savePassModelCache(TEST_UID, TEST_MODEL_RESULT);

        // Then
        // 即使启用当天失效，但超时时间为0，仍然不应该调用 Redis 操作
        Mockito.verify(redisClient, Mockito.never()).getRedisOps();
        Mockito.verify(valueOperations, Mockito.never()).set(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyLong(),
                Mockito.any(TimeUnit.class)
        );
    }

    /**
     * 测试完整流程 - 设置缓存后能够获取
     */
    @Test
    public void testFullFlow_SaveAndGet() {
        // Given
        String modelResult = "PASS";

        // 模拟保存缓存
        passModelCacheService.savePassModelCache(TEST_UID, modelResult);

        // 模拟从 Redis 获取缓存
        Mockito.when(redisClient.get(EXPECTED_CACHE_KEY)).thenReturn(modelResult);

        // When
        String cachedResult = passModelCacheService.getPassModelCache(TEST_UID);

        // Then
        Assert.assertEquals(modelResult, cachedResult);
    }

    /**
     * 测试不同 UID 的缓存隔离
     */
    @Test
    public void testCacheIsolation_DifferentUids() {
        // Given
        String uid1 = "user_001";
        String uid2 = "user_002";
        String result1 = "PASS";
        String result2 = "REJECT";

        String key1 = "LE:pm:user_001";
        String key2 = "LE:pm:user_002";

        Mockito.when(redisClient.get(key1)).thenReturn(result1);
        Mockito.when(redisClient.get(key2)).thenReturn(result2);

        // When
        String cachedResult1 = passModelCacheService.getPassModelCache(uid1);
        String cachedResult2 = passModelCacheService.getPassModelCache(uid2);

        // Then
        Assert.assertEquals(result1, cachedResult1);
        Assert.assertEquals(result2, cachedResult2);
        Assert.assertNotEquals(cachedResult1, cachedResult2);
    }
}