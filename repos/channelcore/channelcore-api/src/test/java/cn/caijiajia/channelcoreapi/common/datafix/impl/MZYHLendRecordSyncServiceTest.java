package cn.caijiajia.channelcoreapi.common.datafix.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.datafix.DealStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendStatus;
import cn.caijiajia.channelcoreapi.domain.file.LendRecordSyncBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendLoanedNotifyBO;
import cn.caijiajia.channelcoreapi.repository.DataRepairRecordRepository;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.DataRepairRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LoanLendFile;
import cn.caijiajia.channelcoreapi.service.lend.LendTradeengineService;
import com.github.pagehelper.PageInfo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * MZYHLendRecordSyncService单元测试
 *
 * @author YR
 * @date 2025/12/24
 */
public class MZYHLendRecordSyncServiceTest {

    @InjectMocks
    private MZYHLendRecordSyncService mzyhLendRecordSyncService;

    @Mock
    private RechargeRecordRepository rechargeRecordRepository;

    @Mock
    private LendRecordRepository lendRecordRepository;

    @Mock
    private LendTradeengineService lendTradeengineService;

    @Mock
    private DataRepairRecordRepository dataRepairRecordRepository;

    @Captor
    private ArgumentCaptor<LendLoanedNotifyBO> lendLoanedNotifyBOCaptor;

    @Captor
    private ArgumentCaptor<DataRepairRecord> dataRepairRecordCaptor;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testExecute_WithEmptyBatchNo_ShouldUseDefaultBatchNo() {
        // Arrange
        LendRecordSyncBO syncBO = new LendRecordSyncBO();
        syncBO.setBatchNo("");

        PageInfo<LoanLendFile> emptyPage = new PageInfo<>(Collections.emptyList());
        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), any(), any()))
                .thenReturn(emptyPage);

        // Act
        mzyhLendRecordSyncService.execute(syncBO);

        // Assert
        assertNotNull(syncBO.getBatchNo());
        assertTrue(syncBO.getBatchNo().startsWith("RD_MZYH-"));
        verify(rechargeRecordRepository, atLeastOnce()).findRechargeLoanLendFileByPage(
                anyString(), eq(ResponseEnum.SUCCESS.name()), anyInt(), anyInt(), any(), any());
    }

    @Test
    public void testExecute_WithNullLendRecord_ShouldSkip() {
        // Arrange
        LendRecordSyncBO syncBO = new LendRecordSyncBO();
        syncBO.setBatchNo("RD_MZYH-20251224-0");

        LoanLendFile loanLendFile = createLoanLendFile();
        PageInfo<LoanLendFile> pageInfo = new PageInfo<>(Collections.singletonList(loanLendFile));
        pageInfo.setHasNextPage(false);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), any(), any()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(anyString(), anyString()))
                .thenReturn(null);

        // Act
        mzyhLendRecordSyncService.execute(syncBO);

        // Assert
        verify(lendRecordRepository).queryByChannelLoanIdAndChannel(
                loanLendFile.getOutOrderNo(), loanLendFile.getChannel());
        verify(dataRepairRecordRepository, never()).init(any());
        verify(lendTradeengineService, never()).lendLoanedNotify(any());
    }

    @Test
    public void testExecute_WithSuccessLendRecord_ShouldSkip() {
        // Arrange
        LendRecordSyncBO syncBO = new LendRecordSyncBO();
        syncBO.setBatchNo("RD_MZYH-20251224-0");

        LoanLendFile loanLendFile = createLoanLendFile();
        LendRecord lendRecord = createLendRecord();
        lendRecord.setLoanStatus(LendStatus.SUCCESS);

        PageInfo<LoanLendFile> pageInfo = new PageInfo<>(Collections.singletonList(loanLendFile));
        pageInfo.setHasNextPage(false);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), any(), any()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(anyString(), anyString()))
                .thenReturn(lendRecord);

        // Act
        mzyhLendRecordSyncService.execute(syncBO);

        // Assert
        verify(lendRecordRepository).queryByChannelLoanIdAndChannel(
                loanLendFile.getOutOrderNo(), loanLendFile.getChannel());
        verify(dataRepairRecordRepository, never()).init(any());
        verify(lendTradeengineService, never()).lendLoanedNotify(any());
    }

    @Test
    public void testExecute_SuccessfulSync_ShouldNotifyTeAndUpdateRecord() {
        // Arrange
        LendRecordSyncBO syncBO = new LendRecordSyncBO();
        syncBO.setBatchNo("RD_MZYH-20251224-0");

        LoanLendFile loanLendFile = createLoanLendFile();
        LendRecord lendRecord = createLendRecord();
        lendRecord.setLoanStatus(LendStatus.PROCESSING);

        PageInfo<LoanLendFile> pageInfo = new PageInfo<>(Collections.singletonList(loanLendFile));
        pageInfo.setHasNextPage(false);

        DataRepairRecord dataRepairRecord = new DataRepairRecord();
        dataRepairRecord.setId(1L);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), any(), any()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(anyString(), anyString()))
                .thenReturn(lendRecord);
        when(dataRepairRecordRepository.init(any())).thenReturn(dataRepairRecord);
        when(lendTradeengineService.lendLoanedNotify(any())).thenReturn(true);

        // Act
        mzyhLendRecordSyncService.execute(syncBO);

        // Assert
        verify(dataRepairRecordRepository).init(dataRepairRecordCaptor.capture());
        DataRepairRecord capturedRecord = dataRepairRecordCaptor.getValue();
        assertEquals(syncBO.getBatchNo(), capturedRecord.getBatchNo());
        assertEquals("MZYH_LEND_RECORD_SYNC", capturedRecord.getBizKey());
        assertEquals(lendRecord.getUid(), capturedRecord.getUid());
        assertEquals(loanLendFile.getChannel(), capturedRecord.getChannel());

        verify(lendTradeengineService).lendLoanedNotify(lendLoanedNotifyBOCaptor.capture());
        LendLoanedNotifyBO notifyBO = lendLoanedNotifyBOCaptor.getValue();
        assertEquals(TeLendStatus.LEND_SUCCESS.name(), notifyBO.getLoanStatus());
        assertEquals(loanLendFile.getWithDrawDate(), notifyBO.getLendTime());
        assertEquals(lendRecord.getChannel(), notifyBO.getChannel());
        assertEquals(lendRecord.getChannelLoanId(), notifyBO.getChannelLoanId());
        assertEquals(lendRecord.getLendSerial(), notifyBO.getLendSerial());
        assertEquals(lendRecord.getChannelLendSerial(), notifyBO.getChannelLendSerial());

        verify(dataRepairRecordRepository).update(dataRepairRecord, DealStatus.SUCCESS, null);
    }

    @Test
    public void testExecute_TeNotifyFailed_ShouldRecordFailure() {
        // Arrange
        LendRecordSyncBO syncBO = new LendRecordSyncBO();
        syncBO.setBatchNo("RD_MZYH-20251224-0");

        LoanLendFile loanLendFile = createLoanLendFile();
        LendRecord lendRecord = createLendRecord();
        lendRecord.setLoanStatus(LendStatus.PROCESSING);

        PageInfo<LoanLendFile> pageInfo = new PageInfo<>(Collections.singletonList(loanLendFile));
        pageInfo.setHasNextPage(false);

        DataRepairRecord dataRepairRecord = new DataRepairRecord();
        dataRepairRecord.setId(1L);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), any(), any()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(anyString(), anyString()))
                .thenReturn(lendRecord);
        when(dataRepairRecordRepository.init(any())).thenReturn(dataRepairRecord);
        when(lendTradeengineService.lendLoanedNotify(any())).thenReturn(false);

        // Act
        mzyhLendRecordSyncService.execute(syncBO);

        // Assert
        verify(lendTradeengineService).lendLoanedNotify(any());
        verify(dataRepairRecordRepository).update(eq(dataRepairRecord), eq(DealStatus.FAILED), anyString());
    }

    @Test
    public void testExecute_TeNotifyException_ShouldRecordFailure() {
        // Arrange
        LendRecordSyncBO syncBO = new LendRecordSyncBO();
        syncBO.setBatchNo("RD_MZYH-20251224-0");

        LoanLendFile loanLendFile = createLoanLendFile();
        LendRecord lendRecord = createLendRecord();
        lendRecord.setLoanStatus(LendStatus.PROCESSING);

        PageInfo<LoanLendFile> pageInfo = new PageInfo<>(Collections.singletonList(loanLendFile));
        pageInfo.setHasNextPage(false);

        DataRepairRecord dataRepairRecord = new DataRepairRecord();
        dataRepairRecord.setId(1L);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), any(), any()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(anyString(), anyString()))
                .thenReturn(lendRecord);
        when(dataRepairRecordRepository.init(any())).thenReturn(dataRepairRecord);
        when(lendTradeengineService.lendLoanedNotify(any())).thenThrow(new RuntimeException("TE服务异常"));

        // Act
        mzyhLendRecordSyncService.execute(syncBO);

        // Assert
        verify(lendTradeengineService).lendLoanedNotify(any());
        verify(dataRepairRecordRepository).update(eq(dataRepairRecord), eq(DealStatus.FAILED), contains("TE服务异常"));
    }

    @Test
    public void testExecute_MultiplePages_ShouldProcessAll() {
        // Arrange
        LendRecordSyncBO syncBO = new LendRecordSyncBO();
        syncBO.setBatchNo("RD_MZYH-20251224-0");

        LoanLendFile loanLendFile1 = createLoanLendFile();
        loanLendFile1.setOutOrderNo("order1");
        LoanLendFile loanLendFile2 = createLoanLendFile();
        loanLendFile2.setOutOrderNo("order2");

        PageInfo<LoanLendFile> page1 = new PageInfo<>(Collections.singletonList(loanLendFile1));
        page1.setHasNextPage(true);
        PageInfo<LoanLendFile> page2 = new PageInfo<>(Collections.singletonList(loanLendFile2));
        page2.setHasNextPage(false);

        LendRecord lendRecord1 = createLendRecord();
        lendRecord1.setChannelLoanId("order1");
        lendRecord1.setLoanStatus(LendStatus.PROCESSING);
        LendRecord lendRecord2 = createLendRecord();
        lendRecord2.setChannelLoanId("order2");
        lendRecord2.setLoanStatus(LendStatus.PROCESSING);

        DataRepairRecord dataRepairRecord = new DataRepairRecord();
        dataRepairRecord.setId(1L);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(
                anyString(), anyString(), eq(1), anyInt(), any(), any()))
                .thenReturn(page1);
        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(
                anyString(), anyString(), eq(2), anyInt(), any(), any()))
                .thenReturn(page2);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel("order1", "RD_MZYH"))
                .thenReturn(lendRecord1);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel("order2", "RD_MZYH"))
                .thenReturn(lendRecord2);
        when(dataRepairRecordRepository.init(any())).thenReturn(dataRepairRecord);
        when(lendTradeengineService.lendLoanedNotify(any())).thenReturn(true);

        // Act
        mzyhLendRecordSyncService.execute(syncBO);

        // Assert
        verify(rechargeRecordRepository).findRechargeLoanLendFileByPage(
                anyString(), anyString(), eq(1), anyInt(), any(), any());
        verify(rechargeRecordRepository).findRechargeLoanLendFileByPage(
                anyString(), anyString(), eq(2), anyInt(), any(), any());
        verify(lendTradeengineService, times(2)).lendLoanedNotify(any());
        verify(dataRepairRecordRepository, times(2)).update(eq(dataRepairRecord), eq(DealStatus.SUCCESS), eq(null));
    }

    @Test
    public void testGetBizKey_ShouldReturnCorrectKey() {
        // Act
        String bizKey = mzyhLendRecordSyncService.getBizKey();

        // Assert
        assertEquals("MZYH_LEND_RECORD_SYNC", bizKey);
    }

    @Test
    public void testGetDefaultBatchNo_ShouldReturnCorrectFormat() {
        // Act
        String defaultBatchNo = mzyhLendRecordSyncService.getDefaultBatchNo();

        // Assert
        assertTrue(defaultBatchNo.startsWith("RD_MZYH-"));
        assertTrue(defaultBatchNo.endsWith("-0"));
        // 格式应该是 RD_MZYH-yyyyMMdd-0
        String[] parts = defaultBatchNo.split("-");
        assertEquals(3, parts.length);
        assertEquals("RD_MZYH", parts[0]);
        assertEquals(8, parts[1].length()); // yyyyMMdd 应该是8位
        assertEquals("0", parts[2]);
    }

    // Helper methods
    private LoanLendFile createLoanLendFile() {
        LoanLendFile loanLendFile = new LoanLendFile();
        loanLendFile.setId(1L);
        loanLendFile.setOutOrderNo("TEST_ORDER_NO_001");
        loanLendFile.setChannel("RD_MZYH");
        loanLendFile.setWithDrawDate(LocalDateTime.now());
        loanLendFile.setLoanPrincipal(10000);
        return loanLendFile;
    }

    private LendRecord createLendRecord() {
        LendRecord lendRecord = new LendRecord();
        lendRecord.setId(1L);
        lendRecord.setLendSerial("LEND_SERIAL_001");
        lendRecord.setChannelLendSerial("CHANNEL_LEND_SERIAL_001");
        lendRecord.setChannelLoanId("TEST_ORDER_NO_001");
        lendRecord.setChannel("RD_MZYH");
        lendRecord.setUid("TEST_UID_001");
        lendRecord.setOrderNo("ORDER_NO_001");
        lendRecord.setAmount(10000);
        lendRecord.setLoanStatus(LendStatus.PROCESSING);
        return lendRecord;
    }
}