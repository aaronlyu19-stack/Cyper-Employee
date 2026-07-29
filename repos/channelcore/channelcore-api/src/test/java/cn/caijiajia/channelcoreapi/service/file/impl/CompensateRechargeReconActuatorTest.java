package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.CompensateFileType;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanCompensateDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LoanCompensateDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.file.OssService;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.hutool.core.io.IoUtil;
import com.github.pagehelper.PageInfo;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * <p>
 * Copyright (C) 2025/10/16 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/10/16 11:51
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 代偿文件解析器测试
 * @datetime 2025/10/16 11:51
 **/
@RunWith(MockitoJUnitRunner.class)
public class CompensateRechargeReconActuatorTest {

    @InjectMocks
    private CompensateRechargeReconActuator actuator;

    @Mock
    private LoanCompensateDetailFileMapper loanCompensateDetailFileMapper;

    @Mock
    private RechargeRecordRepository rechargeRecordRepository;

    @Mock
    private OssService ossService;

    @Mock
    private ReconFileService reconFileService;

    @Mock
    private LendRecordRepository lendRecordRepository;

    @Mock
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Test insertOrUpd method - 正常情况测试
     */
    @Test
    public void testInsertOrUpd_Normal() {
        // Given
        List<LoanCompensateDetailFile> fileList = new ArrayList<>();
        LoanCompensateDetailFile file = new LoanCompensateDetailFile();
        fileList.add(file);
        when(loanCompensateDetailFileMapper.batchInsertonDupkeyUpd(fileList)).thenReturn(1);

        // When
        int result = actuator.insertOrUpd(fileList);

        // Then
        assertEquals(1, result);
        verify(loanCompensateDetailFileMapper).batchInsertonDupkeyUpd(fileList);
    }

    /**
     * Test insertOrUpd method - 空列表测试
     */
    @Test
    public void testInsertOrUpd_EmptyList() {
        // Given
        List<LoanCompensateDetailFile> fileList = new ArrayList<>();
        when(loanCompensateDetailFileMapper.batchInsertonDupkeyUpd(fileList)).thenReturn(0);

        // When
        int result = actuator.insertOrUpd(fileList);

        // Then
        assertEquals(0, result);
        verify(loanCompensateDetailFileMapper).batchInsertonDupkeyUpd(fileList);
    }

    /**
     * Test converPreNormalDataToNormal method - 正常流程测试
     */
    @Test
    public void testConverPreNormalDataToNormal_Normal() {
        // Given
        RechargeReconFileBO rechargeRecordFileBO = new RechargeReconFileBO();
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo("batch123");
        tradeBatchFile.setChannel("channel123");
        int startLine = 1;
        int endLine = 100;

        // Mock分页查询结果
        LoanCompensateDetailFile detailFile = new LoanCompensateDetailFile();
        detailFile.setBillNo("bill123");
        detailFile.setTermNo(null); // 需要从其他地方获取termNo

        PageInfo<LoanCompensateDetailFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Arrays.asList(detailFile));

        when(rechargeRecordRepository.findRechargeCompensateDetailFileByPage(
                "batch123", CompensateFileType.LOAN.name(), TradeBatchFileStatus.INIT.name(), 1, 100000, 1, 100))
                .thenReturn(pageInfo);

        // Mock termNo查询
        LoanCompensateDetailFile termDetail = new LoanCompensateDetailFile();
        termDetail.setBillNo("bill123");
        termDetail.setTermNo(1);
        when(rechargeRecordRepository.findCompensateByTypeAndBillNos("batch123", CompensateFileType.TERM.name(), Arrays.asList("bill123")))
                .thenReturn(Arrays.asList(termDetail));

        // Mock lendRecord查询
        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid("uid123");
        lendRecord.setOrderNo("order123");
        lendRecord.setAssetId("asset123");  // 设置 assetId
        when(lendRecordRepository.queryByChannelLoanIdAndChannel("bill123", "channel123"))
                .thenReturn(lendRecord);

        // When
        actuator.converPreNormalDataToNormal(rechargeRecordFileBO, sharding, tradeBatchFile, startLine, endLine);

        // Then - 验证新增字段是否被正确设置
        ArgumentCaptor<LoanCompensateDetailFile> captor = ArgumentCaptor.forClass(LoanCompensateDetailFile.class);
        verify(loanCompensateDetailFileMapper).updateByPrimaryKey(captor.capture());

        LoanCompensateDetailFile updatedFile = captor.getValue();
        assertEquals("batch123", updatedFile.getBatchNo());
        assertEquals("uid123", updatedFile.getUid());
        assertEquals("order123", updatedFile.getBillNo());
        assertEquals("asset123", updatedFile.getAssetId());  // 验证 assetId
        assertEquals("channel123", updatedFile.getChannel());  // 验证 channel
        assertEquals(ResponseEnum.SUCCESS.name(), updatedFile.getCode());
        assertEquals(Integer.valueOf(1), updatedFile.getTermNo());

        verify(tradeBatchDetailFileRepository).update(sharding);
    }

    /**
     * Test converPreNormalDataToNormal method - 空数据测试
     */
    @Test
    public void testConverPreNormalDataToNormal_EmptyData() {
        // Given
        RechargeReconFileBO rechargeRecordFileBO = new RechargeReconFileBO();
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo("batch123");
        int startLine = 1;
        int endLine = 100;

        PageInfo<LoanCompensateDetailFile> pageInfo = new PageInfo<>();
        pageInfo.setList(new ArrayList<>());

        when(rechargeRecordRepository.findRechargeCompensateDetailFileByPage(
                "batch123", CompensateFileType.LOAN.name(), TradeBatchFileStatus.INIT.name(), 1, 100000, 1, 100))
                .thenReturn(pageInfo);

        // When
        actuator.converPreNormalDataToNormal(rechargeRecordFileBO, sharding, tradeBatchFile, startLine, endLine);

        // Then
        verify(loanCompensateDetailFileMapper, never()).updateByPrimaryKey(any(LoanCompensateDetailFile.class));
        verify(tradeBatchDetailFileRepository).update(sharding);
    }

    /**
     * Test converPreNormalDataToNormal method - LendRecord不存在测试
     */
    @Test
    public void testConverPreNormalDataToNormal_LendRecordNotFound() {
        // Given
        RechargeReconFileBO rechargeRecordFileBO = new RechargeReconFileBO();
        TradeBatchDetailFile sharding = new TradeBatchDetailFile();
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo("batch123");
        tradeBatchFile.setChannel("channel123");
        int startLine = 1;
        int endLine = 100;

        LoanCompensateDetailFile detailFile = new LoanCompensateDetailFile();
        detailFile.setBillNo("bill123");

        PageInfo<LoanCompensateDetailFile> pageInfo = new PageInfo<>();
        pageInfo.setList(Arrays.asList(detailFile));

        when(rechargeRecordRepository.findRechargeCompensateDetailFileByPage(
                "batch123", CompensateFileType.LOAN.name(), TradeBatchFileStatus.INIT.name(), 1, 100000, 1, 100))
                .thenReturn(pageInfo);

        when(lendRecordRepository.queryByChannelLoanIdAndChannel("bill123", "channel123"))
                .thenReturn(null);

        // When
        actuator.converPreNormalDataToNormal(rechargeRecordFileBO, sharding, tradeBatchFile, startLine, endLine);

        // Then
        ArgumentCaptor<LoanCompensateDetailFile> captor = ArgumentCaptor.forClass(LoanCompensateDetailFile.class);
        verify(loanCompensateDetailFileMapper).updateByPrimaryKey(captor.capture());
        assertEquals(ResponseEnum.FILE_RECORD_NOT_EXIST.name(), captor.getValue().getCode());
        verify(tradeBatchDetailFileRepository).update(sharding);
    }

    /**
     * Test uploadReconLoanFileNormalToOss method - 正常流程测试
     */
    @Test
    public void testUploadReconLoanFileNormalToOss_Normal() throws Exception {
        // Given
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo("batch123");
        tradeBatchFile.setChannel("channel123");
        String fileAddress = "address";
        String fileName = "file.txt";

        LoanCompensateDetailFile detailFile = new LoanCompensateDetailFile();
        when(rechargeRecordRepository.findCompensateByTypeAndCodeAndIntervalLine(
                "batch123", CompensateFileType.LOAN.name(), ResponseEnum.SUCCESS.name(), null, null))
                .thenReturn(Arrays.asList(detailFile));

        // Mock IoUtil.toStream 方法
        String fileContent = "data1\n";
        InputStream mockInputStream = new ByteArrayInputStream(fileContent.getBytes());
        try (MockedStatic<IoUtil> ioUtilMockedStatic = mockStatic(IoUtil.class)) {
            ioUtilMockedStatic.when(() -> IoUtil.toStream(fileContent, "UTF-8"))
                    .thenReturn(mockInputStream);

            when(reconFileService.notifyLoanCoreRecharge(eq("batch123"), eq("channel123"), anyList()))
                    .thenReturn(true);

            // When
            actuator.uploadReconLoanFileNormalToOss(tradeBatchFile, fileAddress, fileName);

            // Then
            verify(ossService).uploadTxtFile(eq(fileName), eq(fileAddress), any());
            verify(reconFileService).notifyLoanCoreRecharge(eq("batch123"), eq("channel123"), anyList());
        }
    }


    /**
     * Test uploadReconLoanFileNormalToOss method - OSS上传异常测试
     */
    @Test(expected = ApiBizException.class)
    public void testUploadReconLoanFileNormalToOss_OssException() throws Exception {
        // Given
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setBatchNo("batch123");
        String fileAddress = "address";
        String fileName = "file.txt";

        when(rechargeRecordRepository.findCompensateByTypeAndCodeAndIntervalLine(
                "batch123", CompensateFileType.LOAN.name(), ResponseEnum.SUCCESS.name(), null, null))
                .thenReturn(new ArrayList<>());

        String fileContent = "";
        InputStream mockInputStream = new ByteArrayInputStream(fileContent.getBytes());

        try (MockedStatic<IoUtil> ioUtilMockedStatic = mockStatic(IoUtil.class)) {
            ioUtilMockedStatic.when(() -> IoUtil.toStream(anyString(), anyString()))
                    .thenReturn(mockInputStream);

            doThrow(new RuntimeException("OSS error")).when(ossService)
                    .uploadTxtFile(anyString(), anyString(), any());

            // When
            actuator.uploadReconLoanFileNormalToOss(tradeBatchFile, fileAddress, fileName);
        }

        // Then - 预期抛出ApiBizException
    }

    /**
     * Test getFileType method
     */
    @Test
    public void testGetFileType() {
        // When
        TradeBatchFileType result = actuator.getFileType();

        // Then
        assertEquals(TradeBatchFileType.COMPENSATE_FILE, result);
    }

    /**
     * Test getFileTransfer method
     */
    @Test
    public void testGetFileTransfer() {
        // When
        TradeBatchFileTransfer result = actuator.getFileTransfer();

        // Then
        assertEquals(TradeBatchFileTransfer.I, result);
    }

    /**
     * Test getBillNo2TermNo method - 正常情况
     */
    @Test
    public void testGetBillNo2TermNo_Normal() {
        // Given
        String batchNo = "batch123";
        List<String> billNos = Arrays.asList("bill1", "bill2");

        LoanCompensateDetailFile detail1 = new LoanCompensateDetailFile();
        detail1.setBillNo("bill1");
        detail1.setTermNo(1);

        LoanCompensateDetailFile detail2 = new LoanCompensateDetailFile();
        detail2.setBillNo("bill2");
        detail2.setTermNo(2);

        when(rechargeRecordRepository.findCompensateByTypeAndBillNos(batchNo, CompensateFileType.TERM.name(), billNos))
                .thenReturn(Arrays.asList(detail1, detail2));

        // When
        Map<String, Integer> result = actuator.getBillNo2TermNo(batchNo, billNos);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(1), result.get("bill1"));
        assertEquals(Integer.valueOf(2), result.get("bill2"));
    }

    /**
     * Test getBillNo2TermNo method - 空列表
     */
    @Test
    public void testGetBillNo2TermNo_EmptyList() {
        // Given
        String batchNo = "batch123";
        List<String> billNos = new ArrayList<>();

        when(rechargeRecordRepository.findCompensateByTypeAndBillNos(batchNo, CompensateFileType.TERM.name(), billNos))
                .thenReturn(new ArrayList<>());

        // When
        Map<String, Integer> result = actuator.getBillNo2TermNo(batchNo, billNos);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}