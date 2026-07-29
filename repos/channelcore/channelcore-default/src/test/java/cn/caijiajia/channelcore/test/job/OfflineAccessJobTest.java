package cn.caijiajia.channelcore.test.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.OfflineAccessWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.OfflineAccess;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.difference.defaults.processor.job.OfflineAccessJob;
import cn.caijiajia.channelcore.enums.OfflineAccessStatusEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;


/**
 * 离线撞库任务测试
 *
 * @author liuchenglong
 * @date 2025-05-29 15:57
 */
public class OfflineAccessJobTest {

    @InjectMocks
    private OfflineAccessJob job;

    @Mock
    private OfflineAccessWrapMapper offlineAccessWrapMapper;

    @Mock
    private TradeBatchFileWrapMapper tradeBatchFileWrapMapper;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute_JobCancelled() {
        // Arrange
        OfflineAccessJob spyJob = Mockito.spy(job);
        doReturn(false).when(spyJob).getRunningFlag(anyString());

        ShardingContext shardingContext = mock(ShardingContext.class);
        String externalData = "{\"channel\":\"DXM\",\"batchNo\":\"20250508\"}";
        String jobScheduleId = "testScheduleId";

        // Act
        JobResult result = spyJob.execute(shardingContext, externalData, jobScheduleId);

        // Assert
        assertNotNull(result);
        assertEquals(JobCodeMessages.CANCEL_CODE, result.getCode());
        assertEquals(JobCodeMessages.CANCEL_MESSAGE, result.getMessage());
        verify(spyJob).getRunningFlag(jobScheduleId);
        Mockito.verifyNoMoreInteractions(offlineAccessWrapMapper);
    }

    @Test
    public void testExecute_MissingChannelParameter() {
        // Arrange
        OfflineAccessJob spyJob = Mockito.spy(job);
        doReturn(true).when(spyJob).getRunningFlag(anyString());

        ShardingContext shardingContext = mock(ShardingContext.class);
        String externalData = "{}"; // 不包含channel
        String jobScheduleId = "testScheduleId";

        // Act
        JobResult result = spyJob.execute(shardingContext, externalData, jobScheduleId);

        // Assert
        assertNotNull(result);
        assertEquals(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, result.getCode());
        assertEquals(JobCodeMessages.FAIL_MESSAGE, result.getMessage());
        verify(spyJob).getRunningFlag(jobScheduleId);
    }

    @Test
    public void testExecute_WithExternalBatchNo() {
        // Arrange
        OfflineAccessJob spyJob = Mockito.spy(job);
        doReturn(true).when(spyJob).getRunningFlag(anyString());

        ShardingContext shardingContext = mock(ShardingContext.class);
        when(shardingContext.getShardingTotal()).thenReturn(1);
        when(shardingContext.getShardingItem()).thenReturn(0);

        String batchNo = "20250508";
        String channel = "DXM";
        String externalData = String.format("{\"channel\":\"%s\",\"batchNo\":\"%s\"}", channel, batchNo);
        String jobScheduleId = "testScheduleId";

        List<OfflineAccess> mockList = Collections.singletonList(new OfflineAccess());
        when(offlineAccessWrapMapper.queryDataByStatusWithSharding(
                eq(batchNo), eq(channel), eq(OfflineAccessStatusEnum.INIT.name()),
                eq(1), eq(0), anyInt()))
                .thenReturn(mockList);

        // Act
        JobResult result = spyJob.execute(shardingContext, externalData, jobScheduleId);

        // Assert
        assertNotNull(result);
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(spyJob).getRunningFlag(jobScheduleId);
        verify(offlineAccessWrapMapper).queryDataByStatusWithSharding(
                eq(batchNo), eq(channel), eq(OfflineAccessStatusEnum.INIT.name()),
                eq(1), eq(0), anyInt());
    }

    @Test
    public void testExecute_WithFileDependency() {
        // Arrange
        OfflineAccessJob spyJob = Mockito.spy(job);
        doReturn(true).when(spyJob).getRunningFlag(anyString());

        ShardingContext shardingContext = mock(ShardingContext.class);
        when(shardingContext.getShardingTotal()).thenReturn(1);
        when(shardingContext.getShardingItem()).thenReturn(0);

        String channel = "DXM";
        String externalData = String.format("{\"channel\":\"%s\",\"dependOnFile\":\"Y\"}", channel);
        String jobScheduleId = "testScheduleId";

        TradeBatchFile mockFile = mock(TradeBatchFile.class);
        when(mockFile.getBatchNo()).thenReturn("FILE_BATCH_001");
        when(tradeBatchFileWrapMapper.findLastByChannelAndFileTypeAndFileTransfer(
                eq(channel), eq("offlineAccess"), eq("I"), eq("P")))
                .thenReturn(mockFile);

        List<OfflineAccess> mockList = Collections.singletonList(new OfflineAccess());
        when(offlineAccessWrapMapper.queryDataByStatusWithSharding(
                eq("FILE_BATCH_001"), eq(channel), eq(OfflineAccessStatusEnum.INIT.name()),
                eq(1), eq(0), anyInt()))
                .thenReturn(mockList);

        // Act
        JobResult result = spyJob.execute(shardingContext, externalData, jobScheduleId);

        // Assert
        assertNotNull(result);
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(tradeBatchFileWrapMapper).findLastByChannelAndFileTypeAndFileTransfer(
                eq(channel), eq("offlineAccess"), eq("I"), eq("P"));
    }

    @Test
    public void testExecute_DefaultBatchNo() {
        // Arrange
        OfflineAccessJob spyJob = Mockito.spy(job);
        doReturn(true).when(spyJob).getRunningFlag(anyString());

        ShardingContext shardingContext = mock(ShardingContext.class);
        when(shardingContext.getShardingTotal()).thenReturn(1);
        when(shardingContext.getShardingItem()).thenReturn(0);

        String channel = "DXM";
        String externalData = String.format("{\"channel\":\"%s\"}", channel);
        String jobScheduleId = "testScheduleId";

        String currentDate = DateUtil.convert2Str(new Date(), DateUtil.NYR);

        List<OfflineAccess> mockList = Collections.singletonList(new OfflineAccess());
        when(offlineAccessWrapMapper.queryDataByStatusWithSharding(
                eq(currentDate), eq(channel), eq(OfflineAccessStatusEnum.INIT.name()),
                eq(1), eq(0), anyInt()))
                .thenReturn(mockList);

        // Act
        JobResult result = spyJob.execute(shardingContext, externalData, jobScheduleId);

        // Assert
        assertNotNull(result);
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(offlineAccessWrapMapper).queryDataByStatusWithSharding(
                eq(currentDate), eq(channel), eq(OfflineAccessStatusEnum.INIT.name()),
                eq(1), eq(0), anyInt());
    }

    @Test
    public void testExecute_SuccessfulProcessing() {
        // Arrange
        OfflineAccessJob spyJob = Mockito.spy(job);
        doReturn(true).when(spyJob).getRunningFlag(anyString());

        ShardingContext shardingContext = mock(ShardingContext.class);
        when(shardingContext.getShardingTotal()).thenReturn(1);
        when(shardingContext.getShardingItem()).thenReturn(0);

        String batchNo = "20250508";
        String channel = "DXM";
        Integer limit = 1000;
        String externalData = String.format("{\"channel\":\"%s\",\"batchNo\":\"%s\",\"limit\":%d}", channel, batchNo, limit);
        String jobScheduleId = "testScheduleId";

        List<OfflineAccess> mockList = Collections.singletonList(new OfflineAccess());
        when(offlineAccessWrapMapper.queryDataByStatusWithSharding(
                eq(batchNo), eq(channel), eq(OfflineAccessStatusEnum.INIT.name()),
                eq(1), eq(0), eq(limit)))
                .thenReturn(mockList);

        // Act
        JobResult result = spyJob.execute(shardingContext, externalData, jobScheduleId);

        // Assert
        assertNotNull(result);
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(offlineAccessWrapMapper).queryDataByStatusWithSharding(
                eq(batchNo), eq(channel), eq(OfflineAccessStatusEnum.INIT.name()),
                eq(1), eq(0), eq(limit));
    }
}
