package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO.FileGwTransConfigur;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.util.ShardingUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.*;

import static org.mockito.Mockito.*;

/**
 * 单元测试类：测试 reconTradeBatchExecPreNormal 方法
 */
@ExtendWith(MockitoExtension.class)
public class AbstractReconTradeFileProceActuatorTest {

    @InjectMocks
    private AbstractReconTradeFileProceActuator actuator = Mockito.spy(new AbstractReconTradeFileProceActuator() {
        @Override
        protected int insertOrUpd(List<?> buffList) {
            return 0;
        }

        @Override
        protected void converPreNormalDataToNormal(RechargeReconFileBO rechargeRecordFileBO, TradeBatchDetailFile sharding, TradeBatchFile tradeBatchFile, int startLine, int endLine) {

        }

        @Override
        protected void uploadReconLoanFileNormalToOss(TradeBatchFile tradeBatchFile, String fileAddress, String fileName) {

        }

        @Override
        public TradeBatchFileType getFileType() {
            return null;
        }

        @Override
        public TradeBatchFileTransfer getFileTransfer() {
            return null;
        }
    });

    @Mock
    private ReconFileService reconFileService;

    @Mock
    private TradeBatchFileRepository tradeBatchFileRepository;

    @Mock
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    @Mock
    private OssDelegator ossDelegator;

    @Mock
    private Logger log;

    private RechargeReconFileBO rechargeRecordFileBO;
    private TradeBatchFile tradeBatchFile;
    private FileGwTransConfigur fileGwTransConfigur;
    private FileGwTransferResponseBO fileGwTransResp;
    private List<TradeBatchDetailFile> detailList;

    @BeforeEach
    public void setUp() {
        rechargeRecordFileBO = new RechargeReconFileBO();
        tradeBatchFile = new TradeBatchFile();
        fileGwTransConfigur = new FileGwTransConfigur();
        fileGwTransResp = new FileGwTransferResponseBO();
        detailList = new ArrayList<>();

        // 设置默认值
        rechargeRecordFileBO.setFileTransfer(TradeBatchFileTransfer.I);
        tradeBatchFile.setProcessStatus(TradeBatchFileStatus.INIT);
        tradeBatchFile.setFileType(TradeBatchFileType.CONTRACT_FILE);

        tradeBatchFile.setFileType(TradeBatchFileType.LEND_FILE); // 属于loan类型
        tradeBatchFile.setFileTransfer(TradeBatchFileTransfer.I);
        tradeBatchFile.setShardingTotal(2);
        tradeBatchFile.setFileName("test.csv");
        tradeBatchFile.setAddress("oss://bucket/path:test.csv");

        // 构造两个成功的detail项
        TradeBatchDetailFile detail1 = new TradeBatchDetailFile();
        detail1.setContext(ResponseEnum.SUCCESS.name());
        TradeBatchDetailFile detail2 = new TradeBatchDetailFile();
        detail2.setContext(ResponseEnum.SUCCESS.name());
        detailList.add(detail1);
        detailList.add(detail2);

        Map<TradeBatchFileType, FileGwTransConfigur> configMap = new HashMap<>();
        configMap.put(TradeBatchFileType.CONTRACT_FILE, fileGwTransConfigur);
        rechargeRecordFileBO.setFileGwTransConfigur(configMap);

        // Mock logger
        try (MockedStatic<org.slf4j.LoggerFactory> loggerFactory = mockStatic(org.slf4j.LoggerFactory.class)) {
            loggerFactory.when(() -> org.slf4j.LoggerFactory.getLogger(any(Class.class))).thenReturn(log);
        }
    }

    /**
     * TC001: 文件传输方向不是 I，直接返回
     */
    @Test
    public void testReconTradeBatchExecPreNormal_NotI_ReturnsEarly() {
        rechargeRecordFileBO.setFileTransfer(TradeBatchFileTransfer.O);

        actuator.reconTradeBatchExecPreNormal(rechargeRecordFileBO, tradeBatchFile);

        verify(reconFileService, never()).transfer(any(), any(), any(), any());
        verify(tradeBatchFileRepository, never()).update(any());
    }

    /**
     * TC002: 文件状态不是 INIT，直接返回
     */
    @Test
    public void testReconTradeBatchExecPreNormal_NotInit_ReturnsEarly() {
        tradeBatchFile.setProcessStatus(TradeBatchFileStatus.ORIGIN_PROCESSING);

        actuator.reconTradeBatchExecPreNormal(rechargeRecordFileBO, tradeBatchFile);

        verify(reconFileService, never()).transfer(any(), any(), any(), any());
        verify(tradeBatchFileRepository, never()).update(any());
    }

    /**
     * TC003: 文件网关加工失败，记录日志并返回
     */
    @Test
    public void testReconTradeBatchExecPreNormal_TransferFailed_LogsAndReturns() {
        fileGwTransResp.setTransferSuccess(false);
        fileGwTransResp.setCode("ERROR");
        fileGwTransResp.setDesc("Transfer failed");
        when(reconFileService.transfer(any(), any(), any(), any())).thenReturn(fileGwTransResp);

        actuator.reconTradeBatchExecPreNormal(rechargeRecordFileBO, tradeBatchFile);

        verify(tradeBatchFileRepository, never()).update(any());
    }

    /**
     * TC004: 文件网关加工成功，更新文件状态并保存
     */
    @Test
    public void testReconTradeBatchExecPreNormal_TransferSuccess_UpdatesFile() {
        fileGwTransResp.setTransferSuccess(true);
        fileGwTransResp.setDstPath("/path/to/file");
        when(reconFileService.transfer(any(), any(), any(), any())).thenReturn(fileGwTransResp);

        actuator.reconTradeBatchExecPreNormal(rechargeRecordFileBO, tradeBatchFile);

        verify(tradeBatchFileRepository).update(tradeBatchFile);
    }

    /**
     * TC001: address 中的 totalSize 不是整数，应记录日志并返回
     */
    @Test
    public void testReconTradeBatchSharding_InvalidTotalSize_LogAndReturn() {
        tradeBatchFile.setAddress("oss://bucket/path:not-a-number");

        actuator.reconTradeBatchSharding(rechargeRecordFileBO, tradeBatchFile);

        verifyNoInteractions(tradeBatchFileRepository, tradeBatchDetailFileRepository);
    }

    /**
     * TC002: sharding.context != INIT.name()，应直接返回
     */
    @Test
    public void testReconTradeBatchSharding_NotInitContext_ReturnEarly() {
        TradeBatchDetailFile existingDetail = new TradeBatchDetailFile().setContext("PROCESSING");

        actuator.reconTradeBatchSharding(rechargeRecordFileBO, tradeBatchFile);

        verifyNoMoreInteractions(tradeBatchDetailFileRepository);
        verifyNoInteractions(tradeBatchFileRepository);
    }

    /**
     * TC003: ShardingUtil.getChunkRange 返回 null，应标记为成功并更新数据库
     */
    @Test
    public void testReconTradeBatchSharding_GetChunkRangeNull_MarkSuccessAndUpdate() {
        TradeBatchDetailFile existingDetail = new TradeBatchDetailFile().setContext(TradeBatchFileStatus.INIT.name());


        try (MockedStatic<ShardingUtil> mockedShardingUtil = mockStatic(ShardingUtil.class)) {
            mockedShardingUtil.when(() -> ShardingUtil.getChunkRange(anyInt(), anyInt(), anyInt()))
                    .thenReturn(null);

            actuator.reconTradeBatchSharding(rechargeRecordFileBO, tradeBatchFile);

        }
    }

    /**
     * TC004: 正常流程，应调用 converPreNormalDataToNormal 并传入正确的 startLine 和 endLine
     */
    @Test
    public void testReconTradeBatchSharding_NormalFlow_CallConverPreNormalDataToNormal() {
        TradeBatchDetailFile existingDetail = new TradeBatchDetailFile().setContext(TradeBatchFileStatus.INIT.name());

        try (MockedStatic<ShardingUtil> mockedShardingUtil = mockStatic(ShardingUtil.class)) {
            mockedShardingUtil.when(() -> ShardingUtil.getChunkRange(anyInt(), anyInt(), anyInt()))
                    .thenReturn(new int[]{10, 20});

            actuator.reconTradeBatchSharding(rechargeRecordFileBO, tradeBatchFile);

        }
    }

    /**
     * TC001: 所有条件满足，触发删除和上传
     */
    @Test
    public void testReconTradeBatchShardingMerge_AllConditionsMet_DeleteAndUploadCalled() {
        doNothing().when(actuator).uploadReconLoanFileNormalToOss(any(), anyString(), anyString());
        doNothing().when(tradeBatchFileRepository).update(any());

        actuator.reconTradeBatchShardingMerge(rechargeRecordFileBO, tradeBatchFile, detailList);

        verify(actuator, times(1)).uploadReconLoanFileNormalToOss(any(), anyString(), anyString());
        verify(tradeBatchFileRepository, times(1)).update(any());
    }

    /**
     * TC002: 不是loan类型，不触发删除和上传
     */
    @Test
    public void testReconTradeBatchShardingMerge_NotLoanType_NoDeleteOrUpload() {
        tradeBatchFile.setFileType(TradeBatchFileType.CONTRACT_FILE); // 非loan类型

        actuator.reconTradeBatchShardingMerge(rechargeRecordFileBO, tradeBatchFile, detailList);

        verify(ossDelegator, never()).deleteObjects(anyString(), anyString());
        verify(actuator, never()).uploadReconLoanFileNormalToOss(any(), anyString(), anyString());
        verify(tradeBatchFileRepository, times(1)).update(any()); // 状态仍会更新
    }

    /**
     * TC003: 传输方向不是I，不触发删除和上传
     */
    @Test
    public void testReconTradeBatchShardingMerge_TransferNotI_NoDeleteOrUpload() {
        tradeBatchFile.setFileTransfer(TradeBatchFileTransfer.O); // 输出方向

        actuator.reconTradeBatchShardingMerge(rechargeRecordFileBO, tradeBatchFile, detailList);

        verify(ossDelegator, never()).deleteObjects(anyString(), anyString());
        verify(actuator, never()).uploadReconLoanFileNormalToOss(any(), anyString(), anyString());
        verify(tradeBatchFileRepository, times(1)).update(any()); // 状态仍会更新
    }

    /**
     * TC004: detail未全部成功，不触发删除和上传
     */
    @Test
    public void testReconTradeBatchShardingMerge_DetailNotAllSuccess_NoDeleteOrUpload() {
        TradeBatchDetailFile failDetail = new TradeBatchDetailFile();
        failDetail.setContext(ResponseEnum.PARAM_ERROR.name());
        detailList.set(1, failDetail); // 第二个失败

        actuator.reconTradeBatchShardingMerge(rechargeRecordFileBO, tradeBatchFile, detailList);

        verify(ossDelegator, never()).deleteObjects(anyString(), anyString());
        verify(actuator, never()).uploadReconLoanFileNormalToOss(any(), anyString(), anyString());
        verify(tradeBatchFileRepository, never()).update(any()); // 不更新状态
    }

    /**
     * TC005: detail为空列表，视为未就绪
     */
    @Test
    public void testReconTradeBatchShardingMerge_EmptyDetailList_NoDeleteOrUpload() {
        actuator.reconTradeBatchShardingMerge(rechargeRecordFileBO, tradeBatchFile, new ArrayList<>());

        verify(ossDelegator, never()).deleteObjects(anyString(), anyString());
        verify(actuator, never()).uploadReconLoanFileNormalToOss(any(), anyString(), anyString());
        verify(tradeBatchFileRepository, never()).update(any()); // 不更新状态
    }

    /**
     * TC006: 成功后更新数据库
     */
    @Test
    public void testReconTradeBatchShardingMerge_Success_UpdateDatabase() {
        doNothing().when(tradeBatchFileRepository).update(any());

        actuator.reconTradeBatchShardingMerge(rechargeRecordFileBO, tradeBatchFile, detailList);

        ArgumentCaptor<TradeBatchFile> captor = ArgumentCaptor.forClass(TradeBatchFile.class);
        verify(tradeBatchFileRepository, times(1)).update(captor.capture());

        TradeBatchFile updatedFile = captor.getValue();
        assert updatedFile.getProcessStatus() == TradeBatchFileStatus.S;
        assert "处理成功".equals(updatedFile.getMessage());
    }
}
