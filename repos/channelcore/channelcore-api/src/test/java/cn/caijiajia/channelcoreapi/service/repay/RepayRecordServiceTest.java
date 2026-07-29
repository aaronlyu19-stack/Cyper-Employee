package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * RepayRecordService 单元测试类
 */
@ExtendWith(MockitoExtension.class)
public class RepayRecordServiceTest {

    @InjectMocks
    private RepayRecordService repayRecordService;

    @Mock
    private RepayRecordRepository repayRecordRepository;

    @Mock
    private RepaySubmitService repaySubmitService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    /**
     * 测试所有参数正常传入的情况
     */
    @Test
    public void testQuerySmsProcessingRecord_AllParamsProvided() {
        // 准备数据
        String channel = "test";
        Integer limit = 10;
        Integer shardingTotal = 2;
        Integer shardingItem = 0;
        Integer startDiff = 24;
        Integer endDiff = 6;
        TemporalUnit unit = ChronoUnit.HOURS;

        RepayRecord record = new RepayRecord();
        record.setId(1L);
        List<RepayRecord> expectedList = Collections.singletonList(record);

        // Mock repository 方法
        when(repayRecordRepository.queryRepayRecordList(
                eq(channel),
                eq(limit),
                eq(shardingTotal),
                eq(shardingItem),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                eq(RepayStatusEnum.PRE_PROCESSING)
        )).thenReturn(expectedList);

        // 调用被测方法
        List<RepayRecord> result = repayRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(record, result.get(0));

        // 验证 repository 方法被正确调用
        verify(repayRecordRepository, times(1)).queryRepayRecordList(
                eq(channel),
                eq(limit),
                eq(shardingTotal),
                eq(shardingItem),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                eq(RepayStatusEnum.PRE_PROCESSING)
        );
    }

    /**
     * 测试 unit 为 null，使用默认值
     */
    @Test
    public void testQuerySmsProcessingRecord_UnitIsNull() {
        String channel = "test";
        Integer limit = 10;
        Integer shardingTotal = 2;
        Integer shardingItem = 0;
        Integer startDiff = 24;
        Integer endDiff = 6;
        TemporalUnit unit = null; // 使用默认值

        RepayRecord record = new RepayRecord();
        List<RepayRecord> expectedList = Collections.singletonList(record);

        when(repayRecordRepository.queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        )).thenReturn(expectedList);

        List<RepayRecord> result = repayRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        assertNotNull(result);
        verify(repayRecordRepository, times(1)).queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        );
    }

    /**
     * 测试 startDiff 为 null，使用默认值
     */
    @Test
    public void testQuerySmsProcessingRecord_StartDiffIsNull() {
        String channel = "test";
        Integer limit = 10;
        Integer shardingTotal = 2;
        Integer shardingItem = 0;
        Integer startDiff = null; // 使用默认值 24
        Integer endDiff = 6;
        TemporalUnit unit = ChronoUnit.HOURS;

        RepayRecord record = new RepayRecord();
        List<RepayRecord> expectedList = Collections.singletonList(record);

        when(repayRecordRepository.queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        )).thenReturn(expectedList);

        List<RepayRecord> result = repayRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        assertNotNull(result);
        verify(repayRecordRepository, times(1)).queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        );
    }

    /**
     * 测试 endDiff 为 null，使用默认值
     */
    @Test
    public void testQuerySmsProcessingRecord_EndDiffIsNull() {
        String channel = "test";
        Integer limit = 10;
        Integer shardingTotal = 2;
        Integer shardingItem = 0;
        Integer startDiff = 24;
        Integer endDiff = null; // 使用默认值 6
        TemporalUnit unit = ChronoUnit.HOURS;

        RepayRecord record = new RepayRecord();
        List<RepayRecord> expectedList = Collections.singletonList(record);

        when(repayRecordRepository.queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        )).thenReturn(expectedList);

        List<RepayRecord> result = repayRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        assertNotNull(result);
        verify(repayRecordRepository, times(1)).queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        );
    }

    /**
     * 测试所有可选参数为 null，使用默认值
     */
    @Test
    public void testQuerySmsProcessingRecord_AllOptionalParamsNull() {
        String channel = "test";
        Integer limit = 10;
        Integer shardingTotal = 2;
        Integer shardingItem = 0;
        Integer startDiff = null;
        Integer endDiff = null;
        TemporalUnit unit = null;

        RepayRecord record = new RepayRecord();
        List<RepayRecord> expectedList = Collections.singletonList(record);

        when(repayRecordRepository.queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        )).thenReturn(expectedList);

        List<RepayRecord> result = repayRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        assertNotNull(result);
        verify(repayRecordRepository, times(1)).queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        );
    }

    /**
     * 测试 repository 返回空列表
     */
    @Test
    public void testQuerySmsProcessingRecord_RepositoryReturnsEmptyList() {
        String channel = "test";
        Integer limit = 10;
        Integer shardingTotal = 2;
        Integer shardingItem = 0;
        Integer startDiff = 24;
        Integer endDiff = 6;
        TemporalUnit unit = ChronoUnit.HOURS;

        when(repayRecordRepository.queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        )).thenReturn(Collections.emptyList());

        List<RepayRecord> result = repayRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repayRecordRepository, times(1)).queryRepayRecordList(
                anyString(),
                anyInt(),
                anyInt(),
                anyInt(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(RepayStatusEnum.class)
        );
    }

    // ==================== getRepayRecordMap 测试用例 ====================

    /**
     * TC01: getRepayRecordMap - 渠道为空，返回空Map
     */
    @Test
    public void testGetRepayRecordMap_ChannelIsBlank_ReturnEmptyMap() {
        // Given: 渠道为空
        String channel = "";
        Map<String, List<LoanRepayDetailFile>> repayDetailFileMap = new HashMap<>();

        // When: 调用方法
        Map<String, List<RepayRecord>> result = repayRecordService.getRepayRecordMap(channel, repayDetailFileMap);

        // Then: 返回空Map
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证不查询还款记录
        verify(repayRecordRepository, never()).queryListByRepaySerialAndChannel(anyString(), anyList());
    }

    /**
     * TC02: getRepayRecordMap - 还款明细文件Map为空，返回空Map
     */
    @Test
    public void testGetRepayRecordMap_RepayDetailFileMapIsEmpty_ReturnEmptyMap() {
        // Given: 还款明细文件Map为空
        String channel = "TEST_CHANNEL";
        Map<String, List<LoanRepayDetailFile>> repayDetailFileMap = Collections.emptyMap();

        // When: 调用方法
        Map<String, List<RepayRecord>> result = repayRecordService.getRepayRecordMap(channel, repayDetailFileMap);

        // Then: 返回空Map
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证不查询还款记录
        verify(repayRecordRepository, never()).queryListByRepaySerialAndChannel(anyString(), anyList());
    }

    /**
     * TC03: getRepayRecordMap - 还款明细文件Map为null，返回空Map
     */
    @Test
    public void testGetRepayRecordMap_RepayDetailFileMapIsNull_ReturnEmptyMap() {
        // Given: 还款明细文件Map为null
        String channel = "TEST_CHANNEL";
        Map<String, List<LoanRepayDetailFile>> repayDetailFileMap = null;

        // When: 调用方法
        Map<String, List<RepayRecord>> result = repayRecordService.getRepayRecordMap(channel, repayDetailFileMap);

        // Then: 返回空Map
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证不查询还款记录
        verify(repayRecordRepository, never()).queryListByRepaySerialAndChannel(anyString(), anyList());
    }

    /**
     * TC04: getRepayRecordMap - 正常查询并按还款流水号分组
     */
    @Test
    public void testGetRepayRecordMap_NormalCase_Success() {
        // Given: 准备测试数据
        String channel = "TEST_CHANNEL";
        Map<String, List<LoanRepayDetailFile>> repayDetailFileMap = new HashMap<>();
        repayDetailFileMap.put("REPAY001", Collections.emptyList());
        repayDetailFileMap.put("REPAY002", Collections.emptyList());

        // Mock: 查询到3条还款记录，其中2条是同一个流水号
        RepayRecord record1 = createRepayRecord(1L, "REPAY001");
        RepayRecord record2 = createRepayRecord(2L, "REPAY001");
        RepayRecord record3 = createRepayRecord(3L, "REPAY002");
        List<RepayRecord> mockRecords = Arrays.asList(record1, record2, record3);

        when(repayRecordRepository.queryListByRepaySerialAndChannel(eq(channel), anyList()))
                .thenReturn(mockRecords);

        // When: 调用方法
        Map<String, List<RepayRecord>> result = repayRecordService.getRepayRecordMap(channel, repayDetailFileMap);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(2, result.size()); // 2个分组
        assertTrue(result.containsKey("REPAY001"));
        assertTrue(result.containsKey("REPAY002"));
        assertEquals(2, result.get("REPAY001").size()); // REPAY001有2条记录
        assertEquals(1, result.get("REPAY002").size()); // REPAY002有1条记录

        // 验证调用参数
        ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);
        verify(repayRecordRepository, times(1)).queryListByRepaySerialAndChannel(eq(channel), captor.capture());
        List<String> capturedSerials = captor.getValue();
        assertEquals(2, capturedSerials.size());
        assertTrue(capturedSerials.contains("REPAY001"));
        assertTrue(capturedSerials.contains("REPAY002"));
    }

    /**
     * TC05: getRepayRecordMap - 未查询到还款记录，返回空Map
     */
    @Test
    public void testGetRepayRecordMap_NoRepayRecordsFound_ReturnEmptyMap() {
        // Given: 准备测试数据
        String channel = "TEST_CHANNEL";
        Map<String, List<LoanRepayDetailFile>> repayDetailFileMap = new HashMap<>();
        repayDetailFileMap.put("REPAY001", Collections.emptyList());

        // Mock: 未查询到还款记录
        when(repayRecordRepository.queryListByRepaySerialAndChannel(eq(channel), anyList()))
                .thenReturn(Collections.emptyList());

        // When: 调用方法
        Map<String, List<RepayRecord>> result = repayRecordService.getRepayRecordMap(channel, repayDetailFileMap);

        // Then: 返回空Map
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repayRecordRepository, times(1)).queryListByRepaySerialAndChannel(eq(channel), anyList());
    }

    /**
     * TC06: getRepayRecordMap - 查询返回null，返回空Map
     */
    @Test
    public void testGetRepayRecordMap_QueryReturnsNull_ReturnEmptyMap() {
        // Given: 准备测试数据
        String channel = "TEST_CHANNEL";
        Map<String, List<LoanRepayDetailFile>> repayDetailFileMap = new HashMap<>();
        repayDetailFileMap.put("REPAY001", Collections.emptyList());

        // Mock: 查询返回null
        when(repayRecordRepository.queryListByRepaySerialAndChannel(eq(channel), anyList()))
                .thenReturn(null);

        // When: 调用方法
        Map<String, List<RepayRecord>> result = repayRecordService.getRepayRecordMap(channel, repayDetailFileMap);

        // Then: 返回空Map
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repayRecordRepository, times(1)).queryListByRepaySerialAndChannel(eq(channel), anyList());
    }

    // ==================== repayStatusUpdate 测试用例 ====================

    /**
     * TC07: repayStatusUpdate - 正常更新还款状态
     */
    @Test
    public void testRepayStatusUpdate_NormalCase_Success() {
        // Given: 准备测试数据
        String channel = "TEST_CHANNEL";
        String repaySerial = "REPAY001";
        RepayStatusEnum repayStatusEnum = RepayStatusEnum.SUCCESS;
        ResponseEnum code = ResponseEnum.SUCCESS;

        // When: 调用方法
        repayRecordService.repayStatusUpdate(channel, repaySerial, repayStatusEnum, code);

        // Then: 验证调用repaySubmitService.repayUpdate
        ArgumentCaptor<RepayRecordBO> captor = ArgumentCaptor.forClass(RepayRecordBO.class);
        verify(repaySubmitService, times(1)).repayUpdate(captor.capture());

        RepayRecordBO captured = captor.getValue();
        assertNotNull(captured);
        assertEquals(channel, captured.getChannel());
        assertEquals(repaySerial, captured.getRepaySerial());
        assertEquals(repayStatusEnum, captured.getRepayStatus());
        assertEquals(code, captured.getCode());
        assertEquals(code.getMsg(), captured.getMessage());
    }

    /**
     * TC08: repayStatusUpdate - 失败状态更新
     */
    @Test
    public void testRepayStatusUpdate_FailureStatus_Success() {
        // Given: 准备测试数据
        String channel = "TEST_CHANNEL";
        String repaySerial = "REPAY001";
        RepayStatusEnum repayStatusEnum = RepayStatusEnum.FAILED;
        ResponseEnum code = ResponseEnum.SYS_ERROR;

        // When: 调用方法
        repayRecordService.repayStatusUpdate(channel, repaySerial, repayStatusEnum, code);

        // Then: 验证调用repaySubmitService.repayUpdate
        ArgumentCaptor<RepayRecordBO> captor = ArgumentCaptor.forClass(RepayRecordBO.class);
        verify(repaySubmitService, times(1)).repayUpdate(captor.capture());

        RepayRecordBO captured = captor.getValue();
        assertNotNull(captured);
        assertEquals(channel, captured.getChannel());
        assertEquals(repaySerial, captured.getRepaySerial());
        assertEquals(RepayStatusEnum.FAILED, captured.getRepayStatus());
        assertEquals(ResponseEnum.SYS_ERROR, captured.getCode());
    }

    // ==================== queryByChannelRepaySerial 测试用例 ====================

    /**
     * TC09: queryByChannelRepaySerial - 正常查询还款记录
     */
    @Test
    public void testQueryByChannelRepaySerial_NormalCase_Success() {
        // Given: 准备测试数据
        String channel = "TEST_CHANNEL";
        String channelRepaySerial = "CHANNEL_REPAY_001";

        RepayRecordBO expectedBO = new RepayRecordBO();
        expectedBO.setChannel(channel);
        expectedBO.setChannelRepaySerial(channelRepaySerial);
        expectedBO.setRepayStatus(RepayStatusEnum.SUCCESS);

        // Mock: repaySubmitService返回还款记录
        when(repaySubmitService.queryByChannelRepaySerial(channel, channelRepaySerial))
                .thenReturn(expectedBO);

        // When: 调用方法
        RepayRecordBO result = repayRecordService.queryByChannelRepaySerial(channel, channelRepaySerial);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(channel, result.getChannel());
        assertEquals(channelRepaySerial, result.getChannelRepaySerial());
        assertEquals(RepayStatusEnum.SUCCESS, result.getRepayStatus());

        verify(repaySubmitService, times(1)).queryByChannelRepaySerial(channel, channelRepaySerial);
    }

    /**
     * TC10: queryByChannelRepaySerial - 未查询到记录，返回null
     */
    @Test
    public void testQueryByChannelRepaySerial_NoRecordFound_ReturnNull() {
        // Given: 准备测试数据
        String channel = "TEST_CHANNEL";
        String channelRepaySerial = "CHANNEL_REPAY_001";

        // Mock: repaySubmitService返回null
        when(repaySubmitService.queryByChannelRepaySerial(channel, channelRepaySerial))
                .thenReturn(null);

        // When: 调用方法
        RepayRecordBO result = repayRecordService.queryByChannelRepaySerial(channel, channelRepaySerial);

        // Then: 验证结果
        assertNull(result);

        verify(repaySubmitService, times(1)).queryByChannelRepaySerial(channel, channelRepaySerial);
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试用的RepayRecord对象
     */
    private RepayRecord createRepayRecord(Long id, String channelRepaySerial) {
        RepayRecord record = new RepayRecord();
        record.setId(id);
        record.setChannelRepaySerial(channelRepaySerial);
        record.setChannel("TEST_CHANNEL");
        record.setRepayStatus(RepayStatusEnum.SUCCESS);
        return record;
    }
}
