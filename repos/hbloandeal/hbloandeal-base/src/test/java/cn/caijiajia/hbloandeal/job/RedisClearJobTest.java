package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.hbloandeal.bo.RedisClearParamsBo;
import cn.caijiajia.hbloandeal.bo.RedisScanResultBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * RedisClearJob 单元测试
 *
 * @author huanghao
 * @date 2026/1/8
 */
public class RedisClearJobTest extends BaseMockTest {

    @InjectMocks
    private RedisClearJob redisClearJob;

    @Mock
    private Configs configs;

    @Mock
    private CacheService cacheService;

    /**
     * 测试未配置清理参数的场景
     */
    @Test
    public void testExecute_NoConfig() {
        when(configs.getRedisClearParamsBo()).thenReturn(null);

        JobResult result = redisClearJob.execute(null);

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(configs, times(1)).getRedisClearParamsBo();
        verify(cacheService, never()).scanKeys(anyString(), anyString(), anyInt());
    }

    /**
     * 测试清理开关未打开的场景
     */
    @Test
    public void testExecute_SwitchOff() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParamsSwitchOff.json", RedisClearParamsBo.class);
        when(configs.getRedisClearParamsBo()).thenReturn(params);

        JobResult result = redisClearJob.execute(null);

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(configs, times(1)).getRedisClearParamsBo();
        verify(cacheService, never()).scanKeys(anyString(), anyString(), anyInt());
    }

    /**
     * 测试扫描结果为空且游标为0的场景（删除完成）
     */
    @Test
    public void testExecute_ScanEmptyWithCursorZero() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParams.json", RedisClearParamsBo.class);
        RedisScanResultBo scanResult = toObject("mockData/job/redisScanResultEmpty.json", RedisScanResultBo.class);

        when(configs.getRedisClearParamsBo()).thenReturn(params);
        when(cacheService.get(anyString())).thenReturn(null);
        when(cacheService.scanKeys(anyString(), anyString(), anyInt())).thenReturn(scanResult);

        JobResult result = redisClearJob.execute(null);

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(cacheService, times(1)).scanKeys(params.getPrefix(), "0", params.getClearNumber());
        verify(cacheService, never()).set(anyString(), anyString());
        verify(cacheService, never()).unlink(any());
    }

    /**
     * 测试扫描结果为空但游标不为0的场景
     */
    @Test
    public void testExecute_ScanEmptyWithNonZeroCursor() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParams.json", RedisClearParamsBo.class);
        RedisScanResultBo scanResult = new RedisScanResultBo(true, "100", null);

        when(configs.getRedisClearParamsBo()).thenReturn(params);
        when(cacheService.get(anyString())).thenReturn(null);
        when(cacheService.scanKeys(anyString(), anyString(), anyInt())).thenReturn(scanResult);

        JobResult result = redisClearJob.execute(null);

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(cacheService, times(1)).set("hbloandeal:redis_scan_cursor_key", "100");
        verify(cacheService, never()).unlink(any());
    }

    /**
     * 测试正常删除场景
     */
    @Test
    public void testExecute_NormalDelete() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParams.json", RedisClearParamsBo.class);
        RedisScanResultBo scanResult = toObject("mockData/job/redisScanResult.json", RedisScanResultBo.class);

        when(configs.getRedisClearParamsBo()).thenReturn(params);
        when(cacheService.get(anyString())).thenReturn(null);
        when(cacheService.scanKeys(anyString(), anyString(), anyInt())).thenReturn(scanResult);
        when(cacheService.unlink(any())).thenReturn(5L);

        JobResult result = redisClearJob.execute(null);

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(cacheService, times(1)).set("hbloandeal:redis_scan_cursor_key", "100");
        verify(cacheService, times(1)).unlink(any());
    }

    /**
     * 测试批量删除场景（keys数量超过onceDeleteNumber）
     */
    @Test
    public void testExecute_BatchDelete() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParams.json", RedisClearParamsBo.class);
        params.setOnceDeleteNumber(3);
        List<String> keys = toList("mockData/job/keysList.json", String.class);
        RedisScanResultBo scanResult = new RedisScanResultBo(true, "200", keys);

        when(configs.getRedisClearParamsBo()).thenReturn(params);
        when(cacheService.get(anyString())).thenReturn(null);
        when(cacheService.scanKeys(anyString(), anyString(), anyInt())).thenReturn(scanResult);
        when(cacheService.unlink(any())).thenReturn(3L);

        JobResult result = redisClearJob.execute(null);

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(cacheService, times(1)).set("hbloandeal:redis_scan_cursor_key", "200");
        verify(cacheService, times(4)).unlink(any());
    }

    /**
     * 测试从缓存获取游标的场景
     */
    @Test
    public void testExecute_WithCachedCursor() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParams.json", RedisClearParamsBo.class);
        RedisScanResultBo scanResult = toObject("mockData/job/redisScanResultFinal.json", RedisScanResultBo.class);

        when(configs.getRedisClearParamsBo()).thenReturn(params);
        when(cacheService.get("hbloandeal:redis_scan_cursor_key")).thenReturn("50");
        when(cacheService.scanKeys(anyString(), eq("50"), anyInt())).thenReturn(scanResult);
        when(cacheService.unlink(any())).thenReturn(3L);

        JobResult result = redisClearJob.execute(null);

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(cacheService, times(1)).scanKeys(params.getPrefix(), "50", params.getClearNumber());
        verify(cacheService, times(1)).unlink(any());
    }

    /**
     * 测试从extParams获取游标的场景
     */
    @Test
    public void testExecute_WithExtParamsCursor() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParams.json", RedisClearParamsBo.class);
        RedisScanResultBo scanResult = toObject("mockData/job/redisScanResult.json", RedisScanResultBo.class);
        String extParams = toJsonString("mockData/job/extParams.json");

        when(configs.getRedisClearParamsBo()).thenReturn(params);
        when(cacheService.get(anyString())).thenReturn("50");
        when(cacheService.scanKeys(anyString(), eq("200"), anyInt())).thenReturn(scanResult);
        when(cacheService.unlink(any())).thenReturn(5L);

        JobResult result = redisClearJob.execute(extParams);

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(cacheService, times(1)).scanKeys(params.getPrefix(), "200", params.getClearNumber());
    }

    /**
     * 测试删除过程中发生异常的场景
     */
    @Test
    public void testExecute_DeleteException() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParams.json", RedisClearParamsBo.class);
        RedisScanResultBo scanResult = toObject("mockData/job/redisScanResult.json", RedisScanResultBo.class);

        when(configs.getRedisClearParamsBo()).thenReturn(params);
        when(cacheService.get(anyString())).thenReturn(null);
        when(cacheService.scanKeys(anyString(), anyString(), anyInt())).thenReturn(scanResult);
        when(cacheService.unlink(any())).thenThrow(new RuntimeException("Redis error"));

        JobResult result = redisClearJob.execute(null);

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(cacheService, times(1)).unlink(any());
    }

    /**
     * 测试extParams为空字符串的场景
     */
    @Test
    public void testExecute_WithEmptyExtParams() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParams.json", RedisClearParamsBo.class);
        RedisScanResultBo scanResult = toObject("mockData/job/redisScanResult.json", RedisScanResultBo.class);

        when(configs.getRedisClearParamsBo()).thenReturn(params);
        when(cacheService.get(anyString())).thenReturn(null);
        when(cacheService.scanKeys(anyString(), anyString(), anyInt())).thenReturn(scanResult);
        when(cacheService.unlink(any())).thenReturn(5L);

        JobResult result = redisClearJob.execute("");

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(cacheService, times(1)).scanKeys(params.getPrefix(), "0", params.getClearNumber());
    }

    /**
     * 测试extParams为无效JSON的场景
     */
    @Test
    public void testExecute_WithInvalidExtParams() {
        RedisClearParamsBo params = toObject("mockData/job/redisClearParams.json", RedisClearParamsBo.class);
        RedisScanResultBo scanResult = toObject("mockData/job/redisScanResult.json", RedisScanResultBo.class);

        when(configs.getRedisClearParamsBo()).thenReturn(params);
        when(cacheService.get(anyString())).thenReturn(null);
        when(cacheService.scanKeys(anyString(), anyString(), anyInt())).thenReturn(scanResult);
        when(cacheService.unlink(any())).thenReturn(5L);

        JobResult result = redisClearJob.execute("invalid json");

        Assert.assertEquals(JobCodeMessages.SUCCESS_CODE, Integer.valueOf(result.getCode()));
        verify(cacheService, times(1)).scanKeys(params.getPrefix(), "0", params.getClearNumber());
    }
}
