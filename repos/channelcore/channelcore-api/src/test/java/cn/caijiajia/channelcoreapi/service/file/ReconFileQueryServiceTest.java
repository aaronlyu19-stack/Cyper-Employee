package cn.caijiajia.channelcoreapi.service.file;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.fix.GuaranteeLimitRecoverData;
import cn.caijiajia.channelcoreapi.repository.mapper.ApiTradeBatchFileMapper;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanRepayDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * <pre>
 * ReconFileQueryService单元测试类
 * </pre>
 *
 * @author wangtaotao
 */
class ReconFileQueryServiceTest {

    private static final String CHANNEL = "TEST_CHANNEL";
    private static final String BATCH_NO = "BATCH20250807001";
    private static final Integer SHARDING_TOTAL = 10;
    private static final Integer SHARDING_ITEM = 1;
    private static final Integer LIMIT = 100;
    @Mock
    private ApiTradeBatchFileMapper apiTradeBatchFileMapper;
    @Mock
    private LoanRepayDetailFileMapper loanRepayDetailFileMapper;
    @InjectMocks
    private ReconFileQueryService reconFileQueryService;
    private GuaranteeLimitRecoverData guaranteeLimitRecoverData;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 初始化测试数据
        guaranteeLimitRecoverData = new GuaranteeLimitRecoverData();
        guaranteeLimitRecoverData.setChannel(CHANNEL);
        guaranteeLimitRecoverData.setTradeBatchFileType(TradeBatchFileType.REPAY_FILE);
        guaranteeLimitRecoverData.setShardingTotal(SHARDING_TOTAL);
        guaranteeLimitRecoverData.setShardingItem(SHARDING_ITEM);
        guaranteeLimitRecoverData.setLimit(LIMIT);
    }

    /**
     * TC01: 指定批次号场景 - 正常查询并返回分组数据
     */
    @Test
    void testQueryNeedLimitRecoverData_WithBatchNo_Success() {
        // Given: 指定批次号
        guaranteeLimitRecoverData.setBatchNo(BATCH_NO);

        // Mock: 查询到3条还款明细数据，其中2条是同一个还款流水号
        LoanRepayDetailFile detail1 = createLoanRepayDetailFile(1L, "REPAY001", 10000L);
        LoanRepayDetailFile detail2 = createLoanRepayDetailFile(2L, "REPAY001", 5000L);
        LoanRepayDetailFile detail3 = createLoanRepayDetailFile(3L, "REPAY002", 8000L);
        List<LoanRepayDetailFile> mockDetailFiles = Arrays.asList(detail1, detail2, detail3);

        when(loanRepayDetailFileMapper.queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO))
                .thenReturn(mockDetailFiles);

        // When: 调用查询方法
        Map<String, List<LoanRepayDetailFile>> result = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(2, result.size()); // 2个分组
        assertTrue(result.containsKey("REPAY001"));
        assertTrue(result.containsKey("REPAY002"));
        assertEquals(2, result.get("REPAY001").size()); // REPAY001有2条记录
        assertEquals(1, result.get("REPAY002").size()); // REPAY002有1条记录

        // 验证不查询批处理文件
        verify(apiTradeBatchFileMapper, never()).queryTodayLastSuccessInBatchFile(anyString(), any(TradeBatchFileType.class));
        verify(loanRepayDetailFileMapper, times(1)).queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO);
    }

    /**
     * TC02: 未指定批次号 - 查询当日最近一次成功批处理文件批次号
     */
    @Test
    void testQueryNeedLimitRecoverData_WithoutBatchNo_QueryTodayLastSuccessBatch() {
        // Given: 未指定批次号
        guaranteeLimitRecoverData.setBatchNo(null);

        // Mock: 查询到批处理文件
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo(BATCH_NO);
        when(apiTradeBatchFileMapper.queryTodayLastSuccessInBatchFile(CHANNEL, TradeBatchFileType.REPAY_FILE))
                .thenReturn(tradeBatchFile);

        // Mock: 查询到还款明细数据
        LoanRepayDetailFile detail = createLoanRepayDetailFile(1L, "REPAY001", 10000L);
        List<LoanRepayDetailFile> mockDetailFiles = Collections.singletonList(detail);
        when(loanRepayDetailFileMapper.queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO))
                .thenReturn(mockDetailFiles);

        // When: 调用查询方法
        Map<String, List<LoanRepayDetailFile>> result = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.containsKey("REPAY001"));

        // 验证调用链
        verify(apiTradeBatchFileMapper, times(1)).queryTodayLastSuccessInBatchFile(CHANNEL, TradeBatchFileType.REPAY_FILE);
        verify(loanRepayDetailFileMapper, times(1)).queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO);
    }

    /**
     * TC03: 未指定批次号且未找到批处理文件 - 返回空Map
     */
    @Test
    void testQueryNeedLimitRecoverData_WithoutBatchNoAndNoBatchFileFound_ReturnEmptyMap() {
        // Given: 未指定批次号
        guaranteeLimitRecoverData.setBatchNo(null);

        // Mock: 未查询到批处理文件
        when(apiTradeBatchFileMapper.queryTodayLastSuccessInBatchFile(CHANNEL, TradeBatchFileType.REPAY_FILE))
                .thenReturn(null);

        // When: 调用查询方法
        Map<String, List<LoanRepayDetailFile>> result = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);

        // Then: 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty()); // 返回空Map

        // 验证不再查询还款明细
        verify(apiTradeBatchFileMapper, times(1)).queryTodayLastSuccessInBatchFile(CHANNEL, TradeBatchFileType.REPAY_FILE);
        verify(loanRepayDetailFileMapper, never()).queryNeedLimitRecoverData(anyInt(), anyInt(), anyInt(), anyString());
    }

    /**
     * TC04: 批次号为空字符串 - 返回空Map
     */
    @Test
    void testQueryNeedLimitRecoverData_BatchNoIsBlank_ReturnEmptyMap() {
        // Given: 批次号为空字符串
        guaranteeLimitRecoverData.setBatchNo("   ");

        // Mock: 未查询到批处理文件
        when(apiTradeBatchFileMapper.queryTodayLastSuccessInBatchFile(CHANNEL, TradeBatchFileType.REPAY_FILE))
                .thenReturn(null);

        // When: 调用查询方法
        Map<String, List<LoanRepayDetailFile>> result = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);

        // Then: 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证需要查询批处理文件（因为批次号是空白字符串）
        verify(apiTradeBatchFileMapper, times(1)).queryTodayLastSuccessInBatchFile(CHANNEL, TradeBatchFileType.REPAY_FILE);
        verify(loanRepayDetailFileMapper, never()).queryNeedLimitRecoverData(anyInt(), anyInt(), anyInt(), anyString());
    }

    /**
     * TC05: 未查询到还款明细数据 - 返回空Map
     */
    @Test
    void testQueryNeedLimitRecoverData_NoRepayDetailFilesFound_ReturnEmptyMap() {
        // Given: 指定批次号
        guaranteeLimitRecoverData.setBatchNo(BATCH_NO);

        // Mock: 未查询到还款明细数据
        when(loanRepayDetailFileMapper.queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO))
                .thenReturn(Collections.emptyList());

        // When: 调用查询方法
        Map<String, List<LoanRepayDetailFile>> result = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);

        // Then: 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(loanRepayDetailFileMapper, times(1)).queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO);
    }

    /**
     * TC06: 查询到还款明细数据为null - 返回空Map
     */
    @Test
    void testQueryNeedLimitRecoverData_RepayDetailFilesIsNull_ReturnEmptyMap() {
        // Given: 指定批次号
        guaranteeLimitRecoverData.setBatchNo(BATCH_NO);

        // Mock: 查询还款明细数据返回null
        when(loanRepayDetailFileMapper.queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO))
                .thenReturn(null);

        // When: 调用查询方法
        Map<String, List<LoanRepayDetailFile>> result = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);

        // Then: 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(loanRepayDetailFileMapper, times(1)).queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO);
    }

    /**
     * TC07: 所有还款明细数据都属于同一个还款流水号 - 返回单一分组
     */
    @Test
    void testQueryNeedLimitRecoverData_AllDetailFilesHaveSameRepaySerial_ReturnSingleGroup() {
        // Given: 指定批次号
        guaranteeLimitRecoverData.setBatchNo(BATCH_NO);

        // Mock: 查询到3条还款明细数据，都是同一个还款流水号
        LoanRepayDetailFile detail1 = createLoanRepayDetailFile(1L, "REPAY001", 10000L);
        LoanRepayDetailFile detail2 = createLoanRepayDetailFile(2L, "REPAY001", 5000L);
        LoanRepayDetailFile detail3 = createLoanRepayDetailFile(3L, "REPAY001", 3000L);
        List<LoanRepayDetailFile> mockDetailFiles = Arrays.asList(detail1, detail2, detail3);

        when(loanRepayDetailFileMapper.queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO))
                .thenReturn(mockDetailFiles);

        // When: 调用查询方法
        Map<String, List<LoanRepayDetailFile>> result = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(1, result.size()); // 只有1个分组
        assertTrue(result.containsKey("REPAY001"));
        assertEquals(3, result.get("REPAY001").size()); // 该分组有3条记录

        verify(loanRepayDetailFileMapper, times(1)).queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO);
    }

    /**
     * TC08: 大量还款明细数据且都不同还款流水号 - 正确分组
     */
    @Test
    void testQueryNeedLimitRecoverData_MultipleDetailFilesWithDifferentRepaySerials_CorrectGrouping() {
        // Given: 指定批次号
        guaranteeLimitRecoverData.setBatchNo(BATCH_NO);

        // Mock: 查询到5条还款明细数据，5个不同的还款流水号
        List<LoanRepayDetailFile> mockDetailFiles = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            mockDetailFiles.add(createLoanRepayDetailFile((long) i, "REPAY00" + i, 10000L * i));
        }

        when(loanRepayDetailFileMapper.queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO))
                .thenReturn(mockDetailFiles);

        // When: 调用查询方法
        Map<String, List<LoanRepayDetailFile>> result = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(5, result.size()); // 5个分组
        for (int i = 1; i <= 5; i++) {
            String repaySerial = "REPAY00" + i;
            assertTrue(result.containsKey(repaySerial));
            assertEquals(1, result.get(repaySerial).size()); // 每个分组有1条记录
            assertEquals(repaySerial, result.get(repaySerial).get(0).getRepaySerialNo());
        }

        verify(loanRepayDetailFileMapper, times(1)).queryNeedLimitRecoverData(SHARDING_TOTAL, SHARDING_ITEM, LIMIT, BATCH_NO);
    }

    /**
     * TC09: 分片参数为null - 正常查询
     */
    @Test
    void testQueryNeedLimitRecoverData_ShardingParamsIsNull_Success() {
        // Given: 分片参数为null
        guaranteeLimitRecoverData.setBatchNo(BATCH_NO);
        guaranteeLimitRecoverData.setShardingTotal(null);
        guaranteeLimitRecoverData.setShardingItem(null);

        // Mock: 查询到还款明细数据
        LoanRepayDetailFile detail = createLoanRepayDetailFile(1L, "REPAY001", 10000L);
        List<LoanRepayDetailFile> mockDetailFiles = Collections.singletonList(detail);
        when(loanRepayDetailFileMapper.queryNeedLimitRecoverData(null, null, LIMIT, BATCH_NO))
                .thenReturn(mockDetailFiles);

        // When: 调用查询方法
        Map<String, List<LoanRepayDetailFile>> result = reconFileQueryService.queryNeedLimitRecoverData(guaranteeLimitRecoverData);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.containsKey("REPAY001"));

        verify(loanRepayDetailFileMapper, times(1)).queryNeedLimitRecoverData(null, null, LIMIT, BATCH_NO);
    }

    /**
     * 创建测试用的LoanRepayDetailFile对象
     */
    private LoanRepayDetailFile createLoanRepayDetailFile(Long id, String repaySerialNo, Long repayPrin) {
        LoanRepayDetailFile file = new LoanRepayDetailFile();
        file.setId(id);
        file.setBatchNo(BATCH_NO);
        file.setRepaySerialNo(repaySerialNo);
        file.setUid("TEST_UID_" + id);
        file.setBillNo("BILL_" + id);
        file.setRepayAmount(Math.toIntExact(repayPrin));
        file.setRepayPrin(Math.toIntExact(repayPrin));
        file.setRepayInt(0);
        file.setRepayGuarfee(0);
        file.setRepayPen(0);
        file.setRepayPreFee(0);
        return file;
    }
}