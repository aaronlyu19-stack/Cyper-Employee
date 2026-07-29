package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanRepayDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class RepayRechargeReconActuatorTest {

    @InjectMocks
    private RepayRechargeReconActuator repayRechargeReconActuator;

    @Mock
    private RechargeRecordRepository rechargeRecordRepository;

    @Mock
    private LendRecordRepository lendRecordRepository;

    @Mock
    private LoanRepayDetailFileMapper loanRepayDetailFileMapper;

    @Mock
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    @Mock
    private RepayRecordRepository repayRecordRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试：没有数据时，不执行任何操作
     */
    @Test
    void testConverPreNormalDataToNormal_NoData() {
        TradeBatchFile tradeBatchFile = new TradeBatchFile().setBatchNo("BATCH123").setChannel("CHANNEL1");
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        PageInfo<LoanRepayDetailFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.emptyList());
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanRepayFileByPage(
                eq("BATCH123"), anyString(), eq(1), eq(1000), anyInt(), anyInt()))
                .thenReturn(pageInfo);

        repayRechargeReconActuator.converPreNormalDataToNormal(new RechargeReconFileBO(), sharding, tradeBatchFile, 1, 1000);

        verify(rechargeRecordRepository, times(1)).findRechargeLoanRepayFileByPage(any(), any(), anyInt(), anyInt(), anyInt(), anyInt());
    }

    /**
     * 测试：单页数据，找不到 LendRecord
     */
    @Test
    void testConverPreNormalDataToNormal_SinglePage_NoLendRecord() {
        TradeBatchFile tradeBatchFile = new TradeBatchFile().setBatchNo("BATCH123").setChannel("CHANNEL1");
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        LoanRepayDetailFile detail = new LoanRepayDetailFile().setId(1L).setBillNo("LOAN123");

        PageInfo<LoanRepayDetailFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.singletonList(detail));
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanRepayFileByPage(eq("BATCH123"), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(eq("LOAN123"), eq("CHANNEL1"))).thenReturn(null);

        repayRechargeReconActuator.converPreNormalDataToNormal(new RechargeReconFileBO(), sharding, tradeBatchFile, 1, 1000);

        assertEquals(ResponseEnum.FILE_RECORD_NOT_EXIST.name(), detail.getCode());
        verify(loanRepayDetailFileMapper, times(1)).updateByPrimaryKey(detail);
        verify(tradeBatchDetailFileRepository, times(1)).update(sharding);
    }

    /**
     * 测试：单页数据，找到 LendRecord
     */
    @Test
    void testConverPreNormalDataToNormal_SinglePage_WithLendRecord() {
        TradeBatchFile tradeBatchFile = new TradeBatchFile().setBatchNo("BATCH123").setChannel("CHANNEL1");
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        LoanRepayDetailFile detail = new LoanRepayDetailFile().setId(1L).setBillNo("LOAN123");

        LendRecord lendRecord = new LendRecord()
                .setUid("UID123")
                .setOrderNo("ORDER123")
                .setAssetId("ASSET123");

        PageInfo<LoanRepayDetailFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.singletonList(detail));
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanRepayFileByPage(eq("BATCH123"), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(eq("LOAN123"), eq("CHANNEL1"))).thenReturn(lendRecord);

        repayRechargeReconActuator.converPreNormalDataToNormal(new RechargeReconFileBO(), sharding, tradeBatchFile, 1, 1000);

        assertEquals("BATCH123", detail.getBatchNo());
        assertEquals("UID123", detail.getUid());
        assertEquals("ORDER123", detail.getBillNo());
        assertEquals(ResponseEnum.SUCCESS.name(), detail.getCode());
        // 验证新增的 assetId 和 channel 字段
        assertEquals("ASSET123", detail.getAssetId());
        assertEquals("CHANNEL1", detail.getChannel());
        verify(loanRepayDetailFileMapper, times(1)).updateByPrimaryKey(detail);
        verify(tradeBatchDetailFileRepository, times(1)).update(sharding);
    }

    /**
     * 测试：多页数据，混合存在 LendRecord 和 不存在的情况
     */
    @Test
    void testConverPreNormalDataToNormal_MultiPage_Mixed() {
        TradeBatchFile tradeBatchFile = new TradeBatchFile().setBatchNo("BATCH123").setChannel("CHANNEL1");
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        LoanRepayDetailFile detail1 = new LoanRepayDetailFile().setId(1L).setBillNo("LOAN123");
        LoanRepayDetailFile detail2 = new LoanRepayDetailFile().setId(2L).setBillNo("LOAN456");

        List<LoanRepayDetailFile> list1 = Arrays.asList(detail1, detail2);

        PageInfo<LoanRepayDetailFile> page1 = new PageInfo<>();
        page1.setList(list1);
        page1.setIsLastPage(false);
        page1.setPageNum(1);

        PageInfo<LoanRepayDetailFile> page2 = new PageInfo<>();
        page2.setList(Collections.singletonList(detail2));
        page2.setIsLastPage(true);
        page2.setPageNum(2);

        when(rechargeRecordRepository.findRechargeLoanRepayFileByPage(eq("BATCH123"), anyString(), eq(1), anyInt(), anyInt(), anyInt()))
                .thenReturn(page1);
        when(rechargeRecordRepository.findRechargeLoanRepayFileByPage(eq("BATCH123"), anyString(), eq(2), anyInt(), anyInt(), anyInt()))
                .thenReturn(page2);

        when(lendRecordRepository.queryByChannelLoanIdAndChannel(eq("LOAN123"), eq("CHANNEL1"))).thenReturn(null);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(eq("LOAN456"), eq("CHANNEL1"))).thenReturn(new LendRecord().setUid("UID456").setOrderNo("ORDER456"));

        repayRechargeReconActuator.converPreNormalDataToNormal(new RechargeReconFileBO(), sharding, tradeBatchFile, 1, 1000);

        // 第一页
        assertEquals(ResponseEnum.FILE_RECORD_NOT_EXIST.name(), detail1.getCode());
        // 第二页
        assertEquals("BATCH123", detail2.getBatchNo());
        assertEquals("UID456", detail2.getUid());
        assertEquals("ORDER456", detail2.getBillNo());
        assertEquals(ResponseEnum.FILE_RECORD_NOT_EXIST.name(), detail2.getCode());

        verify(loanRepayDetailFileMapper, times(3)).updateByPrimaryKey(any());
        verify(tradeBatchDetailFileRepository, times(1)).update(sharding);
    }

    /**
     * 测试增加代偿字段逻辑
     */
    @Test
    void testConverPreNormalDataToNormal_WithIsCompensate() {
        TradeBatchFile tradeBatchFile = new TradeBatchFile()
                .setBatchNo("BATCH_ISCOMP")
                .setChannel("CHANNEL_X");

        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        LoanRepayDetailFile detail = new LoanRepayDetailFile()
                .setId(99L)
                .setBillNo("LOAN999")
                .setIsCompensate("Y");

        LendRecord lendRecord = new LendRecord()
                .setUid("UID999")
                .setOrderNo("ORDER999")
                .setAssetId("ASSET999");

        PageInfo<LoanRepayDetailFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.singletonList(detail));
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanRepayFileByPage(
                eq("BATCH_ISCOMP"), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(eq("LOAN999"), eq("CHANNEL_X")))
                .thenReturn(lendRecord);

        repayRechargeReconActuator.converPreNormalDataToNormal(
                new RechargeReconFileBO(), sharding, tradeBatchFile, 1, 1000);

        assertEquals("BATCH_ISCOMP", detail.getBatchNo());
        assertEquals("UID999", detail.getUid());
        assertEquals("ORDER999", detail.getBillNo());
        assertEquals(ResponseEnum.SUCCESS.name(), detail.getCode());
        // 验证新增的 assetId 和 channel 字段
        assertEquals("ASSET999", detail.getAssetId());
        assertEquals("CHANNEL_X", detail.getChannel());

        assertTrue("Y".equals(detail.getIsCompensate()));

        verify(loanRepayDetailFileMapper, times(1)).updateByPrimaryKey(detail);
        verify(tradeBatchDetailFileRepository, times(1)).update(sharding);
    }

    /**
     * 测试 checkRepayAmount：RD_JSYH 渠道，还款金额不匹配，校验失败
     */
    @Test
    void testCheckRepayAmount_RdJsyhChannel_AmountMismatch() {
        TradeBatchFile tradeBatchFile = new TradeBatchFile()
                .setBatchNo("BATCH004")
                .setChannel("RD_JSYH");

        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        LoanRepayDetailFile detail = new LoanRepayDetailFile()
                .setId(4L)
                .setBillNo("LOAN999")
                .setRepaySerialNo("SERIAL004")
                .setRepayAmount(40000);

        LendRecord lendRecord = new LendRecord()
                .setUid("UID999")
                .setOrderNo("ORDER999");

        RepayRecord repayRecord1 = new RepayRecord()
                .setRepayAmount(20000);
        RepayRecord repayRecord2 = new RepayRecord()
                .setRepayAmount(15000);

        List<RepayRecord> repayRecordList = Arrays.asList(repayRecord1, repayRecord2);

        LoanRepayDetailFile detailFile1 = new LoanRepayDetailFile()
                .setRepayAmount(25001);
        LoanRepayDetailFile detailFile2 = new LoanRepayDetailFile()
                .setRepayAmount(10000);

        List<LoanRepayDetailFile> detailFileList = Arrays.asList(detailFile1, detailFile2);

        PageInfo<LoanRepayDetailFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.singletonList(detail));
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanRepayFileByPage(
                eq("BATCH004"), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(eq("LOAN999"), eq("RD_JSYH")))
                .thenReturn(lendRecord);
        when(repayRecordRepository.queryListByChannelSerialAndChannel(eq("RD_JSYH"), eq("SERIAL004")))
                .thenReturn(repayRecordList);
        when(loanRepayDetailFileMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(detailFileList);

        repayRechargeReconActuator.converPreNormalDataToNormal(
                new RechargeReconFileBO(), sharding, tradeBatchFile, 1, 1000);

        assertEquals(ResponseEnum.FILE_REPAY_AMOUNT_ERROR.name(), detail.getCode());
        verify(repayRecordRepository, times(1)).queryListByChannelSerialAndChannel(eq("RD_JSYH"), eq("SERIAL004"));
        verify(loanRepayDetailFileMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(loanRepayDetailFileMapper, times(1)).updateByPrimaryKey(detail);
    }

    /**
     * 测试 checkRepayAmount：RD_JSYH 渠道，多笔还款记录，金额校验通过
     */
    @Test
    void testCheckRepayAmount_RdJsyhChannel_MultipleRecords_AmountMatch() {
        TradeBatchFile tradeBatchFile = new TradeBatchFile()
                .setBatchNo("BATCH005")
                .setChannel("RD_JSYH");

        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        LoanRepayDetailFile detail = new LoanRepayDetailFile()
                .setId(5L)
                .setBillNo("LOAN888")
                .setRepaySerialNo("SERIAL005")
                .setRepayAmount(50000);

        LendRecord lendRecord = new LendRecord()
                .setUid("UID888")
                .setOrderNo("ORDER888");

        RepayRecord repayRecord1 = new RepayRecord()
                .setRepayAmount(10000);
        RepayRecord repayRecord2 = new RepayRecord()
                .setRepayAmount(15000);
        RepayRecord repayRecord3 = new RepayRecord()
                .setRepayAmount(25000);

        List<RepayRecord> repayRecordList = Arrays.asList(repayRecord1, repayRecord2, repayRecord3);

        LoanRepayDetailFile detailFile1 = new LoanRepayDetailFile()
                .setRepayAmount(20000);
        LoanRepayDetailFile detailFile2 = new LoanRepayDetailFile()
                .setRepayAmount(30000);

        List<LoanRepayDetailFile> detailFileList = Arrays.asList(detailFile1, detailFile2);

        PageInfo<LoanRepayDetailFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.singletonList(detail));
        pageInfo.setIsLastPage(true);

        when(rechargeRecordRepository.findRechargeLoanRepayFileByPage(
                eq("BATCH005"), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);
        when(lendRecordRepository.queryByChannelLoanIdAndChannel(eq("LOAN888"), eq("RD_JSYH")))
                .thenReturn(lendRecord);
        when(repayRecordRepository.queryListByChannelSerialAndChannel(eq("RD_JSYH"), eq("SERIAL005")))
                .thenReturn(repayRecordList);
        when(loanRepayDetailFileMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(detailFileList);

        repayRechargeReconActuator.converPreNormalDataToNormal(
                new RechargeReconFileBO(), sharding, tradeBatchFile, 1, 1000);

        assertEquals(ResponseEnum.SUCCESS.name(), detail.getCode());
        verify(repayRecordRepository, times(1)).queryListByChannelSerialAndChannel(eq("RD_JSYH"), eq("SERIAL005"));
        verify(loanRepayDetailFileMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(loanRepayDetailFileMapper, times(1)).updateByPrimaryKey(detail);
    }
}
