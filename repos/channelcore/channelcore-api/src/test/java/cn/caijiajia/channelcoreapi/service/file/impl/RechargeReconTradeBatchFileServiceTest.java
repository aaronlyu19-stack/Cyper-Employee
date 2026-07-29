package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.service.file.ReconTradeFileActuator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 测试类：RechargeReconTradeBatchFileServiceTest
 * 测试目标：executeRechargeReconTradeBatch 方法
 */
class RechargeReconTradeBatchFileServiceTest {

    @InjectMocks
    private RechargeReconTradeBatchFileService rechargeReconTradeBatchFileService;

    @Mock
    private ReconFileService reconFileService;

    @Mock
    private TradeBatchFileRepository tradeBatchFileRepository;

    @Mock
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    @Mock
    private List<ReconTradeFileActuator> reconTradeFileActuatorList;

    @Mock
    private ThreadPoolTaskExecutor reconFileSubmitExecutor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试用例 TC01：
     * - 目标：验证正常流程下，能正确调用 reconTradeBatchExecPreNormal 和 reconTradeBatchExecPreNormalPersis
     */
    @Test
    void testExecuteRechargeReconTradeBatch_Success() {
        // 构造输入参数
        RechargeReconFileBO rechargeRecordFileBO = new RechargeReconFileBO();
        rechargeRecordFileBO.setBatchNo("BATCH123");
        rechargeRecordFileBO.setChannel("CHANNEL_A");
        rechargeRecordFileBO.setFileTransfer(cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer.I);

        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setFileType(cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType.CONTRACT_FILE);

        // 构造并模拟 ReconTradeFileActuator
        ReconTradeFileActuator mockActuator = mock(ReconTradeFileActuator.class);
        when(mockActuator.getFileType()).thenReturn(cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType.CONTRACT_FILE);
        when(mockActuator.getFileTransfer()).thenReturn(cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer.I);

        List<ReconTradeFileActuator> actuatorList = new ArrayList<>();
        actuatorList.add(mockActuator);
        when(reconTradeFileActuatorList.stream()).thenReturn(actuatorList.stream());

        // 设置被测服务中的依赖
        rechargeReconTradeBatchFileService.setReconTradeFileActuator(actuatorList);

        // 调用被测方法
        rechargeReconTradeBatchFileService.executeRechargeReconTradeBatch(rechargeRecordFileBO, tradeBatchFile);

        // 验证方法调用
        verify(mockActuator, times(1)).reconTradeBatchExecPreNormal(rechargeRecordFileBO, tradeBatchFile);
        verify(mockActuator, times(1)).reconTradeBatchExecPreNormalPersis(rechargeRecordFileBO, tradeBatchFile);
    }

    /**
     * 测试用例 TC02：
     * - 目标：验证找不到匹配的 ReconTradeFileActuator 时抛出 ApiBizException
     */
    @Test
    void testExecuteRechargeReconTradeBatch_NoActuatorFound_ShouldThrowException() {
        // 构造输入参数
        RechargeReconFileBO rechargeRecordFileBO = new RechargeReconFileBO();
        rechargeRecordFileBO.setBatchNo("BATCH123");
        rechargeRecordFileBO.setChannel("CHANNEL_A");
        rechargeRecordFileBO.setFileTransfer(cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer.I);

        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setFileType(cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType.CREDIT_FILE);

        // 空列表，模拟找不到执行器
        when(reconTradeFileActuatorList.stream()).thenReturn(new ArrayList<ReconTradeFileActuator>().stream());

        // 设置被测服务中的依赖
        rechargeReconTradeBatchFileService.setReconTradeFileActuator(reconTradeFileActuatorList);

        // 验证异常
        Exception exception = assertThrows(Exception.class, () -> {
            rechargeReconTradeBatchFileService.executeRechargeReconTradeBatch(rechargeRecordFileBO, tradeBatchFile);
        });

        assertTrue(exception.getMessage().contains("文件处理器未定义"));
    }
}
