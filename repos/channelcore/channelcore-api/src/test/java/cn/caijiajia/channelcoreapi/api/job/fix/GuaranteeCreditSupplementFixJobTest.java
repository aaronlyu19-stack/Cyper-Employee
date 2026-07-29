package cn.caijiajia.channelcoreapi.api.job.fix;

import cn.caijiajia.channelcoreapi.common.datafix.bo.CreditSupplementFixBO;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.mapper.CreditApplyRecordMapper;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 融担授信补件任务单元测试
 *
 * @author wangtaotao
 * @date 2025/12/9
 */
@RunWith(MockitoJUnitRunner.class)
public class GuaranteeCreditSupplementFixJobTest {

    private static final String TEST_CHANNEL = "ZHX";
    private static final String TEST_BIZ_FLOW_KEY = "asyncImageBizFlow";
    @InjectMocks
    private GuaranteeCreditSupplementFixJob guaranteeCreditSupplementFixJob;
    @Mock
    private ChannelConfigService channelConfigService;
    @Mock
    private BizFlowService bizFlowService;
    @Mock
    private CreditApplyRecordMapper creditApplyRecordMapper;

    @Before
    public void setUp() {
        // Mockito annotations are already initialized by @RunWith(MockitoJUnitRunner.class)
    }

    /**
     * 测试正常执行场景 - 单个授信流水号
     */
    @Test
    public void testExecuteSuccessWithSingleRequestSerial() {
        // 准备测试数据
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(Arrays.asList("REQ202512090001"));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 业务流执行成功
        doNothing().when(bizFlowService).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证业务流被调用了1次
        verify(bizFlowService, times(1)).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 捕获并验证业务流执行参数
        ArgumentCaptor<String> bizFlowKeyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<CreditApplyContext> contextCaptor = ArgumentCaptor.forClass(CreditApplyContext.class);

        verify(bizFlowService).runBizFlowV5(
                bizFlowKeyCaptor.capture(),
                anyString(),
                contextCaptor.capture(),
                anyMap()
        );

        // 验证业务流key
        assertEquals(TEST_BIZ_FLOW_KEY, bizFlowKeyCaptor.getValue());

        // 验证CreditApplyContext参数
        CreditApplyContext capturedContext = contextCaptor.getValue();
        assertEquals("REQ202512090001", capturedContext.getApplySerial());
        assertEquals(TEST_CHANNEL, capturedContext.getChannel());
    }

    /**
     * 测试正常执行场景 - 多个授信流水号
     */
    @Test
    public void testExecuteSuccessWithMultipleRequestSerials() {
        // 准备测试数据 - 多个授信流水号
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(Arrays.asList("REQ001", "REQ002", "REQ003"));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 业务流执行成功
        doNothing().when(bizFlowService).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证业务流被调用了3次（每个流水号一次）
        verify(bizFlowService, times(3)).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 捕获所有调用的参数
        ArgumentCaptor<CreditApplyContext> contextCaptor = ArgumentCaptor.forClass(CreditApplyContext.class);
        verify(bizFlowService, times(3)).runBizFlowV5(
                eq(TEST_BIZ_FLOW_KEY),
                anyString(),
                contextCaptor.capture(),
                anyMap()
        );

        // 验证每次调用的参数
        List<CreditApplyContext> capturedContexts = contextCaptor.getAllValues();
        assertEquals(3, capturedContexts.size());

        // 所有context应该有相同的channel
        assertEquals("REQ001", capturedContexts.get(0).getApplySerial());
        assertEquals(TEST_CHANNEL, capturedContexts.get(0).getChannel());

        assertEquals("REQ002", capturedContexts.get(1).getApplySerial());
        assertEquals(TEST_CHANNEL, capturedContexts.get(1).getChannel());

        assertEquals("REQ003", capturedContexts.get(2).getApplySerial());
        assertEquals(TEST_CHANNEL, capturedContexts.get(2).getChannel());
    }

    /**
     * 测试空授信流水号列表场景
     */
    @Test
    public void testExecuteWithEmptyRequestSerialList() {
        // 准备空列表数据
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(new ArrayList<>());
        String externalData = JSON.toJSONString(fixBO);

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 空列表也应该成功
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证业务流没有被调用
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试时间范围查询场景 - 正常查询
     */
    @Test
    public void testExecuteWithTimeRangeSuccess() {
        // 准备测试数据 - 只提供时间范围，不提供流水号列表
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setStartTime(LocalDateTime.of(2025, 12, 1, 0, 0));
        fixBO.setEndTime(LocalDateTime.of(2025, 12, 10, 23, 59));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 数据库查询返回流水号列表
        List<String> serialsFromDb = Arrays.asList("REQ001", "REQ002", "REQ003");
        when(creditApplyRecordMapper.findRequestSerialsByChannelAndTimeRange(
                eq(TEST_CHANNEL),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(serialsFromDb);

        // Mock 业务流执行成功
        doNothing().when(bizFlowService).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证数据库查询被调用
        verify(creditApplyRecordMapper, times(1)).findRequestSerialsByChannelAndTimeRange(
                eq(TEST_CHANNEL),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );

        // 验证业务流被调用了3次
        verify(bizFlowService, times(3)).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );
    }

    /**
     * 测试时间范围查询场景 - 开始时间晚于结束时间
     */
    @Test
    public void testExecuteWithInvalidTimeRange() {
        // 准备测试数据 - startTime > endTime
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setStartTime(LocalDateTime.of(2025, 12, 10, 0, 0));
        fixBO.setEndTime(LocalDateTime.of(2025, 12, 1, 0, 0));
        String externalData = JSON.toJSONString(fixBO);

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该失败
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("开始时间不能晚于结束时间"));

        // 验证不会调用数据库查询和业务流
        verify(creditApplyRecordMapper, never()).findRequestSerialsByChannelAndTimeRange(
                anyString(), any(), any()
        );
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试时间范围查询场景 - 时间跨度超过30天
     */
    @Test
    public void testExecuteWithTimeRangeTooLarge() {
        // 准备测试数据 - 时间跨度 > 30天
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setStartTime(LocalDateTime.of(2025, 12, 1, 0, 0));
        fixBO.setEndTime(LocalDateTime.of(2026, 1, 10, 0, 0)); // 40天
        String externalData = JSON.toJSONString(fixBO);

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该失败
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("时间范围不能超过30天"));

        // 验证不会调用数据库查询和业务流
        verify(creditApplyRecordMapper, never()).findRequestSerialsByChannelAndTimeRange(
                anyString(), any(), any()
        );
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试时间范围查询场景 - 正好30天边界值
     */
    @Test
    public void testExecuteWithTimeRangeExactly30Days() {
        // 准备测试数据 - 时间跨度正好30天
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setStartTime(LocalDateTime.of(2025, 12, 1, 0, 0));
        fixBO.setEndTime(LocalDateTime.of(2025, 12, 31, 0, 0)); // 正好30天
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 数据库查询返回空列表
        when(creditApplyRecordMapper.findRequestSerialsByChannelAndTimeRange(
                eq(TEST_CHANNEL),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(new ArrayList<>());

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该成功（30天是允许的）
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证数据库查询被调用
        verify(creditApplyRecordMapper, times(1)).findRequestSerialsByChannelAndTimeRange(
                eq(TEST_CHANNEL),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    /**
     * 测试同时提供流水号列表和时间范围 - 合并去重
     */
    @Test
    public void testExecuteWithBothSerialListAndTimeRange() {
        // 准备测试数据 - 同时提供流水号列表和时间范围
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(Arrays.asList("REQ001", "REQ002"));
        fixBO.setStartTime(LocalDateTime.of(2025, 12, 1, 0, 0));
        fixBO.setEndTime(LocalDateTime.of(2025, 12, 10, 0, 0));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 数据库查询返回流水号列表（有重复）
        List<String> serialsFromDb = Arrays.asList("REQ002", "REQ003", "REQ004");
        when(creditApplyRecordMapper.findRequestSerialsByChannelAndTimeRange(
                eq(TEST_CHANNEL),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(serialsFromDb);

        // Mock 业务流执行成功
        doNothing().when(bizFlowService).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证业务流被调用了4次（REQ001, REQ002, REQ003, REQ004，去重后）
        verify(bizFlowService, times(4)).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 捕获所有调用的参数
        ArgumentCaptor<CreditApplyContext> contextCaptor = ArgumentCaptor.forClass(CreditApplyContext.class);
        verify(bizFlowService, times(4)).runBizFlowV5(
                anyString(),
                anyString(),
                contextCaptor.capture(),
                anyMap()
        );

        // 验证去重后的流水号（应该是 REQ001, REQ002, REQ003, REQ004）
        List<CreditApplyContext> capturedContexts = contextCaptor.getAllValues();
        assertEquals(4, capturedContexts.size());

        List<String> processedSerials = new ArrayList<>();
        for (CreditApplyContext context : capturedContexts) {
            processedSerials.add(context.getApplySerial());
        }

        assertTrue(processedSerials.contains("REQ001"));
        assertTrue(processedSerials.contains("REQ002"));
        assertTrue(processedSerials.contains("REQ003"));
        assertTrue(processedSerials.contains("REQ004"));
    }

    /**
     * 测试时间范围查询失败场景
     */
    @Test
    public void testExecuteWithTimeRangeQueryException() {
        // 准备测试数据
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setStartTime(LocalDateTime.of(2025, 12, 1, 0, 0));
        fixBO.setEndTime(LocalDateTime.of(2025, 12, 10, 0, 0));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 数据库查询抛出异常
        when(creditApplyRecordMapper.findRequestSerialsByChannelAndTimeRange(
                eq(TEST_CHANNEL),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenThrow(new RuntimeException("Database connection failed"));

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该失败
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("查询授信流水号异常"));

        // 验证不会调用业务流
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试时间范围查询返回null
     */
    @Test
    public void testExecuteWithTimeRangeQueryReturnsNull() {
        // 准备测试数据
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setStartTime(LocalDateTime.of(2025, 12, 1, 0, 0));
        fixBO.setEndTime(LocalDateTime.of(2025, 12, 10, 0, 0));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 数据库查询返回null
        when(creditApplyRecordMapper.findRequestSerialsByChannelAndTimeRange(
                eq(TEST_CHANNEL),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(null);

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该成功（null被视为空列表）
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证业务流没有被调用
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试只有startTime没有endTime
     */
    @Test
    public void testExecuteWithOnlyStartTime() {
        // 准备测试数据 - 只有startTime
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(Arrays.asList("REQ001"));
        fixBO.setStartTime(LocalDateTime.of(2025, 12, 1, 0, 0));
        fixBO.setEndTime(null);
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 业务流执行成功
        doNothing().when(bizFlowService).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该成功（只使用流水号列表）
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证不会调用数据库查询
        verify(creditApplyRecordMapper, never()).findRequestSerialsByChannelAndTimeRange(
                anyString(), any(), any()
        );

        // 验证业务流被调用了1次
        verify(bizFlowService, times(1)).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );
    }

    /**
     * 测试JSON解析失败场景
     */
    @Test
    public void testExecuteWithInvalidJson() {
        // 准备无效的JSON数据
        String invalidJson = "{invalid json}";

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(invalidJson);

        // 验证结果
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("任务执行失败"));

        // 验证不会调用业务��服务
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试空数据场景
     */
    @Test
    public void testExecuteWithNullData() {
        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(null);

        // 验证结果
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("任务执行失败"));

        // 验证不会调用业务流服务
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试空字符串场景
     */
    @Test
    public void testExecuteWithEmptyString() {
        // 准备空字符串
        String emptyData = "";

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(emptyData);

        // 验证结果
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("任务执行失败"));

        // 验证不会调用业务流服务
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试业务流配置为空场景
     */
    @Test
    public void testExecuteWithNullBizFlowMapping() {
        // 准备测试数据
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(Arrays.asList("REQ001"));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置为null
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(null);

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("任务执行失败"));
    }

    /**
     * 测试业务流配置中没有对应方法的场景
     */
    @Test
    public void testExecuteWithMissingBizFlowKey() {
        // 准备测试数据
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(Arrays.asList("REQ001"));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置为空Map
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(Maps.newHashMap());

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("任务执行失败"));
    }

    /**
     * 测试业务流执行抛出异常场景 - 单条记录失败
     */
    @Test
    public void testExecuteWithBizFlowException() {
        // 准备测试数据
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(Arrays.asList("REQ001"));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 业务流执行抛出异常
        String errorMessage = "Business flow execution failed";
        Mockito.doThrow(new RuntimeException(errorMessage))
                .when(bizFlowService).runBizFlowV5(
                        anyString(),
                        anyString(),
                        any(CreditApplyContext.class),
                        anyMap()
                );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("任务部分执行失败"));
        assertTrue(result.getMessage().contains("失败 1 条"));
    }

    /**
     * 测试部分记录处理失败场景 - 第二条流水号失败
     */
    @Test
    public void testExecuteWithPartialFailure() {
        // 准备测试数据 - 多个授信流水号
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(Arrays.asList("REQ001", "REQ002", "REQ003"));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 业务流执行 - 第一次成功，第二次失败，第三次成功
        doNothing()
                .doThrow(new RuntimeException("Second request serial failed"))
                .doNothing()
                .when(bizFlowService).runBizFlowV5(
                        anyString(),
                        anyString(),
                        any(CreditApplyContext.class),
                        anyMap()
                );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该部分成功
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("任务部分执行失败"));
        assertTrue(result.getMessage().contains("成功 2 条"));
        assertTrue(result.getMessage().contains("失败 1 条"));
        assertTrue(result.getMessage().contains("REQ002"));

        // 验证业务流被调用了3次
        verify(bizFlowService, times(3)).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );
    }

    /**
     * 测试requestSerialList为null的场景（新逻辑：会创建空列表）
     */
    @Test
    public void testExecuteWithNullRequestSerialList() {
        // 准备测试数据 - requestSerialList为null
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(null);
        String externalData = JSON.toJSONString(fixBO);

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该成功（会创建空列表）
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证业务流没有被调用
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试缺少channel的场景
     */
    @Test
    public void testExecuteWithNullChannel() {
        // 准备测试数据 - channel为null
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(null);
        fixBO.setRequestSerialList(Arrays.asList("REQ001"));
        String externalData = JSON.toJSONString(fixBO);

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该失败（channel是必填的）
        assertNotNull(result);
        assertFalse(checkSuccess(result));
        assertTrue(result.getMessage().contains("渠道信息缺失"));

        // 验证业务流没有被调用
        verify(bizFlowService, never()).runBizFlowV5(anyString(), anyString(), any(), anyMap());
    }

    /**
     * 测试包含空字符串的授信流水号列表
     */
    @Test
    public void testExecuteWithEmptyStringInRequestSerialList() {
        // 准备测试数据 - 列表中包含空字符串
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(Arrays.asList("REQ001", "", "REQ003"));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 业务流执行成功
        doNothing().when(bizFlowService).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果 - 应该成功（空字符串会被跳过）
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证业务流被调用了2次（空字符串被跳过）
        verify(bizFlowService, times(2)).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );
    }

    /**
     * 测试特殊字符场景
     */
    @Test
    public void testExecuteWithSpecialCharacters() {
        // 准备测试数据 - 包含特殊字符
        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel("ZHX<>&");
        fixBO.setRequestSerialList(Arrays.asList("REQ@2025#12$09%001"));
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 业务流执行成功
        doNothing().when(bizFlowService).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证参数正确传递
        ArgumentCaptor<CreditApplyContext> contextCaptor = ArgumentCaptor.forClass(CreditApplyContext.class);
        verify(bizFlowService, times(1)).runBizFlowV5(
                anyString(),
                anyString(),
                contextCaptor.capture(),
                anyMap()
        );

        CreditApplyContext capturedContext = contextCaptor.getValue();
        assertEquals("REQ@2025#12$09%001", capturedContext.getApplySerial());
        assertEquals("ZHX<>&", capturedContext.getChannel());
    }

    /**
     * 测试大量授信流水号场景
     */
    @Test
    public void testExecuteWithLargeRequestSerialList() {
        // 准备测试数据 - 100个授信流水号
        List<String> requestSerials = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            requestSerials.add("REQ" + String.format("%03d", i));
        }

        CreditSupplementFixBO fixBO = new CreditSupplementFixBO();
        fixBO.setChannel(TEST_CHANNEL);
        fixBO.setRequestSerialList(requestSerials);
        String externalData = JSON.toJSONString(fixBO);

        // Mock 业务流配置
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.ASYNC_IMAGE.getMethod(), TEST_BIZ_FLOW_KEY);
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock 业务流执行成功
        doNothing().when(bizFlowService).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );

        // 执行测试
        JobResult result = guaranteeCreditSupplementFixJob.execute(externalData);

        // 验证结果
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证业务流被调用了100次
        verify(bizFlowService, times(100)).runBizFlowV5(
                anyString(),
                anyString(),
                any(CreditApplyContext.class),
                anyMap()
        );
    }

    /**
     * 辅助方法：检查任务是否成功
     */
    private boolean checkSuccess(JobResult result) {
        return JobCodeMessages.SUCCESS_CODE.equals(result.getCode());
    }
}