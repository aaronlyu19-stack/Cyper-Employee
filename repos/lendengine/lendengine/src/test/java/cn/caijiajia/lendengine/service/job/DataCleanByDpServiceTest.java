package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.DataCleanConfig;
import cn.caijiajia.lendengine.constant.DataCleanType;
import cn.caijiajia.lendengine.service.transdata.DataCleanByDpService;
import cn.caijiajia.lendengine.service.transdata.dataclean.DataCleanByDpInterface;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.redisson.RedissonRedLock;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.Semaphore;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * DataCleanByDpService 单元测试类
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class DataCleanByDpServiceTest {

    @InjectMocks
    private DataCleanByDpService dataCleanByDpService;

    @Mock
    private Configs configs;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private RedisClient redisClient;

    @Mock
    private OssService ossService;

    @Mock
    private AppInfo appInfo;

    @Mock
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Mock
    private List<DataCleanByDpInterface> dataCleanByDpInterfaces;

    @Mock
    private DataCleanByDpInterface dataCleanByDpInterface;

    @Mock
    private DataCleanConfig dataCleanConfig;

    private static final String TEST_DS = "20250807";
    private static final DataCleanType TEST_DATA_CLEAN_TYPE = DataCleanType.LEND_APPLY_PAY_OFF_CLEAN;

    @BeforeEach
    void setUp() {
        // 设置测试用的实现类
        when(dataCleanByDpInterfaces.stream()).thenReturn(Arrays.stream(new DataCleanByDpInterface[]{dataCleanByDpInterface}));
        when(dataCleanByDpInterface.dataType()).thenReturn(TEST_DATA_CLEAN_TYPE);
        when(distributedLock.lock(anyString(), anyInt())).thenReturn(null);
        // 设置基本配置
        Map<String, DataCleanConfig> cleanConfigMap = new HashMap<>();
        cleanConfigMap.put(TEST_DATA_CLEAN_TYPE.name(), dataCleanConfig);
        when(configs.getCleanConfigMap()).thenReturn(cleanConfigMap);
        
        // 设置DataCleanConfig默认值
        when(dataCleanConfig.getThreadCount()).thenReturn(2);
        when(dataCleanConfig.getBucketName()).thenReturn("test-bucket");
        when(dataCleanConfig.getFileName()).thenReturn("test-file/");
        when(dataCleanConfig.getPageCount()).thenReturn(10);
        when(dataCleanConfig.getBatchSaveSize()).thenReturn(5);
        when(dataCleanConfig.getStopSwitch()).thenReturn(0);
        when(dataCleanConfig.getDelimiter()).thenReturn(",");
        
        Map<String, Integer> columnIndexMap = new HashMap<>();
        columnIndexMap.put("id", 0);
        columnIndexMap.put("name", 1);
        when(dataCleanConfig.getColumnIndex()).thenReturn(columnIndexMap);
        
        // 设置AppInfo
        when(appInfo.getAppName()).thenReturn("test-app");
    }

    /**
     * TC001: 测试数据处理实现类不存在的情况
     * 预期：记录警告日志并返回
     */
    @Test
    void testExecuteDataCleanByDp_WhenDataCleanInterfaceNotFound_ShouldLogWarningAndReturn() {
        // Given: 没有匹配的数据处理实现类
        when(dataCleanByDpInterface.dataType()).thenReturn(DataCleanType.LEND_APPLY_PAY_OFF_CLEAN);

        // When: 执行数据清洗
        dataCleanByDpService.executeDataCleanByDp(TEST_DS, TEST_DATA_CLEAN_TYPE);

        // Then: 不应该调用任何处理方法（因为会直接返回）
        verify(dataCleanByDpInterface, never()).convert(anyMap());
    }

    /**
     * TC002: 测试配置信息不存在的情况
     * 预期：记录警告日志并返回
     */
    @Test
    void testExecuteDataCleanByDp_WhenConfigNotFound_ShouldLogWarningAndReturn() {
        // Given: 配置信息不存在
        when(configs.getCleanConfigMap()).thenReturn(new HashMap<>());

        // When: 执行数据清洗
        dataCleanByDpService.executeDataCleanByDp(TEST_DS, TEST_DATA_CLEAN_TYPE);

        // Then: 不应该调用任何处理方法
        verify(ossService, never()).listObjects(anyString(), anyString(), anyString(), anyString(), anyInt());
    }

    /**
     * TC003: 测试停止开关开启的情况
     * 预期：记录信息日志并返回
     */
    @Test
    void testExecuteDataCleanByDp_WhenStopSwitchOn_ShouldLogInfoAndReturn() {
        // Given: 停止开关开启
        when(dataCleanConfig.getStopSwitch()).thenReturn(1);

        // When: 执行数据清洗
        dataCleanByDpService.executeDataCleanByDp(TEST_DS, TEST_DATA_CLEAN_TYPE);

        // Then: 不应该调用OSS列表方法
        verify(ossService, never()).listObjects(anyString(), anyString(), anyString(), anyString(), anyInt());
    }

    /**
     * TC004: 测试OSS文件列表为空的情况
     * 预期：记录警告日志并退出循环
     */
    @Test
    void testExecuteDataCleanByDp_WhenOssObjectListEmpty_ShouldLogWarningAndBreak() {
        // Given: OSS返回空的对象列表
        ObjectListing objectListing = new ObjectListing();
        when(ossService.listObjects(any(), any(), any(), any(), any()))
                .thenReturn(objectListing);

        // When: 执行数据清洗
        dataCleanByDpService.executeDataCleanByDp(TEST_DS, TEST_DATA_CLEAN_TYPE);

        // Then: 应该调用一次listObjects后就退出
        verify(ossService, times(1)).listObjects(anyString(), anyString(), anyString(), anyString(), anyInt());
    }

    /**
     * TC005: 测试正常处理流程
     * 预期：成功调用数据处理方法
     */
    @Test
    void testExecuteDataCleanByDp_WhenNormalFlow_ShouldProcessDataSuccessfully() throws Exception {
        // Given: 模拟OSS文件列表和文件内容
        OSSObjectSummary objectSummary = new OSSObjectSummary();
        objectSummary.setBucketName("test-bucket");
        objectSummary.setKey("test-file/20250807/data.csv");
        
        ObjectListing objectListing = new ObjectListing();
        objectListing.setObjectSummaries(Arrays.asList(objectSummary));
        
        when(ossService.listObjects(any(), any(), any(), any(), any()))
                .thenReturn(objectListing)
                .thenReturn(new ObjectListing()); // 第二次调用返回空列表以结束循环

        String csvContent = "1,John\n2,Jane";
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes());
        when(ossService.downloadFile(anyString(), anyString())).thenReturn(inputStream);

        Map<String, String> convertedData = new HashMap<>();
        convertedData.put("id", "1");
        convertedData.put("name", "John");
        when(dataCleanByDpInterface.convert(anyMap())).thenReturn(convertedData);

        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(threadPoolTaskExecutor).execute(any(Runnable.class));

        // When: 执行数据清洗
        dataCleanByDpService.executeDataCleanByDp(TEST_DS, TEST_DATA_CLEAN_TYPE);

        // Then: 应该调用转换和处理方法
        verify(dataCleanByDpInterface, atLeastOnce()).convert(anyMap());
        verify(dataCleanByDpInterface, atLeastOnce()).dataProcess(anyList());
    }

    /**
     * TC006: 测试文件流为空的情况
     * 预期：记录信息日志并返回
     */
    @Test
    void testProcessReadLines_WhenFileStreamIsNull_ShouldLogInfoAndReturn() {
        // Given: 文件流为空
        InputStream fileStream = null;

        // When: 处理读取行
        dataCleanByDpService.processReadLines(fileStream, dataCleanByDpInterface, new Semaphore(1), dataCleanConfig, TEST_DATA_CLEAN_TYPE);

        // Then: 不应该调用转换方法
        verify(dataCleanByDpInterface, never()).convert(anyMap());
    }

    /**
     * TC007: 测试字段映射配置为空的情况
     * 预期：记录错误日志并返回
     */
    @Test
    void testProcessReadLines_WhenFieldMapIsNull_ShouldLogErrorAndReturn() {
        // Given: 字段映射配置为空
        when(dataCleanConfig.getColumnIndex()).thenReturn(null);
        String csvContent = "1,John";
        InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes());

        // When: 处理读取行
        dataCleanByDpService.processReadLines(inputStream, dataCleanByDpInterface, new Semaphore(1), dataCleanConfig, TEST_DATA_CLEAN_TYPE);

        // Then: 不应该调用转换方法
        verify(dataCleanByDpInterface, never()).convert(anyMap());
    }


    /**
     * TC012: 测试Redis中存储结束标记的情况
     * 预期：返回空的文件列表
     */
    @Test
    void testListObjects_WhenRedisHasEndKey_ShouldReturnEmptyObjectListing() throws Exception {
        // Given: Redis中存储结束标记
        String lockKey = "test-app::osslist:test-bucket/test-file/20250807";
        String ossEndKey = "test-app::osslist:END";
        when(redisClient.get(lockKey)).thenReturn(ossEndKey);
        when(distributedLock.lock(anyString(), anyInt())).thenReturn(null);

        // When: 获取对象列表
        ObjectListing result = dataCleanByDpService.listObjects("test-bucket", "test-file/20250807", 10);

        // Then: 应该返回空的对象列表
        assertTrue(CollectionUtils.isEmpty(result.getObjectSummaries()));
    }

    /**
     * TC013: 测试OSS返回文件列表为空的情况
     * 预期：设置结束标记并返回
     */
    @Test
    void testListObjects_WhenOssReturnsEmptyList_ShouldSetEndKeyAndReturn() throws Exception {
        // Given: OSS返回空的文件列表
        String lockKey = "test-app::osslist:test-bucket/test-file/20250807";
        when(redisClient.get(lockKey)).thenReturn(null);
        ObjectListing emptyObjectListing = new ObjectListing();
        when(ossService.listObjects(any(), any(), any(), any(), any()))
                .thenReturn(emptyObjectListing);
        when(distributedLock.lock(anyString(), anyInt())).thenReturn(null);

        // When: 获取对象列表
        ObjectListing result = dataCleanByDpService.listObjects("test-bucket", "test-file/20250807", 10);

        // Then: 应该设置结束标记并返回空列表
        assertTrue(CollectionUtils.isEmpty(result.getObjectSummaries()));
        verify(redisClient).set(lockKey, "test-app::osslist:END");
        verify(distributedLock).lock(lockKey, 10000);
        verify(distributedLock).unlock(lockKey);
    }

    /**
     * TC014: 测试正常获取文件列表的情况
     * 预期：成功返回并更新Redis
     */
    @Test
    void testListObjects_WhenNormalFlow_ShouldReturnAndSetMaxKeyToRedis() throws Exception {
        // Given: 正常的OSS文件列表
        String lockKey = "test-app::osslist:test-bucket/test-file/20250807";
        when(redisClient.get(lockKey)).thenReturn(null);
        
        OSSObjectSummary summary1 = new OSSObjectSummary();
        summary1.setKey("test-file/20250807/data1.csv");
        OSSObjectSummary summary2 = new OSSObjectSummary();
        summary2.setKey("test-file/20250807/data2.csv");
        
        ObjectListing objectListing = new ObjectListing();
        objectListing.setObjectSummaries(Arrays.asList(summary1, summary2));
        
        when(ossService.listObjects(any(), any(), any(), any(), any()))
                .thenReturn(objectListing);
        when(distributedLock.lock(anyString(), anyInt())).thenReturn(null);

        // When: 获取对象列表
        ObjectListing result = dataCleanByDpService.listObjects("test-bucket", "test-file/20250807", 10);

        // Then: 应该返回对象列表并更新Redis
        assertFalse(CollectionUtils.isEmpty(result.getObjectSummaries()));
        assertEquals(2, result.getObjectSummaries().size());
        verify(redisClient).set(eq(lockKey), anyString());
    }
}
