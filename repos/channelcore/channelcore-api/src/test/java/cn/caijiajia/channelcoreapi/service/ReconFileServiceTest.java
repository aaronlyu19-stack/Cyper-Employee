package cn.caijiajia.channelcoreapi.service;

import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.ReconFileBO;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.file.ContractReconFileService;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ReconFileService 单测
 *
 * @author liuchenglong
 * @date 2025-09-11 10:16
 */
@ExtendWith(MockitoExtension.class)
class ReconFileServiceTest {

    @Mock
    private ContractReconFileService contractReconFileService;

    @Spy
    @InjectMocks
    private ReconFileService spyReconFileService;

    /**
     * TC01: contractDirectTransfer == N
     * 预期：调用 contractReconFileService.handleContractTradeBatchFile
     */
    @Test
    void testHandleContractTradeBatchFile_WhenContractDirectTransferIsN_ShouldCallContractService() {
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setContractDirectTransfer(Indicator.N);

        spyReconFileService.handleContractTradeBatchFile(reconFileBO);

        verify(contractReconFileService, times(1)).handleContractTradeBatchFile(reconFileBO);
        verify(spyReconFileService, never()).addTradeBatchFileTask(any());
    }

    /**
     * TC02: contractDirectTransfer == Y, addTradeBatchFileTask 返回 null
     * 预期：记录 warn 日志，不执行后续逻辑
     */
    @Test
    void testHandleContractTradeBatchFile_WhenAddTaskReturnsNull_ShouldLogWarn() {
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setContractDirectTransfer(Indicator.Y);

        doReturn(null).when(spyReconFileService).addTradeBatchFileTask(reconFileBO);

        spyReconFileService.handleContractTradeBatchFile(reconFileBO);

        verify(spyReconFileService, times(1)).addTradeBatchFileTask(reconFileBO);
        verify(contractReconFileService, never()).executeTradeBatchFileTask(any(), any());
    }

    /**
     * TC03: contractDirectTransfer == Y, addTradeBatchFileTask 返回失败状态
     * 预期：记录 warn 日志，不执行后续逻辑
     */
    @Test
    void testHandleContractTradeBatchFile_WhenTaskStatusIsFailed_ShouldLogWarn() {
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setContractDirectTransfer(Indicator.Y);

        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setProcessStatus(TradeBatchFileStatus.F);

        doReturn(tradeBatchFile).when(spyReconFileService).addTradeBatchFileTask(reconFileBO);
        spyReconFileService.handleContractTradeBatchFile(reconFileBO);

        verify(spyReconFileService, times(1)).addTradeBatchFileTask(reconFileBO);
        verify(contractReconFileService, never()).executeTradeBatchFileTask(any(), any());
    }

    /**
     * TC04: contractDirectTransfer == Y, 任务成功添加
     * 预期：调用 ThreadUtil.execute 异步执行任务
     */
    @Test
    void testHandleContractTradeBatchFile_WhenTaskAddedSuccessfully_ShouldExecuteAsyncTask() {

        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setContractDirectTransfer(Indicator.Y);
        reconFileBO.setFileType(TradeBatchFileType.CONTRACT_FILE);

        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setProcessStatus(TradeBatchFileStatus.S);

        doReturn(tradeBatchFile).when(spyReconFileService).addTradeBatchFileTask(reconFileBO);

        spyReconFileService.handleContractTradeBatchFile(reconFileBO);

        verify(spyReconFileService, times(1)).addTradeBatchFileTask(any());

    }
}
