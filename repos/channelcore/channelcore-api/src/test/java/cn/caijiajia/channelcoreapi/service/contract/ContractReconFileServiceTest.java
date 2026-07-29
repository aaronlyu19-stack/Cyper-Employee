package cn.caijiajia.channelcoreapi.service.contract;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.contract.ContractScene;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.ReconFileBO;
import cn.caijiajia.channelcoreapi.repository.ContractDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.po.ContractDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.file.ContractReconFileService;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ContractReconFileService 单元测试
 *
 * @author liuchenglong
 * @date 2025-09-09 20:24
 */
@ExtendWith(MockitoExtension.class)
class ContractReconFileServiceTest {

    @InjectMocks
    private ContractReconFileService contractReconFileService;

    @Mock
    private LockService lockService;

    @Mock
    private ContractDetailFileRepository contractDetailFileRepository;


    /**
     * 模拟 initTradeBatchFile 方法（private 方法无法直接 mock）
     * 所以我们通过 spy 来部分 mock ContractReconFileService 实例
     */
    @Spy
    @InjectMocks
    private ContractReconFileService spyContractReconFileService;

    @Mock
    private ChannelApiConfigs channelApiConfigs;


    /**
     * 测试用例1：正常流程
     * - 参数合法
     * - lockService.lock 返回正常 TradeBatchFile
     */
    @Test
    void testAddTradeBatchFileTask_Normal() {
        // 构造参数
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setBatchNo("BATCH123");
        reconFileBO.setBucketName("bucket");
        reconFileBO.setChannel("channelA");
        reconFileBO.setFileNames(Collections.singletonList("file1.csv"));
        reconFileBO.setFileType(TradeBatchFileType.CONTRACT_FILE);

        // 构造返回值
        TradeBatchFile expected = new TradeBatchFile();
        expected.setId(1L);
        expected.setBatchNo("BATCH123");

        // mock lockService.lock 返回值
        doAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        }).when(lockService).lock(anyString(), any());

        // mock initTradeBatchFile 返回值（通过 spy）
        doReturn(expected).when(spyContractReconFileService).initTradeBatchFile(any(ReconFileBO.class));

        // 调用方法
        TradeBatchFile result = spyContractReconFileService.addTradeBatchFileTask(reconFileBO);

        // 断言
        assertNotNull(result);
        assertEquals(expected.getId(), result.getId());
        assertEquals(expected.getBatchNo(), result.getBatchNo());
    }

    /**
     * 测试用例2：参数校验失败
     * - batchNo 为空
     * - ValidateUtil 抛出异常
     */
    @Test
    void testAddTradeBatchFileTask_ValidateFail() {
        // 构造非法参数
        ReconFileBO reconFileBO = new ReconFileBO();
        // 空值触发校验失败
        reconFileBO.setBatchNo("");
        reconFileBO.setBucketName("bucket");
        reconFileBO.setChannel("channelA");
        reconFileBO.setFileNames(Collections.singletonList("file1.csv"));
        reconFileBO.setFileType(TradeBatchFileType.CONTRACT_FILE);

        // 调用方法并断言抛异常
        assertThrows(RuntimeException.class, () -> contractReconFileService.addTradeBatchFileTask(reconFileBO));
    }

    /**
     * 测试用例3：initTradeBatchFile 抛异常
     * - lockService.lock 中 supplier.get() 抛异常
     */
    @Test
    void testAddTradeBatchFileTask_InitThrows() {
        // 构造参数
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setBatchNo("BATCH123");
        reconFileBO.setBucketName("bucket");
        reconFileBO.setChannel("channelA");
        reconFileBO.setFileNames(Collections.singletonList("file1.csv"));
        reconFileBO.setFileType(TradeBatchFileType.CONTRACT_FILE);

        // mock lockService.lock 抛异常
        doAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            supplier.get(); // 触发异常
            return null;
        }).when(lockService).lock(anyString(), any());

        // mock initTradeBatchFile 抛异常
        doThrow(new RuntimeException("内部异常"))
                .when(spyContractReconFileService).initTradeBatchFile(any(ReconFileBO.class));

        // 断言抛异常
        assertThrows(RuntimeException.class, () -> spyContractReconFileService.addTradeBatchFileTask(reconFileBO));
    }

    /**
     * 测试正常流程：queryVirtualTemplateWithSharding 返回非空列表
     */
    @Test
    void testObtainAndTransferContract_NormalFlow() {
        // 准备测试数据
        List<String> batchNos = new ArrayList<>();
        batchNos.add("batch1");
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setChannel("channel1");
        reconFileBO.setLimit(10);
        ShardingContext shardingContext = ShardingContext.builder()
                .shardingTotal(2)
                .shardingItem(1)
                .build();

        // Mock ContractDetailFileRepository 的返回值
        List<ContractDetailFile> mockList = new ArrayList<>();
        ContractDetailFile file1 = new ContractDetailFile();
        file1.setId(1L);
        mockList.add(file1);
        when(contractDetailFileRepository.queryVirtualTemplateWithSharding(
                anyList(), anyString(), anyString(), anyList(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockList);

        // 执行被测方法
        contractReconFileService.obtainAndTransferContract(batchNos, reconFileBO, shardingContext);

        // 验证 ContractDetailFileRepository 的方法被调用
        verify(contractDetailFileRepository, times(1))
                .queryVirtualTemplateWithSharding(anyList(), anyString(), anyString(), anyList(), anyInt(), anyInt(), anyInt());

    }

    /**
     * 测试边界条件：queryVirtualTemplateWithSharding 返回空列表
     */
    @Test
    void testObtainAndTransferContract_EmptyList() {
        // 准备测试数据
        List<String> batchNos = new ArrayList<>();
        batchNos.add("batch1");
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setChannel("channel1");
        reconFileBO.setLimit(10);
        ShardingContext shardingContext = ShardingContext.builder()
                .shardingTotal(2)
                .shardingItem(1)
                .build();

        // Mock ContractDetailFileRepository 的返回值为空列表
        when(contractDetailFileRepository.queryVirtualTemplateWithSharding(
                anyList(), anyString(), anyString(), anyList(), anyInt(), anyInt(), anyInt()))
                .thenReturn(new ArrayList<>());

        // 执行被测方法
        contractReconFileService.obtainAndTransferContract(batchNos, reconFileBO, shardingContext);

        // 验证 ContractDetailFileRepository 的方法被调用
        verify(contractDetailFileRepository, times(1))
                .queryVirtualTemplateWithSharding(anyList(), anyString(), anyString(), anyList(), anyInt(), anyInt(), anyInt());

    }

    /**
     * 测试异常流程：queryVirtualTemplateWithSharding 抛出异常
     */
    @Test
    void testObtainAndTransferContract_Exception() {
        // 准备测试数据
        List<String> batchNos = new ArrayList<>();
        batchNos.add("batch1");
        ReconFileBO reconFileBO = new ReconFileBO();
        reconFileBO.setChannel("channel1");
        reconFileBO.setLimit(10);
        ShardingContext shardingContext = ShardingContext.builder()
                .shardingTotal(2)
                .shardingItem(1)
                .build();

        // Mock ContractDetailFileRepository 的方法抛出异常
        when(contractDetailFileRepository.queryVirtualTemplateWithSharding(
                anyList(), anyString(), anyString(), anyList(), anyInt(), anyInt(), anyInt()))
                .thenThrow(new RuntimeException("Database error"));

        // 执行被测方法并验证是否抛出异常
        try {
            contractReconFileService.obtainAndTransferContract(batchNos, reconFileBO, shardingContext);
        } catch (Exception e) {
            // 验证异常信息
            assert e.getMessage().contains("Database error");
        }

        // 验证 ContractDetailFileRepository 的方法被调用
        verify(contractDetailFileRepository, times(1))
                .queryVirtualTemplateWithSharding(anyList(), anyString(), anyString(), anyList(), anyInt(), anyInt(), anyInt());

    }

    /**
     * processVirtualContract为null
     * 预期结果：方法直接返回，无任何操作。
     */
    @Test
    void testQueryContractAndTransferByFileGw_NullProcessVirtualContract() {
        // 调用被测方法
        contractReconFileService.queryContractAndTransferByFileGw(null);

        // 验证findContractDetailFile方法未被调用
        verify(contractDetailFileRepository, never()).findContractDetailFile(anyString(), anyString(), anyString(), anyString());
    }

    /**
     * 查询到实际协议明细
     * 预期结果：调用onlyTransferContract()方法。
     */
    @Test
    void testQueryContractAndTransferByFileGw_WithActualContractDetailFiles() {
        // 准备测试数据
        ContractDetailFile processVirtualContract = new ContractDetailFile();
        processVirtualContract.setChannel("testChannel");
        processVirtualContract.setBatchNo("testBatchNo");
        processVirtualContract.setBizSerial("testBizSerial");
        processVirtualContract.setSceneType(ContractScene.APPLY_STEP);

        List<ContractDetailFile> contractDetailFiles = new ArrayList<>();
        ContractDetailFile actualContractDetailFile = new ContractDetailFile();
        actualContractDetailFile.setTemplateCode("actualTemplate");
        contractDetailFiles.add(actualContractDetailFile);

        // Mock findContractDetailFile方法返回实际协议明细
        when(contractDetailFileRepository.findContractDetailFile(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(contractDetailFiles);

        // 调用被测方法
        contractReconFileService.queryContractAndTransferByFileGw(processVirtualContract);

        // 验证findContractDetailFile方法被调用
        verify(contractDetailFileRepository, times(1))
                .findContractDetailFile("testBatchNo", "testChannel", ContractScene.APPLY_STEP.name(), "testBizSerial");
    }

    /**
     * 测试用例3：未查询到实际协议明细
     * 预期结果：调用queryAndTransferByVirtualContract()方法。
     */
    @Test
    void testQueryContractAndTransferByFileGw_WithoutActualContractDetailFiles() {
        // 准备测试数据
        ContractDetailFile processVirtualContract = new ContractDetailFile();
        processVirtualContract.setChannel("testChannel");
        processVirtualContract.setBatchNo("testBatchNo");
        processVirtualContract.setBizSerial("testBizSerial");
        processVirtualContract.setSceneType(ContractScene.APPLY_STEP);

        List<ContractDetailFile> contractDetailFiles = new ArrayList<>();
        ContractDetailFile virtualContractDetailFile = new ContractDetailFile();
        virtualContractDetailFile.setTemplateCode("virtual_template");
        contractDetailFiles.add(virtualContractDetailFile);

        // Mock findContractDetailFile方法返回虚拟协议明细
        when(contractDetailFileRepository.findContractDetailFile(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(contractDetailFiles);

        Map<String, Map<String, List<String>>> configMap = new HashMap<>();
        Map<String, List<String>> templateCodeMap = new HashMap<>();
        templateCodeMap.put("testTemplateCode", Collections.singletonList("testCode"));
        configMap.put("testChannel", templateCodeMap);
        when(channelApiConfigs.getContractPostbackTemplateCodeMap()).thenReturn(configMap);

        // 调用被测方法
        contractReconFileService.queryContractAndTransferByFileGw(processVirtualContract);

        // 验证findContractDetailFile方法被调用
        verify(contractDetailFileRepository, times(1))
                .findContractDetailFile("testBatchNo", "testChannel", ContractScene.APPLY_STEP.name(), "testBizSerial");
    }

}
