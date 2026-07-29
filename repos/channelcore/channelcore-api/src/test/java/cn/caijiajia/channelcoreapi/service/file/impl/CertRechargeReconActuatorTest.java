package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.constants.loan.CertificateType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.domain.loan.CertificateSyncBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.channelcoreapi.repository.CertificateDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.CertificateDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.CertificateDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.filegw.FileGwService;
import com.github.pagehelper.PageInfo;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CertRechargeReconActuator 单元测试
 *
 * <p>测试凭证文件回灌处理器的核心功能:</p>
 * <ol>
 *   <li>凭证文件分页处理</li>
 *   <li>借款记录批量查询优化（解决 N+1 问题）</li>
 *   <li>文件网关推送</li>
 *   <li>凭证同步到 loancore</li>
 *   <li>异常处理和重试机制</li>
 *   <li>边界条件和错误场景</li>
 * </ol>
 *
 * @author generated-test
 * @date 2025-11-20
 */
@RunWith(MockitoJUnitRunner.class)
public class CertRechargeReconActuatorTest {

    @InjectMocks
    private CertRechargeReconActuator certRechargeReconActuator;

    @Mock
    private CertificateDetailFileRepository certificateDetailFileRepository;

    @Mock
    private LendRecordRepository lendRecordRepository;

    @Mock
    private CertificateDetailFileMapper certificateDetailFileMapper;

    @Mock
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private ILoanDelegator loanDelegator;

    @Mock
    private FileGwService fileGwService;

    private TradeBatchFile tradeBatchFile;
    private TradeBatchDetailFile sharding;
    private RechargeReconFileBO rechargeReconFileBO;

    @Before
    public void setUp() {
        // 初始化基础测试数据
        tradeBatchFile = new TradeBatchFile()
                .setBatchNo("BATCH_20251120")
                .setChannel("RD_JSYH");

        sharding = new TradeBatchDetailFile()
                .setId(1L)
                .setBatchNo("BATCH_20251120")
                .setBatchUuid("uuid-123")
                .setChannel("RD_JSYH")
                .setContext(TradeBatchFileStatus.INIT.name());

        rechargeReconFileBO = new RechargeReconFileBO();
        rechargeReconFileBO.setStartDate(LocalDateTime.of(2025, 11, 20, 0, 0));

        // 默认 Mock delegatorFactory 返回 loanDelegator
        when(delegatorFactory.getDelegator(ILoanDelegator.class)).thenReturn(loanDelegator);
    }

    // ==================== 基本配置测试 ====================

    /**
     * 测试: 应返回正确的文件类型 CERT_FILE
     */
    @Test
    public void shouldReturnCorrectFileType() {
        // When & Then
        assertEquals(TradeBatchFileType.CERT_FILE, certRechargeReconActuator.getFileType());
    }

    /**
     * 测试: 应返回正确的文件传输方式 I (回灌)
     */
    @Test
    public void shouldReturnCorrectFileTransfer() {
        // When & Then
        assertEquals(TradeBatchFileTransfer.I, certRechargeReconActuator.getFileTransfer());
    }

    // ==================== 凭证处理主流程测试 ====================

    /**
     * 测试: 空数据时应直接更新分片状态为成功
     * 验证点:
     * - 空数据页时不触发任何业务逻辑
     * - 分片状态更新为 SUCCESS
     * - 不调用文件推送和凭证同步
     */
    @Test
    public void shouldUpdateShardingAsSuccessWhenNoData() {
        // Given: 空数据页
        PageInfo<CertificateDetailFile> emptyPage = createEmptyPage();
        when(certificateDetailFileRepository.findRechargeCertificateFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(emptyPage);

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 应更新分片状态为成功
        ArgumentCaptor<TradeBatchDetailFile> captor = ArgumentCaptor.forClass(TradeBatchDetailFile.class);
        verify(tradeBatchDetailFileRepository).update(captor.capture());
        assertEquals(ResponseEnum.SUCCESS.name(), captor.getValue().getContext());

        // 不应该调用任何业务处理
        verify(fileGwService, never()).transfer(any());
        verify(loanDelegator, never()).certificateSync(any());
    }

    /**
     * 测试: 成功处理单条放款凭证记录
     * 验证点:
     * - 正确设置 UID
     * - 文件网关推送成功
     * - loancore 凭证同步成功
     * - 状态更新为 SUCCESS
     */
    @Test
    public void shouldProcessSingleLoanCertSuccessfully() {
        // Given: 一条放款凭证记录
        CertificateDetailFile certDetail = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/loan_cert.pdf");
        LendRecord lendRecord = createLendRecord("UID_001", "ORDER_001", "LOAN_001");

        mockPageData(Collections.singletonList(certDetail), false);
        mockLendRecords(Collections.singletonList(lendRecord));
        mockFileGwTransferSuccess();
        mockCertificateSyncSuccess();

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 验证处理结果
        assertEquals("UID_001", certDetail.getUid());
        assertEquals(ResponseEnum.SUCCESS.name(), certDetail.getCode());
        assertEquals(ResponseEnum.SUCCESS.getMsg(), certDetail.getMessage());

        verify(certificateDetailFileRepository).updateById(certDetail);
        verify(fileGwService).transfer(any(FileGwTransferBO.class));
        verify(loanDelegator).certificateSync(anyList());
        verify(tradeBatchDetailFileRepository).update(any(TradeBatchDetailFile.class));
    }

    /**
     * 测试: 成功处理单条代偿凭证记录
     * 验证点:
     * - 代偿凭证类型正确传递
     * - 凭证同步 BO 构建正确
     */
    @Test
    public void shouldProcessSingleCompensationCertSuccessfully() {
        // Given: 一条代偿凭证记录
        CertificateDetailFile certDetail = createCertDetailFile(
                CertificateType.COMPENSATION, "COMP_001", "/oss/path/compensation_cert.pdf");
        LendRecord lendRecord = createLendRecord("UID_002", "ORDER_002", "COMP_001");

        mockPageData(Collections.singletonList(certDetail), false);
        mockLendRecords(Collections.singletonList(lendRecord));
        mockFileGwTransferSuccess();
        mockCertificateSyncSuccess();

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 验证凭证类型正确
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CertificateSyncBO>> captor = ArgumentCaptor.forClass(List.class);
        verify(loanDelegator).certificateSync(captor.capture());

        CertificateSyncBO syncBO = captor.getValue().get(0);
        assertEquals(CertificateType.COMPENSATION, syncBO.getCertificateType());
        assertEquals("UID_002", syncBO.getUid());
        assertEquals("ORDER_002", syncBO.getOrderNo());
        assertEquals("JSYH", syncBO.getBank());
    }

    /**
     * 测试: 成功处理回购凭证
     */
    @Test
    public void shouldProcessSingleBuybackCertSuccessfully() {
        // Given: 一条回购凭证记录
        CertificateDetailFile certDetail = createCertDetailFile(
                CertificateType.BUYBACK, "BUYBACK_001", "/oss/path/buyback_cert.pdf");
        LendRecord lendRecord = createLendRecord("UID_003", "ORDER_003", "BUYBACK_001");

        mockPageData(Collections.singletonList(certDetail), false);
        mockLendRecords(Collections.singletonList(lendRecord));
        mockFileGwTransferSuccess();
        mockCertificateSyncSuccess();

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 验证凭证类型正确
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CertificateSyncBO>> captor = ArgumentCaptor.forClass(List.class);
        verify(loanDelegator).certificateSync(captor.capture());

        CertificateSyncBO syncBO = captor.getValue().get(0);
        assertEquals(CertificateType.BUYBACK, syncBO.getCertificateType());
        assertEquals("UID_003", syncBO.getUid());
        assertEquals("ORDER_003", syncBO.getOrderNo());
    }

    /**
     * 测试: 批量处理多条凭证记录时应批量查询借款记录
     * 核心优化点: 解决 N+1 查询问题
     * 验证点:
     * - 只调用一次批量查询接口
     * - 所有记录都正确关联到借款记录
     * - 所有记录处理成功
     */
    @Test
    public void shouldBatchQueryLendRecordsToAvoidNPlusOneProblem() {
        // Given: 5条凭证记录
        List<CertificateDetailFile> certDetails = IntStream.range(1, 6)
                .mapToObj(i -> createCertDetailFile(
                        CertificateType.LOAN, "LOAN_00" + i, "/oss/path/cert" + i + ".pdf"))
                .collect(Collectors.toList());

        List<LendRecord> lendRecords = IntStream.range(1, 6)
                .mapToObj(i -> createLendRecord("UID_00" + i, "ORDER_00" + i, "LOAN_00" + i))
                .collect(Collectors.toList());

        mockPageData(certDetails, false);
        mockLendRecords(lendRecords);
        mockFileGwTransferSuccess();
        mockCertificateSyncSuccess();

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 应该只调用一次批量查询,而不是 N+1 查询
        ArgumentCaptor<List<String>> bizSerialsCaptor = ArgumentCaptor.forClass(List.class);
        verify(lendRecordRepository, times(1)).queryByChannelLoanIdsAndChannel(
                bizSerialsCaptor.capture(), eq("RD_JSYH"));

        // 验证查询参数包含所有 bizSerial
        List<String> capturedBizSerials = bizSerialsCaptor.getValue();
        assertTrue(capturedBizSerials.containsAll(
                Arrays.asList("LOAN_001", "LOAN_002", "LOAN_003", "LOAN_004", "LOAN_005")));

        // 所有记录都应该处理成功
        for (CertificateDetailFile detail : certDetails) {
            assertEquals(ResponseEnum.SUCCESS.name(), detail.getCode());
        }

        // 验证所有记录都调用了更新
        verify(certificateDetailFileRepository, times(5)).updateById(any(CertificateDetailFile.class));
    }

    /**
     * 测试: 找不到借款记录时应标记为失败
     * 验证点:
     * - 状态标记为 FILE_CONTRACT_RECORD_NOT_EXIST
     * - 不触发文件推送和凭证同步
     * - 记录更新到数据库
     */
    @Test
    public void shouldMarkAsFailedWhenLendRecordNotFound() {
        // Given: 凭证记录但无对应借款记录
        CertificateDetailFile certDetail = createCertDetailFile(
                CertificateType.LOAN, "LOAN_NOT_EXIST", "/oss/path/cert.pdf");

        mockPageData(Collections.singletonList(certDetail), false);
        when(lendRecordRepository.queryByChannelLoanIdsAndChannel(anyList(), anyString()))
                .thenReturn(Collections.emptyList());

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 应标记为记录不存在
        assertEquals(ResponseEnum.FILE_CONTRACT_RECORD_NOT_EXIST.name(), certDetail.getCode());
        assertEquals(ResponseEnum.FILE_CONTRACT_RECORD_NOT_EXIST.getMsg(), certDetail.getMessage());
        assertNull(certDetail.getUid()); // UID 应该为空

        verify(certificateDetailFileRepository).updateById(certDetail);
        verify(fileGwService, never()).transfer(any());
        verify(loanDelegator, never()).certificateSync(any());
    }

    /**
     * 测试: 文件网关推送失败时应标记为失败
     * 验证点:
     * - 捕获推送失败异常
     * - 标记为失败状态
     * - 不触发凭证同步
     */
    @Test
    public void shouldMarkAsFailedWhenFileGwTransferFailed() {
        // Given: 文件网关推送返回失败
        CertificateDetailFile certDetail = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/cert.pdf");
        LendRecord lendRecord = createLendRecord("UID_001", "ORDER_001", "LOAN_001");

        mockPageData(Collections.singletonList(certDetail), false);
        mockLendRecords(Collections.singletonList(lendRecord));

        FileGwTransferResponseBO failedResponse = new FileGwTransferResponseBO();
        failedResponse.setTransferSuccess(false);
        when(fileGwService.transfer(any())).thenReturn(failedResponse);

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 应标记为失败,不调用凭证同步
        assertEquals("UID_001", certDetail.getUid()); // UID 已设置
        assertNotEquals(ResponseEnum.SUCCESS.name(), certDetail.getCode());

        verify(fileGwService).transfer(any());
        verify(loanDelegator, never()).certificateSync(any());
        verify(certificateDetailFileRepository).updateById(certDetail);
    }

    /**
     * 测试: 文件网关推送返回 null 时应标记为失败
     */
    @Test
    public void shouldMarkAsFailedWhenFileGwTransferReturnsNull() {
        // Given: 文件网关推送返回 null
        CertificateDetailFile certDetail = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/cert.pdf");
        LendRecord lendRecord = createLendRecord("UID_001", "ORDER_001", "LOAN_001");

        mockPageData(Collections.singletonList(certDetail), false);
        mockLendRecords(Collections.singletonList(lendRecord));
        when(fileGwService.transfer(any())).thenReturn(null);

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 应标记为失败
        assertNotEquals(ResponseEnum.SUCCESS.name(), certDetail.getCode());
        verify(loanDelegator, never()).certificateSync(any());
    }

    /**
     * 测试: 凭证同步失败时应标记为失败
     * 验证点:
     * - 文件推送成功但凭证同步失败
     * - 标记为失败状态,消息为"凭证同步失败"
     */
    @Test
    public void shouldMarkAsFailedWhenCertSyncFailed() {
        // Given: 凭证同步返回失败
        CertificateDetailFile certDetail = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/cert.pdf");
        LendRecord lendRecord = createLendRecord("UID_001", "ORDER_001", "LOAN_001");

        mockPageData(Collections.singletonList(certDetail), false);
        mockLendRecords(Collections.singletonList(lendRecord));
        mockFileGwTransferSuccess();
        when(loanDelegator.certificateSync(anyList())).thenReturn(false);

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 应标记为失败
        assertNotEquals(ResponseEnum.SUCCESS.name(), certDetail.getCode());
        assertEquals("凭证同步失败", certDetail.getMessage());
        verify(certificateDetailFileRepository).updateById(certDetail);
    }

    // ==================== 分页处理测试 ====================

    /**
     * 测试: 分页处理大数据集
     * 验证点:
     * - 正确处理多页数据
     * - 每页数据都会触发批量查询
     */
    @Test
    public void shouldHandlePaginationForLargeDataset() {
        // Given: 第一页1000条(满页),第二页500条(非满页)
        List<CertificateDetailFile> page1 = IntStream.range(1, 1001)
                .mapToObj(i -> createCertDetailFile(
                        CertificateType.LOAN, "LOAN_" + i, "/oss/path/cert" + i + ".pdf"))
                .collect(Collectors.toList());

        List<CertificateDetailFile> page2 = IntStream.range(1001, 1501)
                .mapToObj(i -> createCertDetailFile(
                        CertificateType.LOAN, "LOAN_" + i, "/oss/path/cert" + i + ".pdf"))
                .collect(Collectors.toList());

        PageInfo<CertificateDetailFile> firstPage = createPageInfo(page1);
        PageInfo<CertificateDetailFile> secondPage = createPageInfo(page2);

        when(certificateDetailFileRepository.findRechargeCertificateFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(firstPage, secondPage);

        // Mock 空的借款记录(简化测试,只验证分页逻辑)
        when(lendRecordRepository.queryByChannelLoanIdsAndChannel(anyList(), anyString()))
                .thenReturn(Collections.emptyList());

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 10000);

        // Then: 应该查询两次(两页数据)
        verify(certificateDetailFileRepository, times(2))
                .findRechargeCertificateFileByPage(anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt());

        // 应该调用两次批量查询借款记录(每页一次)
        verify(lendRecordRepository, times(2))
                .queryByChannelLoanIdsAndChannel(anyList(), anyString());
    }

    /**
     * 测试: 达到最大查询次数时应停止并记录警告
     * 验证点:
     * - 最多查询 MAX_SELECT_NUM (10) 次
     * - 即使还有数据也会停止
     */
    @Test
    public void shouldStopAtMaxSelectNum() {
        // Given: 持续返回满页数据(模拟超大数据集)
        List<CertificateDetailFile> fullPage = IntStream.range(1, 1001)
                .mapToObj(i -> createCertDetailFile(
                        CertificateType.LOAN, "LOAN_" + i, "/oss/path/cert" + i + ".pdf"))
                .collect(Collectors.toList());

        PageInfo<CertificateDetailFile> pageInfo = createPageInfo(fullPage);
        when(certificateDetailFileRepository.findRechargeCertificateFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(pageInfo);

        when(lendRecordRepository.queryByChannelLoanIdsAndChannel(anyList(), anyString()))
                .thenReturn(Collections.emptyList());

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 100000);

        // Then: 应该最多查询10次(MAX_SELECT_NUM)
        verify(certificateDetailFileRepository, atMost(10))
                .findRechargeCertificateFileByPage(anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt());
    }

    // ==================== 异常处理测试 ====================

    /**
     * 测试: 处理过程中出现业务异常应继续处理后续记录
     * 验证点:
     * - 第一条记录抛业务异常
     * - 记录异常信息后继续处理第二条
     * - 第二条记录正常处理
     */
    @Test
    public void shouldContinueProcessingWhenBusinessExceptionOccurs() {
        // Given: 两条记录,第一条会抛业务异常
        CertificateDetailFile cert1 = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/cert1.pdf");
        CertificateDetailFile cert2 = createCertDetailFile(
                CertificateType.LOAN, "LOAN_002", "/oss/path/cert2.pdf");

        List<LendRecord> lendRecords = Arrays.asList(
                createLendRecord("UID_001", "ORDER_001", "LOAN_001"),
                createLendRecord("UID_002", "ORDER_002", "LOAN_002")
        );

        mockPageData(Arrays.asList(cert1, cert2), false);
        mockLendRecords(lendRecords);

        // 第一次调用抛业务异常,第二次成功
        when(fileGwService.transfer(any()))
                .thenThrow(new ApiBizException(ResponseEnum.SETTLE_CERT_TRANSFER_ERROR, "推送失败"))
                .thenReturn(createSuccessTransferResponse());

        when(loanDelegator.certificateSync(anyList())).thenReturn(true);

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 第一条失败,第二条成功
        assertEquals(String.valueOf(ResponseEnum.SETTLE_CERT_TRANSFER_ERROR.getCode()), cert1.getCode());
        assertTrue(cert1.getMessage().contains("业务异常"));
        assertEquals(ResponseEnum.SUCCESS.name(), cert2.getCode());

        // 两条记录都应该更新
        verify(certificateDetailFileRepository, times(2)).updateById(any(CertificateDetailFile.class));
    }

    /**
     * 测试: 处理过程中出现系统异常应中断处理并抛出异常
     * 验证点:
     * - 系统异常应该向上抛出
     * - 触发事务回滚
     */
    @Test(expected = RuntimeException.class)
    public void shouldThrowExceptionWhenSystemErrorOccurs() {
        // Given: 系统异常
        CertificateDetailFile cert1 = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/cert1.pdf");
        LendRecord lendRecord = createLendRecord("UID_001", "ORDER_001", "LOAN_001");

        mockPageData(Collections.singletonList(cert1), false);
        mockLendRecords(Collections.singletonList(lendRecord));

        // Mock 系统异常(非 ApiBizException)
        when(fileGwService.transfer(any()))
                .thenThrow(new RuntimeException("Database connection lost"));

        // When & Then: 应该抛出异常
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);
    }

    /**
     * 测试: 文件网关抛出异常时应捕获并标记为失败
     */
    @Test
    public void shouldCatchExceptionFromFileGwAndMarkAsFailed() {
        // Given
        CertificateDetailFile certDetail = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/cert.pdf");
        LendRecord lendRecord = createLendRecord("UID_001", "ORDER_001", "LOAN_001");

        mockPageData(Collections.singletonList(certDetail), false);
        mockLendRecords(Collections.singletonList(lendRecord));

        // 文件网关抛异常
        when(fileGwService.transfer(any()))
                .thenThrow(new RuntimeException("Network timeout"));

        // When
        try {
            certRechargeReconActuator.converPreNormalDataToNormal(
                    rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);
            fail("Should throw RuntimeException");
        } catch (RuntimeException e) {
            // Expected
            assertTrue(e.getMessage().contains("系统异常"));
        }
    }

    /**
     * 测试: 部分记录成功部分失败时不应更新分片状态为成功
     * 验证点:
     * - 有失败记录时,hasError 为 true
     * - 不会将分片状态更新为 SUCCESS
     */
    @Test
    public void shouldNotUpdateShardingAsSuccessWhenPartialFailure() {
        // Given: 两条记录,一条成功一条失败(找不到借款记录)
        CertificateDetailFile cert1 = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/cert1.pdf");
        CertificateDetailFile cert2 = createCertDetailFile(
                CertificateType.LOAN, "LOAN_NOT_EXIST", "/oss/path/cert2.pdf");

        List<LendRecord> lendRecords = Collections.singletonList(
                createLendRecord("UID_001", "ORDER_001", "LOAN_001")
        );

        mockPageData(Arrays.asList(cert1, cert2), false);
        mockLendRecords(lendRecords);
        mockFileGwTransferSuccess();
        mockCertificateSyncSuccess();

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 应该更新分片,但不是 SUCCESS 状态
        verify(tradeBatchDetailFileRepository, never()).update(argThat(detail ->
                ResponseEnum.SUCCESS.name().equals(detail.getContext())
        ));
    }

    /**
     * 测试: 所有记录成功时应更新分片状态为成功
     */
    @Test
    public void shouldUpdateShardingAsSuccessWhenAllRecordsSucceed() {
        // Given: 所有记录都成功
        CertificateDetailFile cert1 = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/cert1.pdf");
        CertificateDetailFile cert2 = createCertDetailFile(
                CertificateType.LOAN, "LOAN_002", "/oss/path/cert2.pdf");

        List<LendRecord> lendRecords = Arrays.asList(
                createLendRecord("UID_001", "ORDER_001", "LOAN_001"),
                createLendRecord("UID_002", "ORDER_002", "LOAN_002")
        );

        mockPageData(Arrays.asList(cert1, cert2), false);
        mockLendRecords(lendRecords);
        mockFileGwTransferSuccess();
        mockCertificateSyncSuccess();

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 应该更新分片状态为 SUCCESS
        ArgumentCaptor<TradeBatchDetailFile> captor = ArgumentCaptor.forClass(TradeBatchDetailFile.class);
        verify(tradeBatchDetailFileRepository).update(captor.capture());
        assertEquals(ResponseEnum.SUCCESS.name(), captor.getValue().getContext());
    }

    // ==================== 批量插入测试 ====================

    /**
     * 测试: 应调用 certificateDetailFileMapper 进行批量插入
     */
    @Test
    public void shouldCallMapperForBatchInsert() {
        // Given: 批量数据
        List<CertificateDetailFile> certDetails = Arrays.asList(
                createCertDetailFile(CertificateType.LOAN, "LOAN_001", "/oss/path/cert1.pdf"),
                createCertDetailFile(CertificateType.LOAN, "LOAN_002", "/oss/path/cert2.pdf")
        );

        when(certificateDetailFileMapper.batchInsertonDupkeyUpd(anyList())).thenReturn(2);

        // When: 执行插入
        int result = certRechargeReconActuator.insertOrUpd(certDetails);

        // Then: 验证调用
        assertEquals(2, result);
        verify(certificateDetailFileMapper).batchInsertonDupkeyUpd(certDetails);
    }

    /**
     * 测试: 批量插入空列表应返回0
     */
    @Test
    public void shouldReturnZeroWhenBatchInsertEmptyList() {
        // Given: 空列表
        List<CertificateDetailFile> emptyList = Collections.emptyList();
        when(certificateDetailFileMapper.batchInsertonDupkeyUpd(emptyList)).thenReturn(0);

        // When: 执行插入
        int result = certRechargeReconActuator.insertOrUpd(emptyList);

        // Then
        assertEquals(0, result);
    }

    // ==================== uploadReconLoanFileNormalToOss 测试 ====================

    /**
     * 测试: uploadReconLoanFileNormalToOss 方法应该是空实现
     * 凭证文件不需要上传到 OSS
     */
    @Test
    public void shouldNotUploadCertFileToOss() {
        // Given & When: 调用方法
        certRechargeReconActuator.uploadReconLoanFileNormalToOss(
                tradeBatchFile, "/local/path/file.txt", "cert_file.txt");

        // Then: 不应该有任何异常,方法为空实现
        // No exception thrown - method is empty implementation
    }

    // ==================== 边界条件测试 ====================

    /**
     * 测试: bizSerial 为 null 时应跳过
     */
    @Test
    public void shouldSkipRecordsWithNullBizSerial() {
        // Given: bizSerial 为 null 的记录
        CertificateDetailFile certDetail = createCertDetailFile(
                CertificateType.LOAN, null, "/oss/path/cert.pdf");

        mockPageData(Collections.singletonList(certDetail), false);
        when(lendRecordRepository.queryByChannelLoanIdsAndChannel(anyList(), anyString()))
                .thenReturn(Collections.emptyList());

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 应该调用批量查询,但参数为空列表
        ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);
        verify(lendRecordRepository).queryByChannelLoanIdsAndChannel(captor.capture(), anyString());
        assertTrue(captor.getValue().isEmpty());
    }

    /**
     * 测试: 去重相同的 bizSerial
     */
    @Test
    public void shouldDeduplicateBizSerials() {
        // Given: 两条记录有相同的 bizSerial
        CertificateDetailFile cert1 = createCertDetailFile(
                CertificateType.LOAN, "LOAN_001", "/oss/path/cert1.pdf");
        CertificateDetailFile cert2 = createCertDetailFile(
                CertificateType.COMPENSATION, "LOAN_001", "/oss/path/cert2.pdf");

        List<LendRecord> lendRecords = Collections.singletonList(
                createLendRecord("UID_001", "ORDER_001", "LOAN_001")
        );

        mockPageData(Arrays.asList(cert1, cert2), false);
        mockLendRecords(lendRecords);
        mockFileGwTransferSuccess();
        mockCertificateSyncSuccess();

        // When: 执行处理
        certRechargeReconActuator.converPreNormalDataToNormal(
                rechargeReconFileBO, sharding, tradeBatchFile, 1, 1000);

        // Then: 批量查询只应该包含一个 LOAN_001
        ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);
        verify(lendRecordRepository).queryByChannelLoanIdsAndChannel(captor.capture(), anyString());
        assertEquals(1, captor.getValue().size());
        assertEquals("LOAN_001", captor.getValue().get(0));
    }

    // ==================== Helper Methods ====================

    /**
     * 创建凭证详情文件对象
     */
    private CertificateDetailFile createCertDetailFile(CertificateType certType, String bizSerial, String filePath) {
        CertificateDetailFile file = new CertificateDetailFile();
        file.setId(1L);
        file.setCertificateType(certType);
        file.setBizSerial(bizSerial);
        file.setFilePath(filePath);
        file.setBatchNo(tradeBatchFile.getBatchNo());
        file.setBucketName("channelcore-cert");
        file.setCode(TradeBatchFileStatus.INIT.name());
        return file;
    }

    /**
     * 创建借款记录
     */
    private LendRecord createLendRecord(String uid, String orderNo, String channelLoanId) {
        LendRecord record = new LendRecord();
        record.setUid(uid);
        record.setOrderNo(orderNo);
        record.setChannelLoanId(channelLoanId);
        record.setChannel("RD_JSYH");
        record.setBank("JSYH");
        return record;
    }

    /**
     * 创建空分页对象
     */
    private PageInfo<CertificateDetailFile> createEmptyPage() {
        PageInfo<CertificateDetailFile> page = new PageInfo<>();
        page.setList(Collections.emptyList());
        return page;
    }

    /**
     * 创建分页信息
     */
    private PageInfo<CertificateDetailFile> createPageInfo(List<CertificateDetailFile> list) {
        PageInfo<CertificateDetailFile> page = new PageInfo<>();
        page.setList(list);
        return page;
    }

    /**
     * Mock 分页数据查询
     */
    private void mockPageData(List<CertificateDetailFile> data, boolean hasNextPage) {
        PageInfo<CertificateDetailFile> page = createPageInfo(data);
        when(certificateDetailFileRepository.findRechargeCertificateFileByPage(
                anyString(), anyString(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(page);
    }

    /**
     * Mock 批量查询借款记录
     */
    private void mockLendRecords(List<LendRecord> lendRecords) {
        when(lendRecordRepository.queryByChannelLoanIdsAndChannel(anyList(), anyString()))
                .thenReturn(lendRecords);
    }

    /**
     * Mock 文件网关推送成功
     */
    private void mockFileGwTransferSuccess() {
        FileGwTransferResponseBO response = createSuccessTransferResponse();
        when(fileGwService.transfer(any())).thenReturn(response);
    }

    /**
     * 创建成功的传输响应
     */
    private FileGwTransferResponseBO createSuccessTransferResponse() {
        FileGwTransferResponseBO response = new FileGwTransferResponseBO();
        response.setTransferSuccess(true);
        response.setDstPath("/oss/dst/path/cert.pdf");
        return response;
    }

    /**
     * Mock 凭证同步成功
     */
    private void mockCertificateSyncSuccess() {
        when(loanDelegator.certificateSync(anyList())).thenReturn(true);
    }
}