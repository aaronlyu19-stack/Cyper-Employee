package cn.caijiajia.channelcore.service.file;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ReconFileConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchDetailFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReconFileServiceTest {

    @Mock
    private OssFileService ossFileService;
    @Mock
    private ReconFileConfigWrapMapper reconFileConfigWrapMapper;
    @Mock
    private TradeBatchFileService tradeBatchFileRepository;
    @Mock
    private TradeBatchDetailFileService tradeBatchDetailFileRepository;
    @Mock
    private TradeBatchDetailFileWrapMapper tradeBatchDetailFileWrapMapper;
    @Mock
    private ITradeBatchFileService tradeBatchFileService;
    @Mock
    private FtpSupport ftpSupport;

    @Spy
    @InjectMocks
    private ReconFileService reconFileService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试当配置文件为空时，handleTradeBatchFile 方法是否抛出 ServiceException。
     */
    @Test
    void handleTradeBatchFile_ConfigIsNull() {
        String batchNo = "123";
        String channel = "testChannel";
        String tradeFileType = "testType";
        Indicator supportEmptyFile = Indicator.Y;

        when(reconFileConfigWrapMapper.queryByChannelAndFileType(channel, tradeFileType)).thenReturn(null);

        assertThrows(ServiceException.class, () -> {
            reconFileService.handleTradeBatchFile(batchNo, channel, tradeFileType, supportEmptyFile, ",");
        });
    }

    /**
     * 测试当任务已存在时，addTradeBatchFileTask 方法是否返回 null。
     */
    @Test
    void addTradeBatchFileTask_TaskExists() {
        String batchNo = "123";
        String channel = "testChannel";
        String tradeFileType = "testType";
        Indicator supportEmptyFile = Indicator.Y;
        ReconFileConfig reconFileConfig = new ReconFileConfig();

        List<TradeBatchFile> batchList = new ArrayList<>();
        TradeBatchFile existingBatchFile = new TradeBatchFile();
        existingBatchFile.setProcessStatus(TradeBatchProcessStatusEnum.P.name());
        batchList.add(existingBatchFile);

        when(tradeBatchFileService.findAllByChannelAndFileTypeAndBatchNo(channel, tradeFileType, batchNo)).thenReturn(batchList);

        TradeBatchFile result = reconFileService.addTradeBatchFileTask(batchNo, channel, tradeFileType, supportEmptyFile, reconFileConfig);

        assertNull(result);
    }

    /**
     * 测试当文件列表为空且不支持空文件时，addTradeBatchFileTask 方法是否返回 null。
     */
    @Test
    void addTradeBatchFileTask_EmptyFilesAndNotSupportEmpty() {
        String batchNo = "123";
        String channel = "testChannel";
        String tradeFileType = "testType";
        Indicator supportEmptyFile = Indicator.N;
        ReconFileConfig reconFileConfig = new ReconFileConfig();
        reconFileConfig.setInnerFileAdress("address1,address2");
        reconFileConfig.setInnerOssBucketName("testBucket");

        when(ossFileService.getOssFileData(anyString(), anyString(), anyString(), anyString())).thenReturn(new ArrayList<>());

        TradeBatchFile result = reconFileService.addTradeBatchFileTask(batchNo, channel, tradeFileType, supportEmptyFile, reconFileConfig);

        assertNull(result);
    }

    /**
     * 测试 addTradeBatchFileTask 方法在正常情况下是否成功创建并保存批处理文件和明细。
     */
    @Test
    void addTradeBatchFileTask_Success() {
        String batchNo = "123";
        String channel = "testChannel";
        String tradeFileType = "testType";
        Indicator supportEmptyFile = Indicator.Y;
        ReconFileConfig reconFileConfig = new ReconFileConfig();
        reconFileConfig.setInnerFileAdress("address1");
        reconFileConfig.setInnerOssBucketName("testBucket");
        reconFileConfig.setFileName("testFileName");

        List<OSSObjectSummary> ossFileData = new ArrayList<>();
        OSSObjectSummary ossObjectSummary = mock(OSSObjectSummary.class);
        when(ossObjectSummary.getBucketName()).thenReturn("testBucket");
        when(ossObjectSummary.getKey()).thenReturn("testKey");
        ossFileData.add(ossObjectSummary);

        when(ossFileService.getOssFileData(anyString(), anyString(), anyString(), anyString())).thenReturn(ossFileData);

        TradeBatchFile result = reconFileService.addTradeBatchFileTask(batchNo, channel, tradeFileType, supportEmptyFile, reconFileConfig);

        assertNotNull(result);
        verify(tradeBatchFileRepository, times(1)).insert(result);
        verify(tradeBatchDetailFileRepository, times(1)).insert(any(TradeBatchDetailFile.class));
    }

    /**
     * 测试 executeTradeBatchFileTask 方法在正常情况下是否成功执行并更新状态为成功。
     */
    @Test
    void executeTradeBatchFileTask_Success() {
        String batchNo = "123";
        String channel = "testChannel";
        String tradeFileType = "testType";
        ReconFileConfig reconFileConfig = new ReconFileConfig();
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setId(1L);

        List<TradeBatchDetailFile> tradeBatchDetailFileList = new ArrayList<>();
        when(tradeBatchDetailFileWrapMapper.findAllByChannelAndBatchUuid(channel, tradeBatchFile.getFileUuid())).thenReturn(tradeBatchDetailFileList);
//        when(reconFileService.downloadOssFile(channel, batchNo, tradeFileType, anyListOf(TradeBatchDetailFile.class))).thenReturn("/temp/test.txt");
        doReturn("/temp/test.txt").when(reconFileService).downloadOssFile(anyString(), anyString(), anyString(), anyListOf(TradeBatchDetailFile.class), ",");


        doNothing().when(reconFileService).uploadFileToFTP(channel, batchNo, tradeFileType, "/temp/test.txt", reconFileConfig);

        reconFileService.executeTradeBatchFileTask(batchNo, channel, tradeFileType, reconFileConfig, tradeBatchFile, ",");

        verify(tradeBatchFileRepository, times(1)).updatebatchFileById(tradeBatchFile.getId(), TradeBatchProcessStatusEnum.S.name());
    }

    /**
     * 测试 executeTradeBatchFileTask 方法在出现异常时是否更新状态为失败。
     */
    @Test
    void executeTradeBatchFileTask_Error() {
        String batchNo = "123";
        String channel = "testChannel";
        String tradeFileType = "testType";
        ReconFileConfig reconFileConfig = new ReconFileConfig();
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setId(1L);

        List<TradeBatchDetailFile> tradeBatchDetailFileList = new ArrayList<>();
        when(tradeBatchDetailFileWrapMapper.findAllByChannelAndBatchUuid(channel, tradeBatchFile.getFileUuid())).thenReturn(tradeBatchDetailFileList);
        when(reconFileService.downloadOssFile(anyString(), anyString(), anyString(), anyListOf(TradeBatchDetailFile.class), ",")).thenReturn("/temp/test.txt");

        doThrow(new RuntimeException()).when(reconFileService).uploadFileToFTP(channel, batchNo, tradeFileType, "/temp/test.txt", reconFileConfig);

        reconFileService.executeTradeBatchFileTask(batchNo, channel, tradeFileType, reconFileConfig, tradeBatchFile, ",");

        verify(tradeBatchFileRepository, times(1)).updatebatchFileById(tradeBatchFile.getId(), TradeBatchProcessStatusEnum.F.name());
    }

    /**
     * 测试当明细列表为空时，downloadOssFile 方法是否创建空文件。
     *
     * @throws IOException
     */
    @Test
    void downloadOssFile_EmptyDetailList() throws IOException {
        String channel = "testChannel";
        String batchNo = "123";
        String tradeFileType = "testType";
        List<TradeBatchDetailFile> tradeBatchDetailFileList = new ArrayList<>();

        doNothing().when(ossFileService).downloadFile(any(TradeBatchDetailFile.class), anyString(), ",");

        String localFilePath = reconFileService.downloadOssFile(channel, batchNo, tradeFileType, tradeBatchDetailFileList, ",");

        File file = new File(localFilePath);
        assertTrue(file.exists());
        assertEquals("", FileUtils.readFileToString(file, StandardCharsets.UTF_8));
    }

    /**
     * 测试当明细列表不为空时，downloadOssFile 方法是否调用 ossFileService 下载文件。
     */
    @Test
    void downloadOssFile_NotEmptyDetailList() {
        String channel = "testChannel";
        String batchNo = "123";
        String tradeFileType = "testType";
        List<TradeBatchDetailFile> tradeBatchDetailFileList = new ArrayList<>();
        TradeBatchDetailFile tradeBatchDetailFile = new TradeBatchDetailFile();
        tradeBatchDetailFileList.add(tradeBatchDetailFile);

        doNothing().when(ossFileService).downloadFile(any(TradeBatchDetailFile.class), anyString(), ",");

        String localFilePath = reconFileService.downloadOssFile(channel, batchNo, tradeFileType, tradeBatchDetailFileList, ",");

        assertNotNull(localFilePath);
        verify(ossFileService, times(1)).downloadFile(tradeBatchDetailFile, localFilePath, ",");
    }

}