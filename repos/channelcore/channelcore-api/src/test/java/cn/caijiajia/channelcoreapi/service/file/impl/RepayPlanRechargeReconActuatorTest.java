package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.FileTag;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.LendTermSnapshotRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanTermFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendTermSnapshot;
import cn.caijiajia.channelcoreapi.repository.po.LoanTermFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * RepayPlanRechargeReconActuator单元测试
 *
 * @author shaowei.duan
 * @date 2025-06-22
 */
class RepayPlanRechargeReconActuatorTest {

    @InjectMocks
    private RepayPlanRechargeReconActuator repayPlanRechargeReconActuator;

    @Mock
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    @Mock
    private RechargeRecordRepository rechargeRecordRepository;

    @Mock
    private LendRecordRepository lendRecordRepository;

    @Mock
    private LendTermSnapshotRepository lendTermSnapshotRepository;

    @Mock
    private LoanTermFileMapper loanTermFileMapper;

    @Mock
    private LockService lockService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Mock lockService to execute the supplier directly
        when(lockService.lock(anyString(), any())).thenAnswer(invocation -> invocation.getArgument(1, Supplier.class).get());
    }

    /**
     * 测试：converPreNormalDataToNormal - 没有数据时
     */
    @Test
    void testConverPreNormalDataToNormal_NoData() {
        // Arrange
        TradeBatchFile tradeBatchFile = new TradeBatchFile()
                .setBatchNo("BATCH123")
                .setChannel("CHANNEL1");
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();
        RechargeReconFileBO fileBO = new RechargeReconFileBO();

        PageInfo<LoanTermFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.emptyList());

        when(rechargeRecordRepository.findRechargeLoanTermFileByPage(
                eq("BATCH123"), anyString(), eq(1), eq(100000), eq(1), eq(100)))
                .thenReturn(pageInfo);

        // Act
        repayPlanRechargeReconActuator.converPreNormalDataToNormal(fileBO, sharding, tradeBatchFile, 1, 100);

        // Assert
        verify(rechargeRecordRepository, times(1))
                .findRechargeLoanTermFileByPage(anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt());
        verify(loanTermFileMapper, never()).updateByPrimaryKey(any());
        assertEquals(ResponseEnum.SUCCESS.name(), sharding.getContext());
    }

    /**
     * 测试：converPreNormalDataToNormal - LendRecord不存在
     */
    @Test
    void testConverPreNormalDataToNormal_LendRecordNotExist() {
        // Arrange
        TradeBatchFile tradeBatchFile = new TradeBatchFile()
                .setBatchNo("BATCH123")
                .setChannel("CHANNEL1");
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();
        RechargeReconFileBO fileBO = new RechargeReconFileBO();

        LoanTermFile termFile = new LoanTermFile();
        termFile.setId(1L);
        termFile.setOutOrderNo("OUT001");

        PageInfo<LoanTermFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.singletonList(termFile));

        when(rechargeRecordRepository.findRechargeLoanTermFileByPage(
                eq("BATCH123"), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(eq("OUT001"), eq("CHANNEL1")))
                .thenReturn(null);

        // Act
        repayPlanRechargeReconActuator.converPreNormalDataToNormal(fileBO, sharding, tradeBatchFile, 1, 100);

        // Assert
        assertEquals(ResponseEnum.FILE_RECORD_NOT_EXIST.name(), termFile.getCode());
        verify(loanTermFileMapper, times(1)).updateByPrimaryKey(termFile);
        assertEquals(ResponseEnum.SUCCESS.name(), sharding.getContext());
    }

    /**
     * 测试：converPreNormalDataToNormal - 成功更新并填充数据
     */
    @Test
    void testConverPreNormalDataToNormal_SuccessWithFill() {
        // Arrange
        TradeBatchFile tradeBatchFile = new TradeBatchFile()
                .setBatchNo("BATCH123")
                .setChannel("CHANNEL1");
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();
        RechargeReconFileBO fileBO = new RechargeReconFileBO();

        LoanTermFile termFile = new LoanTermFile();
        termFile.setId(1L);
        termFile.setOutOrderNo("OUT001");

        LendRecord lendRecord = new LendRecord();
        lendRecord.setOrderNo("ORDER001");
        lendRecord.setUid("UID001");
        lendRecord.setChannelLoanId("OUT001");
        lendRecord.setStage(3);
        lendRecord.setChannel("CHANNEL1");

        PageInfo<LoanTermFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.singletonList(termFile));

        when(rechargeRecordRepository.findRechargeLoanTermFileByPage(
                eq("BATCH123"), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(eq("OUT001"), eq("CHANNEL1")))
                .thenReturn(lendRecord);

        // Mock for fillMissingTermsFromSnapshot
        when(rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(eq("BATCH123"), eq("OUT001")))
                .thenReturn(Arrays.asList(termFile)); // Only 1 term, but expect 3
        when(lendTermSnapshotRepository.findByChannelOrderNo(eq("CHANNEL1"), eq("OUT001")))
                .thenReturn(createMockSnapshots(3));
        when(loanTermFileMapper.batchInsertonDupkeyUpd(anyList())).thenReturn(2);

        // Act
        repayPlanRechargeReconActuator.converPreNormalDataToNormal(fileBO, sharding, tradeBatchFile, 1, 100);

        // Assert
        assertEquals("BATCH123", termFile.getBatchNo());
        assertEquals("ORDER001", termFile.getBillNo());
        assertEquals("UID001", termFile.getUid());
        assertEquals(ResponseEnum.SUCCESS.name(), termFile.getCode());
        verify(loanTermFileMapper, times(1)).updateByPrimaryKey(termFile);
        verify(loanTermFileMapper, times(1)).batchInsertonDupkeyUpd(anyList());
        assertEquals(ResponseEnum.SUCCESS.name(), sharding.getContext());
    }

    /**
     * 测试：fillMissingTermsFromSnapshot - 分期数据完整，不需要补充
     */
    @Test
    void testFillMissingTermsFromSnapshot_DataComplete() {
        // Arrange
        String batchNo = "BATCH123";
        LendRecord lendRecord = new LendRecord();
        lendRecord.setOrderNo("ORDER001");
        lendRecord.setChannelLoanId("OUT001");
        lendRecord.setStage(3);
        lendRecord.setChannel("CHANNEL1");

        List<LoanTermFile> existingFiles = Arrays.asList(
                new LoanTermFile().setTermNo(1),
                new LoanTermFile().setTermNo(2),
                new LoanTermFile().setTermNo(3)
        );

        when(rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(eq(batchNo), eq("OUT001")))
                .thenReturn(existingFiles);

        // Act - Using reflection to call private method
        try {
            Method method = RepayPlanRechargeReconActuator.class.getDeclaredMethod(
                    "fillMissingTermsFromSnapshot", String.class, LendRecord.class);
            method.setAccessible(true);
            method.invoke(repayPlanRechargeReconActuator, batchNo, lendRecord);
        } catch (Exception e) {
            fail("Failed to invoke private method: " + e.getMessage());
        }

        // Assert
        verify(lendTermSnapshotRepository, never()).findByChannelOrderNo(anyString(), anyString());
        verify(loanTermFileMapper, never()).batchInsertonDupkeyUpd(anyList());
    }

    /**
     * 测试：fillMissingTermsFromSnapshot - 分期数据不完整，从快照补充
     */
    @Test
    void testFillMissingTermsFromSnapshot_DataIncomplete() {
        // Arrange
        String batchNo = "BATCH123";
        LendRecord lendRecord = new LendRecord();
        lendRecord.setOrderNo("ORDER001");
        lendRecord.setUid("UID001");
        lendRecord.setChannelLoanId("OUT001");
        lendRecord.setStage(3);
        lendRecord.setChannel("CHANNEL1");

        List<LoanTermFile> existingFiles = Collections.singletonList(
                new LoanTermFile().setTermNo(1)
        );

        List<LendTermSnapshot> snapshots = createMockSnapshots(3);

        when(rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(eq(batchNo), eq("OUT001")))
                .thenReturn(existingFiles);
        when(lendTermSnapshotRepository.findByChannelOrderNo(eq("CHANNEL1"), eq("OUT001")))
                .thenReturn(snapshots);
        when(loanTermFileMapper.batchInsertonDupkeyUpd(anyList())).thenReturn(3);

        // Act - Using reflection to call private method
        try {
            Method method = RepayPlanRechargeReconActuator.class.getDeclaredMethod(
                    "fillMissingTermsFromSnapshot", String.class, LendRecord.class);
            method.setAccessible(true);
            method.invoke(repayPlanRechargeReconActuator, batchNo, lendRecord);
        } catch (Exception e) {
            fail("Failed to invoke private method: " + e.getMessage());
        }

        // Assert
        verify(lendTermSnapshotRepository, times(1)).findByChannelOrderNo(eq("CHANNEL1"), eq("OUT001"));
        verify(loanTermFileMapper, times(1)).batchInsertonDupkeyUpd(argThat(list -> {
            List<LoanTermFile> files = (List<LoanTermFile>) list;
            return files.size() == 3 &&
                    files.stream().allMatch(f -> FileTag.LEND_SNAPSHOT.getCode().equals(f.getFileTag()));
        }));
    }

    /**
     * 测试：fillMissingTermsFromSnapshot - 快照不存在
     */
    @Test
    void testFillMissingTermsFromSnapshot_SnapshotNotFound() {
        // Arrange
        String batchNo = "BATCH123";
        LendRecord lendRecord = new LendRecord();
        lendRecord.setOrderNo("ORDER001");
        lendRecord.setChannelLoanId("OUT001");
        lendRecord.setStage(3);
        lendRecord.setChannel("CHANNEL1");

        List<LoanTermFile> existingFiles = Collections.singletonList(
                new LoanTermFile().setTermNo(1)
        );

        when(rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(eq(batchNo), eq("OUT001")))
                .thenReturn(existingFiles);
        when(lendTermSnapshotRepository.findByChannelOrderNo(eq("CHANNEL1"), eq("OUT001")))
                .thenReturn(Collections.emptyList());

        // Act - Using reflection to call private method
        try {
            Method method = RepayPlanRechargeReconActuator.class.getDeclaredMethod(
                    "fillMissingTermsFromSnapshot", String.class, LendRecord.class);
            method.setAccessible(true);
            method.invoke(repayPlanRechargeReconActuator, batchNo, lendRecord);
        } catch (Exception e) {
            fail("Failed to invoke private method: " + e.getMessage());
        }

        // Assert
        verify(lendTermSnapshotRepository, times(1)).findByChannelOrderNo(eq("CHANNEL1"), eq("OUT001"));
        verify(loanTermFileMapper, never()).batchInsertonDupkeyUpd(anyList());
    }

    /**
     * 测试：fillMissingTermsFromSnapshot - Stage无效
     */
    @Test
    void testFillMissingTermsFromSnapshot_InvalidStage() {
        // Arrange
        String batchNo = "BATCH123";
        LendRecord lendRecord = new LendRecord();
        lendRecord.setOrderNo("ORDER001");
        lendRecord.setChannelLoanId("OUT001");
        lendRecord.setStage(null); // Invalid stage
        lendRecord.setChannel("CHANNEL1");

        when(rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(eq(batchNo), eq("OUT001")))
                .thenReturn(Collections.emptyList());

        // Act - Using reflection to call private method
        try {
            Method method = RepayPlanRechargeReconActuator.class.getDeclaredMethod(
                    "fillMissingTermsFromSnapshot", String.class, LendRecord.class);
            method.setAccessible(true);
            method.invoke(repayPlanRechargeReconActuator, batchNo, lendRecord);
        } catch (Exception e) {
            fail("Failed to invoke private method: " + e.getMessage());
        }

        // Assert
        verify(lendTermSnapshotRepository, never()).findByChannelOrderNo(anyString(), anyString());
        verify(loanTermFileMapper, never()).batchInsertonDupkeyUpd(anyList());
    }

    /**
     * 测试：convertSnapshotToLoanTermFile - 正确转换
     */
    @Test
    void testConvertSnapshotToLoanTermFile() {
        // Arrange
        String batchNo = "BATCH123";
        LendRecord lendRecord = new LendRecord();
        lendRecord.setOrderNo("ORDER001");
        lendRecord.setUid("UID001");
        lendRecord.setChannelLoanId("OUT001");

        LendTermSnapshot snapshot = new LendTermSnapshot();
        snapshot.setTermNo(1);
        snapshot.setPmtDueDate(LocalDate.of(2025, 7, 1));
        snapshot.setSchdTotalPrin(10000);
        snapshot.setSchdTotalInt(500);
        snapshot.setSchdTotalGuarFee(100);
        snapshot.setSchdTotalPen(0);
        snapshot.setSchdTotalPreFee(0);
        snapshot.setInterestRate(BigDecimal.valueOf(0.05));

        // Act - Using reflection to call private method
        LoanTermFile result = null;
        try {
            Method method = RepayPlanRechargeReconActuator.class.getDeclaredMethod(
                    "convertSnapshotToLoanTermFile", LendTermSnapshot.class, String.class, LendRecord.class);
            method.setAccessible(true);
            result = (LoanTermFile) method.invoke(repayPlanRechargeReconActuator, snapshot, batchNo, lendRecord);
        } catch (Exception e) {
            fail("Failed to invoke private method: " + e.getMessage());
        }

        // Assert
        assertNotNull(result);
        assertEquals(batchNo, result.getBatchNo());
        assertEquals("OUT001", result.getOutOrderNo());
        assertEquals("ORDER001", result.getBillNo());
        assertEquals("UID001", result.getUid());
        assertEquals(1, result.getTermNo());
        assertEquals(LocalDate.of(2025, 7, 1), result.getPmtDueDate());
        assertEquals(10000, result.getSchdTotalPrin());
        assertEquals(500, result.getSchdTotalInt());
        assertEquals(100, result.getSchdTotalGuarFee());
        assertEquals(0, result.getSchdTotalPen());
        assertEquals(0, result.getSchdTotalPreFee());
        assertEquals(BigDecimal.valueOf(0.05), result.getInterestRate());
        assertEquals(ResponseEnum.SUCCESS.name(), result.getCode());
        assertEquals(FileTag.LEND_SNAPSHOT.getCode(), result.getFileTag());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
    }

    /**
     * 测试：分布式锁是否被正确调用
     */
    @Test
    void testDistributedLockUsage() {
        // Arrange
        String batchNo = "BATCH123";
        LendRecord lendRecord = new LendRecord();
        lendRecord.setOrderNo("ORDER001");
        lendRecord.setChannelLoanId("OUT001");
        lendRecord.setStage(3);
        lendRecord.setChannel("CHANNEL1");

        List<LoanTermFile> existingFiles = Collections.singletonList(
                new LoanTermFile().setTermNo(1)
        );

        when(rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(eq(batchNo), eq("OUT001")))
                .thenReturn(existingFiles);
        when(lendTermSnapshotRepository.findByChannelOrderNo(eq("CHANNEL1"), eq("OUT001")))
                .thenReturn(createMockSnapshots(3));

        // Act - Using reflection to call private method
        try {
            Method method = RepayPlanRechargeReconActuator.class.getDeclaredMethod(
                    "fillMissingTermsFromSnapshot", String.class, LendRecord.class);
            method.setAccessible(true);
            method.invoke(repayPlanRechargeReconActuator, batchNo, lendRecord);
        } catch (Exception e) {
            fail("Failed to invoke private method: " + e.getMessage());
        }

        // Assert - 验证锁服务被调用
        verify(lockService, times(1)).lock(
                argThat(key -> key.contains("FILL_TERM_SNAPSHOT") && key.contains(batchNo) && key.contains("OUT001")),
                any()
        );
    }

    /**
     * 辅助方法：创建模拟的快照数据
     */
    private List<LendTermSnapshot> createMockSnapshots(int count) {
        List<LendTermSnapshot> snapshots = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            LendTermSnapshot snapshot = new LendTermSnapshot();
            snapshot.setTermNo(i);
            snapshot.setPmtDueDate(LocalDate.of(2025, 6 + i, 1));
            snapshot.setSchdTotalPrin(10000);
            snapshot.setSchdTotalInt(500);
            snapshot.setSchdTotalGuarFee(100);
            snapshot.setSchdTotalPen(0);
            snapshot.setSchdTotalPreFee(0);
            snapshot.setInterestRate(BigDecimal.valueOf(0.05));
            snapshots.add(snapshot);
        }
        return snapshots;
    }
}