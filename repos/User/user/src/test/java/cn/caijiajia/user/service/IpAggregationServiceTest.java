package cn.caijiajia.user.service;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * IP聚集服务单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class IpAggregationServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ZSetOperations<String, String> zSetOperations;

    @Mock
    private AsyncTaskExecutor taskExecutor;

    @InjectMocks
    private IpAggregationService ipAggregationService;

    @Before
    public void setUp() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);

        // Mock taskExecutor to execute task synchronously for testing
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(taskExecutor).execute(any(Runnable.class));
    }

    @Test
    public void testRecordUserLoginAsync_success() {
        String uid = "user123";
        String ip = "192.168.1.100";

        when(zSetOperations.add(anyString(), anyString(), anyDouble())).thenReturn(true);
        when(zSetOperations.removeRangeByScore(anyString(), anyDouble(), anyDouble())).thenReturn(0L);
        when(redisTemplate.expire(anyString(), anyLong(), any(TimeUnit.class))).thenReturn(true);

        ipAggregationService.recordUserLoginAsync(uid, ip);

        verify(taskExecutor, times(1)).execute(any(Runnable.class));
        verify(zSetOperations, times(1)).add(eq("ip_user_aggregation:" + ip), eq(uid), anyDouble());
        verify(zSetOperations, times(1)).removeRangeByScore(eq("ip_user_aggregation:" + ip), anyDouble(), anyDouble());
        verify(redisTemplate, times(1)).expire(eq("ip_user_aggregation:" + ip), eq(7200L), eq(TimeUnit.SECONDS));
    }

    @Test
    public void testRecordUserLoginAsync_blankUid() {
        String uid = "";
        String ip = "192.168.1.100";

        ipAggregationService.recordUserLoginAsync(uid, ip);

        verify(taskExecutor, never()).execute(any(Runnable.class));
        verify(zSetOperations, never()).add(anyString(), anyString(), anyDouble());
    }

    @Test
    public void testRecordUserLoginAsync_blankIp() {
        String uid = "user123";
        String ip = "";

        ipAggregationService.recordUserLoginAsync(uid, ip);

        verify(taskExecutor, never()).execute(any(Runnable.class));
        verify(zSetOperations, never()).add(anyString(), anyString(), anyDouble());
    }

    @Test
    public void testQueryDistinctUserCount_excludeCurrentUser() {
        String ip = "192.168.1.100";
        String uid = "user123";
        String redisKey = "ip_user_aggregation:" + ip;

        // Mock: 总共3个用户
        when(zSetOperations.count(eq(redisKey), anyDouble(), anyDouble())).thenReturn(3L);
        // Mock: 当前用户在集合中
        when(zSetOperations.score(eq(redisKey), eq(uid))).thenReturn((double) System.currentTimeMillis());

        Integer result = ipAggregationService.queryDistinctUserCount(ip, uid);

        // 排除当前用户后应该是2个
        assertEquals(Integer.valueOf(2), result);
    }

    @Test
    public void testQueryDistinctUserCount_currentUserNotInSet() {
        String ip = "192.168.1.100";
        String uid = "user123";
        String redisKey = "ip_user_aggregation:" + ip;

        when(zSetOperations.count(eq(redisKey), anyDouble(), anyDouble())).thenReturn(2L);
        when(zSetOperations.score(eq(redisKey), eq(uid))).thenReturn(null);

        Integer result = ipAggregationService.queryDistinctUserCount(ip, uid);

        assertEquals(Integer.valueOf(2), result);
    }

    @Test
    public void testQueryDistinctUserCount_emptySet() {
        String ip = "192.168.1.100";
        String uid = "user123";
        String redisKey = "ip_user_aggregation:" + ip;

        when(zSetOperations.count(eq(redisKey), anyDouble(), anyDouble())).thenReturn(0L);
        when(zSetOperations.score(eq(redisKey), eq(uid))).thenReturn(null);

        Integer result = ipAggregationService.queryDistinctUserCount(ip, uid);

        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    public void testQueryDistinctUserCount_blankIp() {
        String ip = "";
        String uid = "user123";

        Integer result = ipAggregationService.queryDistinctUserCount(ip, uid);

        assertEquals(Integer.valueOf(0), result);
        verify(zSetOperations, never()).count(anyString(), anyDouble(), anyDouble());
    }

    @Test
    public void testQueryDistinctUserCount_blankUid() {
        String ip = "192.168.1.100";
        String uid = "";

        Integer result = ipAggregationService.queryDistinctUserCount(ip, uid);

        assertEquals(Integer.valueOf(0), result);
        verify(zSetOperations, never()).count(anyString(), anyDouble(), anyDouble());
    }

    @Test
    public void testQueryDistinctUserCount_nullCount() {
        String ip = "192.168.1.100";
        String uid = "user123";
        String redisKey = "ip_user_aggregation:" + ip;

        when(zSetOperations.count(eq(redisKey), anyDouble(), anyDouble())).thenReturn(null);

        Integer result = ipAggregationService.queryDistinctUserCount(ip, uid);

        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    public void testRecordUserLoginAsync_redisException() {
        String uid = "user123";
        String ip = "192.168.1.100";

        when(zSetOperations.add(anyString(), anyString(), anyDouble()))
                .thenThrow(new RuntimeException("Redis connection failed"));

        // 不应该抛出异常，应该被捕获
        ipAggregationService.recordUserLoginAsync(uid, ip);

        verify(taskExecutor, times(1)).execute(any(Runnable.class));
    }

    @Test
    public void testQueryDistinctUserCount_redisException() {
        String ip = "192.168.1.100";
        String uid = "user123";

        when(zSetOperations.count(anyString(), anyDouble(), anyDouble()))
                .thenThrow(new RuntimeException("Redis connection failed"));

        Integer result = ipAggregationService.queryDistinctUserCount(ip, uid);

        // 异常时应该返回0
        assertEquals(Integer.valueOf(0), result);
    }
}
