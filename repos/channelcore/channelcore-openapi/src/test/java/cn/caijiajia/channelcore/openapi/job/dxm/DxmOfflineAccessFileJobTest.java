package cn.caijiajia.channelcore.openapi.job.dxm;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.openapi.service.dxm.file.DxmOfflineAccessService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * 度小满离线文件处理任务测试
 *
 * @author wuxiaoxing
 * @date 2025/2/25 14:11
 */
public class DxmOfflineAccessFileJobTest {

    @InjectMocks
    private DxmOfflineAccessFileJob job;

    @Mock
    private DxmOfflineAccessService dxmOfflineAccessService;

    @Mock
    private TradeBatchFileWrapMapper tradeBatchFileWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute_UploadWithBlankBatchNo() {
        // Arrange
        String externalData = "{\n" +
                "    \"limit\": 2,\n" +
                "    \"type\": \"upload\"\n" +
                "}";

        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        when(tradeBatchFileWrapMapper.findLastByChannelAndFileTypeAndFileTransfer(anyString(), anyString(), anyString(), anyString())).thenReturn(tradeBatchFile);

        // Act
        JobResult result = job.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(dxmOfflineAccessService, never()).uploadOfflineAccessFile(anyString(), anyInt());
    }

    @Test
    public void testExecute_UploadWithValidBatchNo() {
        // Arrange
        String externalData = "{\n" +
                "    \"batchNo\": \"20250221\",\n" +
                "    \"limit\": 2,\n" +
                "    \"type\": \"upload\"\n" +
                "}";
        // Mock uploadOfflineAccessFile to do nothing
        doNothing().when(dxmOfflineAccessService).uploadOfflineAccessFile("20250221", 2);

        // Act
        JobResult result = job.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(dxmOfflineAccessService).uploadOfflineAccessFile("20250221", 2);
    }

    @Test
    public void testExecute_DownloadWithBlankBatchNo() {
        // Arrange
        String externalData = "{\n" +
                "    \"limit\": 2,\n" +
                "    \"type\": \"download\"\n" +
                "}";

        Date now = new Date();
        String batchNo = DateUtil.convert2Str(now, DateUtil.NYR);
        // Mock downloadOfflineAccessFile to do nothing
        doNothing().when(dxmOfflineAccessService).downloadOfflineAccessFile(batchNo, 2);

        // Act
        JobResult result = job.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(dxmOfflineAccessService).downloadOfflineAccessFile(batchNo, 2);
    }

    @Test
    public void testExecute_DownloadWithValidBatchNo() {
        // Arrange
        String externalData = "{\n" +
                "    \"batchNo\": \"20250221\",\n" +
                "    \"limit\": 2,\n" +
                "    \"type\": \"download\"\n" +
                "}";

        // Mock downloadOfflineAccessFile to do nothing
        doNothing().when(dxmOfflineAccessService).downloadOfflineAccessFile("20250221", 2);

        // Act
        JobResult result = job.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(dxmOfflineAccessService).downloadOfflineAccessFile("20250221", 2);
    }

    @Test
    public void testExecute_InvalidType() {
        // Arrange
        String externalData = "{\n" +
                "    \"batchNo\": \"20250221\",\n" +
                "    \"limit\": 2,\n" +
                "    \"type\": \"invalid\"\n" +
                "}";

        // Act
        JobResult result = job.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(dxmOfflineAccessService, never()).uploadOfflineAccessFile(anyString(), anyInt());
        verify(dxmOfflineAccessService, never()).downloadOfflineAccessFile(anyString(), anyInt());
    }
}