package cn.caijiajia.channelcoreapi.job;

import cn.caijiajia.channelcoreapi.api.job.recon.BaseReconFileJob;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.ReconFileBO;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * BaseReconFileJob 单元测试
 *
 * @author liuchenglong
 * @date 2025-09-11 11:04
 */
@ExtendWith(MockitoExtension.class)
class BaseReconFileJobTest {

    @InjectMocks
    private BaseReconFileJob baseReconFileJob = new BaseReconFileJob() {
        @Override
        public TradeBatchFileType getFileType() {
            // 默认返回一个非协议类型
            return TradeBatchFileType.REPAY_FILE;
        }
    };

    @Mock
    private ReconFileService reconFileService;

    /**
     * TC1: externalData 为 null
     */
    @Test
    void testExecute_ExternalDataIsNull() {
        JobResult result = baseReconFileJob.execute(null);
        assertEquals(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, result.getCode());
        assertEquals("入参不能为空", result.getMessage());
    }

    /**
     * TC2: externalData 为空字符串
     */
    @Test
    void testExecute_ExternalDataIsEmpty() {
        JobResult result = baseReconFileJob.execute("");
        assertEquals(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, result.getCode());
        assertEquals("入参不能为空", result.getMessage());
    }

    /**
     * TC4: batchNo 为空，设置默认值
     */
    @Test
    void testExecute_BatchNoIsEmpty_SetDefault() {

        doNothing().when(reconFileService).handleSingleTradeBatchFile(any(ReconFileBO.class));

        String jsonData = "{\"channel\":\"testChannel\", \"bucketName\":\"testBucketName\", \"fileNames\":[\"file1.txt\"],\"fileType\":\"REPAY_FILE\"}";
        JobResult result = baseReconFileJob.execute(jsonData);

        String batchNo = DateUtil.format(DateUtil.yesterday(), "yyyyMMdd");
        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        verify(reconFileService).handleSingleTradeBatchFile(argThat(bo -> batchNo.equals(bo.getBatchNo())));
    }

    /**
     * TC5: fileType 为协议类文件
     */
    @Test
    void testExecute_FileTypeIsContract_CallHandleContract() {
        doNothing().when(reconFileService).handleSingleTradeBatchFile(any(ReconFileBO.class));

        String jsonData = "{\"batchNo\":\"20231001\",\"channel\":\"testChannel\",\"bucketName\":\"testBucketName\",\"fileNames\":[\"file1.txt\"],\"fileType\":\"CONTRACT_FILE\"}";
        JobResult result = baseReconFileJob.execute(jsonData);

        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        verify(reconFileService).handleSingleTradeBatchFile(any(ReconFileBO.class));
    }

    /**
     * TC6: fileType 为非协议类文件
     */
    @Test
    void testExecute_FileTypeIsNotContract_CallHandleSingle() {
        doNothing().when(reconFileService).handleSingleTradeBatchFile(any(ReconFileBO.class));

        String jsonData = "{\"batchNo\":\"20231001\",\"channel\":\"testChannel\",\"bucketName\":\"testBucketName\",\"fileNames\":[\"file1.txt\"],\"fileType\":\"REPAY_FILE\"}";
        JobResult result = baseReconFileJob.execute(jsonData);

        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        verify(reconFileService).handleSingleTradeBatchFile(any(ReconFileBO.class));
    }

    /**
     * TC7: 所有字段完整，正常执行
     */
    @Test
    void testExecute_AllFieldsValid_Success() {
        doNothing().when(reconFileService).handleSingleTradeBatchFile(any(ReconFileBO.class));

        String jsonData = "{\"batchNo\":\"20231001\",\"channel\":\"testChannel\",\"bucketName\":\"testBucketName\", \"fileNames\":[\"file1.txt\"],\"fileType\":\"REPAY_FILE\"}";
        JobResult result = baseReconFileJob.execute(jsonData);

        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
    }
}
