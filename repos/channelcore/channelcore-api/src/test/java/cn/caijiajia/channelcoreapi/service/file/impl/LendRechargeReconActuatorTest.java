package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanLendFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LoanLendFile;
import cn.caijiajia.channelcoreapi.repository.po.LoanTermFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class LendRechargeReconActuatorTest {

    @InjectMocks
    private LendRechargeReconActuator lendRechargeReconActuator;

    @Mock
    private RechargeRecordRepository rechargeRecordRepository;

    @Mock
    private LendRecordRepository lendRecordRepository;

    @Mock
    private LoanLendFileMapper loanLendFileMapper;

    @Mock
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testConverPreNormalDataToNormal_LendRecordNotExist() {
        // Arrange
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo("batch1");
        tradeBatchFile.setChannel("channel1");

        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        RechargeReconFileBO fileBO = new RechargeReconFileBO();

        List<LoanLendFile> loanLendList = new ArrayList<>();
        LoanLendFile loanLendFile = new LoanLendFile();
        loanLendFile.setId(1L);
        loanLendFile.setOutOrderNo("out1");
        loanLendList.add(loanLendFile);

        PageInfo<LoanLendFile> pageInfo = new PageInfo<>(loanLendList);
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);

        when(lendRecordRepository.queryByChannelLoanIdAndChannel(anyString(), anyString())).thenReturn(null);

        // Act
        lendRechargeReconActuator.converPreNormalDataToNormal(fileBO, sharding, tradeBatchFile, 0, 100);

        // Assert
        assertEquals(ResponseEnum.FILE_RECORD_NOT_EXIST.name(), loanLendFile.getCode());
        verify(loanLendFileMapper).updateByPrimaryKey(loanLendFile);
        assertEquals(ResponseEnum.SUCCESS.name(), sharding.getContext());
    }

    @Test
    void testConverPreNormalDataToNormal_TermFileNotExist() {
        // Arrange
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo("batch1");
        tradeBatchFile.setChannel("channel1");

        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        RechargeReconFileBO fileBO = new RechargeReconFileBO();

        List<LoanLendFile> loanLendList = new ArrayList<>();
        LoanLendFile loanLendFile = new LoanLendFile();
        loanLendFile.setId(1L);
        loanLendFile.setOutOrderNo("out1");
        loanLendList.add(loanLendFile);

        PageInfo<LoanLendFile> pageInfo = new PageInfo<>(loanLendList);
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);

        LendRecord lendRecord = new LendRecord();
        lendRecord.setId(1L);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(anyString(), anyString())).thenReturn(lendRecord);

        when(rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(anyString(), anyString())).thenReturn(Collections.emptyList());

        // Act
        lendRechargeReconActuator.converPreNormalDataToNormal(fileBO, sharding, tradeBatchFile, 0, 100);

        // Assert
        assertEquals(ResponseEnum.FILE_TERM_NOT_EXIST.name(), loanLendFile.getCode());
        verify(loanLendFileMapper).updateByPrimaryKey(loanLendFile);
        assertEquals(ResponseEnum.SUCCESS.name(), sharding.getContext());
    }

    @Test
    void testConverPreNormalDataToNormal_AmountNotMatch() {
        // Arrange
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo("batch1");
        tradeBatchFile.setChannel("channel1");

        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        RechargeReconFileBO fileBO = new RechargeReconFileBO();

        List<LoanLendFile> loanLendList = new ArrayList<>();
        LoanLendFile loanLendFile = new LoanLendFile();
        loanLendFile.setId(1L);
        loanLendFile.setOutOrderNo("out1");
        loanLendList.add(loanLendFile);

        PageInfo<LoanLendFile> pageInfo = new PageInfo<>(loanLendList);
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);

        LendRecord lendRecord = new LendRecord();
        lendRecord.setId(1L);
        lendRecord.setAmount(1000);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(anyString(), anyString())).thenReturn(lendRecord);

        LoanTermFile termFile = new LoanTermFile();
        termFile.setId(1L);
        termFile.setSchdTotalPrin(2000); // 不匹配
        when(rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(anyString(), anyString())).thenReturn(Arrays.asList(termFile));

        // Act
        lendRechargeReconActuator.converPreNormalDataToNormal(fileBO, sharding, tradeBatchFile, 0, 100);

        // Assert
        assertEquals(ResponseEnum.FILE_LEND_AMOUNT_ERROR.name(), loanLendFile.getCode());
        verify(loanLendFileMapper).updateByPrimaryKey(loanLendFile);
        assertEquals(ResponseEnum.SUCCESS.name(), sharding.getContext());
    }

    @Test
    void testConverPreNormalDataToNormal_SuccessfulUpdate() {
        // Arrange
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo("batch1");
        tradeBatchFile.setChannel("channel1");

        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        RechargeReconFileBO fileBO = new RechargeReconFileBO();

        List<LoanLendFile> loanLendList = new ArrayList<>();
        LoanLendFile loanLendFile = new LoanLendFile();
        loanLendFile.setId(1L);
        loanLendFile.setOutOrderNo("out1");
        loanLendList.add(loanLendFile);

        PageInfo<LoanLendFile> pageInfo = new PageInfo<>(loanLendList);
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanLendFileByPage(anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);

        LendRecord lendRecord = new LendRecord();
        lendRecord.setId(1L);
        lendRecord.setAmount(1000);
        lendRecord.setStage(12);
        lendRecord.setPurpose("test");
        lendRecord.setBank("bank1");
        lendRecord.setAssetId("asset1");
        lendRecord.setOrderNo("order1");
        lendRecord.setUid("uid1");
        lendRecord.setLendTime(LocalDate.now());
        lendRecord.setLentTime(LocalDateTime.now());
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(anyString(), anyString())).thenReturn(lendRecord);

        LoanTermFile termFile = new LoanTermFile();
        termFile.setId(1L);
        termFile.setSchdTotalPrin(1000);
        termFile.setInterestRate(BigDecimal.valueOf(5.0));
        when(rechargeRecordRepository.findTermByBatchNoAndOutOrderNo(anyString(), anyString())).thenReturn(Arrays.asList(termFile));

        // Act
        lendRechargeReconActuator.converPreNormalDataToNormal(fileBO, sharding, tradeBatchFile, 0, 100);

        // Assert
        assertEquals(ResponseEnum.SUCCESS.name(), loanLendFile.getCode());
        assertNotNull(loanLendFile.getBillNo());
        assertNotNull(loanLendFile.getUid());
        assertNotNull(loanLendFile.getLendDate());
        assertNotNull(loanLendFile.getWithDrawDate());
        assertNotNull(loanLendFile.getRiskIntRate());
        verify(loanLendFileMapper).updateByPrimaryKey(loanLendFile);
        assertEquals(ResponseEnum.SUCCESS.name(), sharding.getContext());
    }
}