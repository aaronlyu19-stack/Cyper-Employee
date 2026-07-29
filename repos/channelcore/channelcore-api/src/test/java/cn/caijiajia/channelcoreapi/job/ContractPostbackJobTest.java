package cn.caijiajia.channelcoreapi.job;

import cn.caijiajia.channelcoreapi.api.job.postback.ContractPostbackJob;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.ReconFileBO;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.file.ContractReconFileService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * ContractPostbackJob Test
 *
 * @author liuchenglong
 * @date 2025-09-11 10:29
 */
@ExtendWith(MockitoExtension.class)
class ContractPostbackJobTest {

    @Spy
    @InjectMocks
    private ContractPostbackJob contractPostbackJob;

    @Mock
    private LockService lockService;

    @Mock
    private ContractReconFileService contractReconFileService;

    @Mock
    private TradeBatchFileRepository tradeBatchFileRepository;

    /**
     * TC01: 任务被取消
     */
    @Test
    void testExecute_CancelledJob() {
        String jobScheduleId = "job123";
        doReturn(false).when(contractPostbackJob).getRunningFlag(jobScheduleId);

        JobResult result = contractPostbackJob.execute(null, "{}", jobScheduleId);

        assertEquals(JobCodeMessages.CANCEL_CODE, result.getCode());
        assertEquals(JobCodeMessages.CANCEL_MESSAGE, result.getMessage());
    }

    /**
     * TC02: externalData 为空
     */
    @Test
    void testExecute_EmptyExternalData() {
        String jobScheduleId = "job123";
        doReturn(true).when(contractPostbackJob).getRunningFlag(jobScheduleId);
        JobResult result = contractPostbackJob.execute(null, null, jobScheduleId);

        assertEquals(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, result.getCode());
        assertEquals("入参不能为空", result.getMessage());
    }

    /**
     * TC03: externalData 解析失败
     */
    @Test
    void testExecute_ParseError() {
        String jobScheduleId = "job123";
        doReturn(true).when(contractPostbackJob).getRunningFlag(jobScheduleId);
        JobResult result = contractPostbackJob.execute(null, "{}", jobScheduleId);

        assertEquals(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, result.getCode());
        assertTrue(result.getMessage().contains("入参缺失"));
    }

    /**
     * TC04: 缺少必要字段
     */
    @Test
    void testExecute_MissingFields() {
        String jobScheduleId = "job123";
        String externalData = JSON.toJSONString(new ReconFileBO());

        doReturn(true).when(contractPostbackJob).getRunningFlag(jobScheduleId);

        JobResult result = contractPostbackJob.execute(null, externalData, jobScheduleId);

        assertEquals(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, result.getCode());
        assertTrue(result.getMessage().contains("入参缺失"));
    }

    /**
     * TC05: 查询不到待处理文件
     */
    @Test
    void testExecute_NoFilesToProcess() {
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setChannel("JDJQ");
        reconFileBO.setFileType(TradeBatchFileType.CONTRACT_FILE);
        String externalData = JSON.toJSONString(reconFileBO);

        when(tradeBatchFileRepository.findByChannelAndProcessStatusAndTody(
                "JDJQ",
                TradeBatchFileTransfer.O,
                Collections.singletonList(TradeBatchFileType.CONTRACT_FILE),
                TradeBatchFileStatus.P
        )).thenReturn(Collections.emptyList());

        String jobScheduleId = "job123";
        doReturn(true).when(contractPostbackJob).getRunningFlag(jobScheduleId);

        JobResult result = contractPostbackJob.execute(null, externalData, jobScheduleId);

        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
    }

    /**
     * TC06: 正常处理流程
     */
    @Test
    @SuppressWarnings("unchecked")
    void testExecute_NormalFlow() {
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setChannel("JDJQ");
        reconFileBO.setFileType(TradeBatchFileType.CONTRACT_FILE);
        String externalData = JSON.toJSONString(reconFileBO);

        TradeBatchFile file1 = new TradeBatchFile().setSuperiorNo("SN001").setBatchNo("B001");
        TradeBatchFile file2 = new TradeBatchFile().setSuperiorNo("SN002").setBatchNo("B002");
        List<TradeBatchFile> files = Stream.of(file1, file2).collect(Collectors.toList());

        when(tradeBatchFileRepository.findByChannelAndProcessStatusAndTody(
                "JDJQ",
                TradeBatchFileTransfer.O,
                Collections.singletonList(TradeBatchFileType.CONTRACT_FILE),
                TradeBatchFileStatus.P
        )).thenReturn(files);

        doAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            supplier.get();
            return null;
        }).when(lockService).lock(anyString(), any(Supplier.class));

        doNothing().when(contractReconFileService).obtainAndTransferContract(anyList(), any(ReconFileBO.class), any(ShardingContext.class));

        String jobScheduleId = "job123";
        doReturn(true).when(contractPostbackJob).getRunningFlag(jobScheduleId);

        JobResult result = contractPostbackJob.execute(mock(ShardingContext.class), externalData, jobScheduleId);

        assertEquals(JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());

        verify(contractReconFileService).obtainAndTransferContract(anyList(), any(ReconFileBO.class), any(ShardingContext.class));
        verify(lockService, times(2)).lock(anyString(), any(Supplier.class));
    }
}
