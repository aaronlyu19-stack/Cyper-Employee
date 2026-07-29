package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.contract.ContractSubScene;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.contract.ContractRechargeBO;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.contract.IContractDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.RechargeRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.ContractDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.ContractDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class CreditContractPostbackReconActuatorTest {

    @InjectMocks
    private CreditContractPostbackReconActuator actuator;

    @Mock
    private CreditApplyRepository creditApplyRepository;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private IContractDelegator contractDelegator;

    @Mock
    private TradeBatchFileRepository tradeBatchFileRepository;

    @Mock
    private ContractDetailFileMapper contractDetailFileMapper;

    @Mock
    private RechargeRecordRepository rechargeRecordRepository;

    @Mock
    private ReconFileService reconFileService;

    @Mock
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    private RechargeReconFileBO rechargeRecordFileBO;
    private TradeBatchFile tradeBatchFile;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 初始化基础对象
        rechargeRecordFileBO = new RechargeReconFileBO()
                .setChannel("test_channel")
                .setStartDate(LocalDate.now().minusDays(1).atStartOfDay())
                .setEndDate(LocalDate.now().atStartOfDay())
                .setPostbackContractScene(Arrays.asList(ContractSubScene.APPLY_STEP))
                .setPostbackContractTemplateCode(Arrays.asList("TPL_001"));

        Map<TradeBatchFileType, RechargeReconFileBO.FileGwTransConfigur> configMap = new HashMap<>();
        configMap.put(TradeBatchFileType.CREDIT_CONTRACT_FILE, new RechargeReconFileBO.FileGwTransConfigur().setInterfaceId("INTERFACE_ID"));
        rechargeRecordFileBO.setFileGwTransConfigur(configMap);

        tradeBatchFile = new TradeBatchFile()
                .setBatchNo("BATCH_NO")
                .setFileTransfer(TradeBatchFileTransfer.O)
                .setProcessStatus(TradeBatchFileStatus.INIT)
                .setFileType(TradeBatchFileType.CREDIT_CONTRACT_FILE);

        when(delegatorFactory.getDelegator(IContractDelegator.class)).thenReturn(contractDelegator);
    }

    /**
     * Test case: 文件传输类型非 O，应立即返回
     */
    @Test
    void testReconTradeBatchExecPreNormalPersis_FileTransferNotO_ReturnEarly() {
        tradeBatchFile.setFileTransfer(TradeBatchFileTransfer.I); // 改变传输方向
        actuator.reconTradeBatchExecPreNormalPersis(rechargeRecordFileBO, tradeBatchFile);
        verify(creditApplyRepository, never()).findCreditSuccessByChannelAndCreditTime(anyString(), any(), any());
    }

    /**
     * Test case: ProcessStatus 不是 INIT，应立即返回
     */
    @Test
    void testReconTradeBatchExecPreNormalPersis_ProcessStatusNotInit_ReturnEarly() {
        tradeBatchFile.setProcessStatus(TradeBatchFileStatus.S); // 改变状态
        actuator.reconTradeBatchExecPreNormalPersis(rechargeRecordFileBO, tradeBatchFile);
        verify(creditApplyRepository, never()).findCreditSuccessByChannelAndCreditTime(anyString(), any(), any());
    }

    /**
     * Test case: 没有信用申请记录，应设置无数据状态
     */
    @Test
    void testReconTradeBatchExecPreNormalPersis_NoCreditRecords_SetNoDataMessage() {
        when(creditApplyRepository.findCreditSuccessByChannelAndCreditTime(anyString(), any(), any())).thenReturn(Collections.emptyList());

        actuator.reconTradeBatchExecPreNormalPersis(rechargeRecordFileBO, tradeBatchFile);

        assertEquals(ResponseEnum.FILE_NOT_DATA.getMsg(), tradeBatchFile.getMessage());
        assertEquals(TradeBatchFileStatus.S, tradeBatchFile.getProcessStatus());
        verify(tradeBatchFileRepository).update(tradeBatchFile);
    }

    /**
     * Test case: 子场景为空，应跳过处理
     */
    @Test
    void testReconTradeBatchExecPreNormalPersis_EmptySubScenes_SkipProcessing() {
        rechargeRecordFileBO.setPostbackContractScene(Collections.emptyList());
        List<CreditApplyRecord> records = Arrays.asList(new CreditApplyRecord().setLawId("LAW_001").setUid("1"));
        when(creditApplyRepository.findCreditSuccessByChannelAndCreditTime(anyString(), any(), any())).thenReturn(records);

        actuator.reconTradeBatchExecPreNormalPersis(rechargeRecordFileBO, tradeBatchFile);

        verify(contractDelegator, never()).queryContractCreated(anyString(), anyString(), any());
    }

    /**
     * Test case: 正常流程，包含合同生成与持久化
     */
    @Test
    void testReconTradeBatchExecPreNormalPersis_NormalFlow_InsertContractsAndUpdateStatus() {
        List<CreditApplyRecord> records = Arrays.asList(new CreditApplyRecord().setLawId("LAW_001").setUid("1"));
        when(creditApplyRepository.findCreditSuccessByChannelAndCreditTime(anyString(), any(), any())).thenReturn(records);

        List<ContractRechargeBO> contracts = Arrays.asList(
                new ContractRechargeBO().setTemplateCode("TPL_001").setStatus(TradeBatchFileStatus.S.name()).setContractPath("/path/to/file.pdf").setBucketName("bucket")
        );
        when(contractDelegator.queryContractCreated(eq("LAW_001"), anyString(), isNull())).thenReturn(contracts);

        actuator.reconTradeBatchExecPreNormalPersis(rechargeRecordFileBO, tradeBatchFile);

        verify(contractDetailFileMapper).batchInsertonDupkeyUpd(anyList());
        assertEquals(TradeBatchFileStatus.GOAL_PROCESSING, tradeBatchFile.getProcessStatus());
        verify(tradeBatchFileRepository).update(tradeBatchFile);
    }

    /**
     * Test case: converPreNormalDataToNormal - 成功上传所有文件
     */
    @Test
    void testConverPreNormalDataToNormal_AllFilesUploaded_Successfully() {
        List<ContractDetailFile> files = Arrays.asList(
                new ContractDetailFile().setId(1L).setContractPath("/path/to/file1.pdf"),
                new ContractDetailFile().setId(2L).setContractPath("/path/to/file2.pdf")
        );
        PageInfo<ContractDetailFile> page = new PageInfo<>(files);
        when(rechargeRecordRepository.findRechargeContractFileByPage(anyString(), anyString(), eq(1), anyInt(), anyInt(), anyInt()))
                .thenReturn(page);

        when(reconFileService.transfer(any(), any(), any(), anyMap())).thenReturn(new FileGwTransferResponseBO().setTransferSuccess(true));

        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        actuator.converPreNormalDataToNormal(rechargeRecordFileBO, sharding, tradeBatchFile, 0, 100000);

        verify(contractDetailFileMapper, times(2)).updateByPrimaryKey(any());
        assertEquals(ResponseEnum.SUCCESS.name(), sharding.getContext());
        verify(tradeBatchDetailFileRepository).update(sharding);
    }

    /**
     * Test case: converPreNormalDataToNormal - 第一次上传失败则中断
     */
    @Test
    void testConverPreNormalDataToNormal_FirstUploadFails_StopExecution() {
        List<ContractDetailFile> files = Collections.singletonList(new ContractDetailFile().setId(1L).setContractPath("/path/to/file1.pdf"));
        PageInfo<ContractDetailFile> page = new PageInfo<>(files);
        when(rechargeRecordRepository.findRechargeContractFileByPage(anyString(), anyString(), eq(1), anyInt(), anyInt(), anyInt()))
                .thenReturn(page);

        when(reconFileService.transfer(any(), any(), any(), anyMap())).thenReturn(new FileGwTransferResponseBO().setTransferSuccess(false).setCode("ERROR_CODE"));

        TradeBatchDetailFile sharding = new TradeBatchDetailFile();

        actuator.converPreNormalDataToNormal(rechargeRecordFileBO, sharding, tradeBatchFile, 0, 100000);

        verify(contractDetailFileMapper, never()).updateByPrimaryKey(any());
        assertNull(sharding.getContext()); // 应该没有更新 context
    }

    /**
     * Test getFileType returns correct type
     */
    @Test
    void testGetFileType_ReturnsCorrectType() {
        assertEquals(TradeBatchFileType.CREDIT_CONTRACT_FILE, actuator.getFileType());
    }

    /**
     * Test getFileTransfer returns correct transfer mode
     */
    @Test
    void testGetFileTransfer_ReturnsCorrectMode() {
        assertEquals(TradeBatchFileTransfer.O, actuator.getFileTransfer());
    }
}
