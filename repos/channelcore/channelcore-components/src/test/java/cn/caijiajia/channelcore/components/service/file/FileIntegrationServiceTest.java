package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.base.BaseMockTest;
import cn.caijiajia.channelcore.components.common.sftp.SftpService;
import cn.caijiajia.channelcore.components.config.FilePushRuleConfigs;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcore.components.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcore.components.integration.file.OssFileService;
import cn.caijiajia.channelcore.components.integration.file.SftpFileService;
import cn.caijiajia.channelcore.components.integration.filegw.XDFileGwDelegator;
import cn.caijiajia.channelcore.constants.enums.RecordFileTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.repository.entity.ReconFileConfig;
import cn.caijiajia.channelcore.repository.settlerule.FileSyncRepo;
import cn.caijiajia.channelcore.repository.settlerule.ReconFileConfigRepo;
import cn.caijiajia.channelcore.repository.settlerule.TradeBatchFileRepo;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;

import java.util.Calendar;
import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


/**
 * 文件相关单测
 */
public class FileIntegrationServiceTest extends BaseMockTest {

    @InjectMocks
    private FileIntegrationService fileIntegrationService;
    @Spy
    private OssFileService ossFileService;

    @Spy
    private SftpFileService sftpFileService;

    @Spy
    private FileDbService fileDbService;

    @Spy
    private FileConverter fileConverter;
    @Spy
    private SftpService sftpService;
    @Mock
    private FileSyncRepo fileSyncRepo;
    @Mock
    private XDFileGwDelegator xdFileGwDelegator;
    @Mock
    private FilePushRuleConfigs filePushRuleConfigs;
    @Mock
    private OssService ossService;
    @Mock
    private ReconFileConfigRepo reconFileConfigRepo;
    @Mock
    private TradeBatchFileRepo tradeBatchFileRepo;
    @InjectMocks
    private BaseFilePushService baseFilePushService;

    @Before
    public void init() {
        super.init();
    }

    @Test
    public void sftpToOssByFileGw() {
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setChannel("HB");
        channelConfigBo.setFileGwInterfaceId("d.xdchannelcore.file.hb");
        FileGwTransferResponseBO fileGwTransferResponseBO = JSON.parseObject("{\"accept\":true,\"bizSerial\":\"4f1a4ede-df1c-4ed4-89ef-10a5c3712699\",\"code\":\"2000\",\"desc\":\"成功\",\"dstPath\":\"channelfront/SHHB/contract/8ad0ed7d-018d-4e52-9b17-9654fa0ba76a\",\"extField\":{},\"transferSuccess\":true}", FileGwTransferResponseBO.class);
        when(xdFileGwDelegator.transfer(Mockito.any())).thenReturn(fileGwTransferResponseBO);
        final FileInfo fileInfo = fileIntegrationService.sftpToOssByFileGw("", RecordFileTypeEnum.FACE_PHOTO, channelConfigBo);
        Assert.assertNotNull(fileInfo);
    }

    /**
     * 测试 ossToSftpByFileGw 方法正常流程
     * 场景：文件传输成功
     */
    @Test
    public void testOssToSftpByFileGw_Success() {
        // 准备数据
        String sourceFilePath = "/oss/test/file.txt";
        String targetFilePath = "/sftp/test/file.txt";
        String interfaceId = "test.interface.id";

        // 构造成功的响应
        FileGwTransferResponseBO responseBO = new FileGwTransferResponseBO();
        responseBO.setTransferSuccess(true);

        // Mock xdFileGwDelegator.transfer 方法
        when(xdFileGwDelegator.transfer(Mockito.any(FileGwTransferBO.class)))
                .thenReturn(responseBO);

        // 执行测试
        fileIntegrationService.ossToSftpByFileGw(sourceFilePath, targetFilePath, interfaceId);

        // 验证 xdFileGwDelegator.transfer 被调用
        verify(xdFileGwDelegator, times(1))
                .transfer(Mockito.any(FileGwTransferBO.class));
    }

    /**
     * 测试 ossToSftpByFileGw 方法异常流程
     * 场景：文件传输失败
     */
    @Test
    public void testOssToSftpByFileGw_Failure() {
        // 准备数据
        String sourceFilePath = "/oss/test/file.txt";
        String targetFilePath = "/sftp/test/file.txt";
        String interfaceId = "test.interface.id";

        // 构造失败的响应
        FileGwTransferResponseBO responseBO = new FileGwTransferResponseBO();
        responseBO.setTransferSuccess(false);

        // Mock xdFileGwDelegator.transfer 方法
        when(xdFileGwDelegator.transfer(Mockito.any(FileGwTransferBO.class)))
                .thenReturn(responseBO);

        // 执行测试并验证异常
        try {
            fileIntegrationService.ossToSftpByFileGw(sourceFilePath, targetFilePath, interfaceId);
            Assert.fail("应抛出 ServiceException");
        } catch (ServiceException e) {
            Assert.assertEquals(ChannelBusinessErrorEnum.UNKONW_PHOTO.getMsg(), e.getMessage());
        }

        // 验证 xdFileGwDelegator.transfer 被调用
        verify(xdFileGwDelegator, times(1))
                .transfer(Mockito.any(FileGwTransferBO.class));
    }

    /**
     * 测试 ossToSftpByFileGw 方法异常流程
     * 场景：文件传输响应为 null
     */
    @Test
    public void testOssToSftpByFileGw_NullResponse() {
        // 准备数据
        String sourceFilePath = "/oss/test/file.txt";
        String targetFilePath = "/sftp/test/file.txt";
        String interfaceId = "test.interface.id";

        // Mock xdFileGwDelegator.transfer 方法返回 null
        when(xdFileGwDelegator.transfer(Mockito.any(FileGwTransferBO.class)))
                .thenReturn(null);

        // 执行测试并验证异常
        try {
            fileIntegrationService.ossToSftpByFileGw(sourceFilePath, targetFilePath, interfaceId);
            Assert.fail("应抛出 ServiceException");
        } catch (ServiceException e) {
            Assert.assertEquals(ChannelBusinessErrorEnum.UNKONW_PHOTO.getMsg(), e.getMessage());
        }

        // 验证 xdFileGwDelegator.transfer 被调用
        verify(xdFileGwDelegator, times(1))
                .transfer(Mockito.any(FileGwTransferBO.class));
    }
    @Test
    public void testFilePush_WhenCheckFileNameIsTrue_Success() {
        String channel = "testChannel";
        String batchNo = DateFormatUtils.format(new Date(), "yyyyMMdd");
        String fileType = "testFileType";
        ReconFileConfig reconFileConfig = new ReconFileConfig();
        reconFileConfig.setChannel(channel);
        reconFileConfig.setFileType(fileType);
        reconFileConfig.setFileName("testFile");
        reconFileConfig.setInnerOssBucketName("testBucket");
        reconFileConfig.setInnerFileAdress("testAddress");
        when(tradeBatchFileRepo.findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo))
                .thenReturn(Collections.emptyList());
        when(reconFileConfigRepo.queryByChannelAndFileType(channel, fileType)).thenReturn(reconFileConfig);
        when(filePushRuleConfigs.getCheckFileName()).thenReturn(true);
        OSSObjectSummary summary = new OSSObjectSummary();
        summary.setKey("1.csv");
        summary.setLastModified(new Date());
        ObjectListing listing = new ObjectListing();
        listing.getObjectSummaries().add(summary);
        when(ossService.listObjects("testBucket", "testAddress")).thenReturn(listing);
        assertThrows(RuntimeException.class, () -> {
            baseFilePushService.filePush(channel, batchNo, fileType);
        });
        verify(ossService, times(1)).downloadFile(any(), any());
    }

    @Test
    public void testFilePush_WhenCheckFileNameIsTrue_Error() {
        String channel = "testChannel";
        String batchNo = DateFormatUtils.format(new Date(), "yyyyMMdd");
        String fileType = "testFileType";
        ReconFileConfig reconFileConfig = new ReconFileConfig();
        reconFileConfig.setChannel(channel);
        reconFileConfig.setFileType(fileType);
        reconFileConfig.setFileName("testFile");
        reconFileConfig.setInnerOssBucketName("testBucket");
        reconFileConfig.setInnerFileAdress("testAddress");
        when(tradeBatchFileRepo.findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo))
                .thenReturn(Collections.emptyList());
        when(reconFileConfigRepo.queryByChannelAndFileType(channel, fileType)).thenReturn(reconFileConfig);
        when(filePushRuleConfigs.getCheckFileName()).thenReturn(true);
        OSSObjectSummary summary = new OSSObjectSummary();
        summary.setKey("1.csv");
        Date currentDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -1);
        Date previousDay = calendar.getTime();
        summary.setLastModified(previousDay);
        ObjectListing listing = new ObjectListing();
        listing.getObjectSummaries().add(summary);
        when(ossService.listObjects("testBucket", "testAddress")).thenReturn(listing);
        assertThrows(RuntimeException.class, () -> {
            baseFilePushService.filePush(channel, batchNo, fileType);
        });
        verify(ossService, times(0)).downloadFile(any(), any());
    }
}