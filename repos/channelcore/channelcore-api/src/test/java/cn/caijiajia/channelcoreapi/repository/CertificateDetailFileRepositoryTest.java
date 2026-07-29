package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.loan.CertificateType;
import cn.caijiajia.channelcoreapi.repository.mapper.CertificateDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.CertificateDetailFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * CertificateDetailFileRepository 单元测试
 *
 * <p>测试凭证记录 Repository 的核心功能:</p>
 * <ol>
 *   <li>批量保存或更新</li>
 *   <li>多条件查询凭证记录</li>
 *   <li>根据 UID 查询</li>
 *   <li>根据订单号查询</li>
 *   <li>统计凭证数量</li>
 *   <li>根据 ID 更新</li>
 *   <li>分页查询</li>
 *   <li>按行号区间查询</li>
 * </ol>
 *
 * @author generated-test
 * @date 2025-11-20
 */
class CertificateDetailFileRepositoryTest {

    @InjectMocks
    private CertificateDetailFileRepository repository;

    @Mock
    private CertificateDetailFileMapper certificateDetailFileMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ==================== batchSaveOrUpdate 测试 ====================

    /**
     * 测试: 批量保存或更新成功
     */
    @Test
    void testBatchSaveOrUpdate_Success() {
        // Given
        List<CertificateDetailFile> details = Arrays.asList(
                createCertDetailFile("BATCH001", "LOAN_001", CertificateType.LOAN),
                createCertDetailFile("BATCH001", "LOAN_002", CertificateType.LOAN)
        );

        when(certificateDetailFileMapper.batchInsertonDupkeyUpd(anyList())).thenReturn(2);

        // When
        int result = repository.batchSaveOrUpdate(details);

        // Then
        assertEquals(2, result);
        verify(certificateDetailFileMapper).batchInsertonDupkeyUpd(details);
    }

    /**
     * 测试: 批量保存空列表返回0
     */
    @Test
    void testBatchSaveOrUpdate_EmptyList() {
        // Given
        List<CertificateDetailFile> emptyList = Collections.emptyList();
        when(certificateDetailFileMapper.batchInsertonDupkeyUpd(emptyList)).thenReturn(0);

        // When
        int result = repository.batchSaveOrUpdate(emptyList);

        // Then
        assertEquals(0, result);
        verify(certificateDetailFileMapper).batchInsertonDupkeyUpd(emptyList);
    }

    // ==================== findCertificateDetailFile 测试 ====================

    /**
     * 测试: 根据完整条件查询凭证记录成功
     */
    @Test
    void testFindCertificateDetailFile_WithAllParams_Success() {
        // Given
        String batchNo = "BATCH001";
        String channel = "RD_JSYH";
        String certificateType = "LOAN";
        String bizSerial = "BIZ001";

        List<CertificateDetailFile> mockList = Arrays.asList(
                createCertDetailFile(batchNo, bizSerial, CertificateType.LOAN)
        );

        when(certificateDetailFileMapper.queryCertificateDetailFile(
                batchNo, channel, certificateType, bizSerial))
                .thenReturn(mockList);

        // When
        List<CertificateDetailFile> result = repository.findCertificateDetailFile(
                batchNo, channel, certificateType, bizSerial);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(batchNo, result.get(0).getBatchNo());
        assertEquals(bizSerial, result.get(0).getBizSerial());

        verify(certificateDetailFileMapper).queryCertificateDetailFile(
                batchNo, channel, certificateType, bizSerial);
    }

    /**
     * 测试: 查询不到记录返回空列表
     */
    @Test
    void testFindCertificateDetailFile_NoRecordFound() {
        // Given
        when(certificateDetailFileMapper.queryCertificateDetailFile(
                anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        // When
        List<CertificateDetailFile> result = repository.findCertificateDetailFile(
                "BATCH001", "RD_JSYH", "LOAN", "BIZ001");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试: 部分参数为 null 时也能正常查询
     */
    @Test
    void testFindCertificateDetailFile_WithNullParams() {
        // Given
        String batchNo = "BATCH001";
        String channel = "RD_JSYH";

        when(certificateDetailFileMapper.queryCertificateDetailFile(
                eq(batchNo), eq(channel), isNull(), isNull()))
                .thenReturn(Collections.emptyList());

        // When
        List<CertificateDetailFile> result = repository.findCertificateDetailFile(
                batchNo, channel, null, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(certificateDetailFileMapper).queryCertificateDetailFile(
                batchNo, channel, null, null);
    }

    // ==================== findByUid 测试 ====================

    /**
     * 测试: 根据 UID 查询凭证记录成功
     */
    @Test
    void testFindByUid_Success() {
        // Given
        String uid = "UID_001";
        String certificateType = "LOAN";

        CertificateDetailFile mockFile = createCertDetailFile("BATCH001", "BIZ001", CertificateType.LOAN);
        mockFile.setUid(uid);

        when(certificateDetailFileMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Arrays.asList(mockFile));

        // When
        List<CertificateDetailFile> result = repository.findByUid(uid, certificateType);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(uid, result.get(0).getUid());

        verify(certificateDetailFileMapper).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试: 根据 UID 查询不到记录
     */
    @Test
    void testFindByUid_NoRecordFound() {
        // Given
        when(certificateDetailFileMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<CertificateDetailFile> result = repository.findByUid("UID_NOT_EXIST", "LOAN");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试: 根据 UID 查询到多条记录
     */
    @Test
    void testFindByUid_MultipleRecords() {
        // Given
        String uid = "UID_001";
        String certificateType = "LOAN";

        List<CertificateDetailFile> mockList = Arrays.asList(
                createCertDetailFile("BATCH001", "BIZ001", CertificateType.LOAN),
                createCertDetailFile("BATCH001", "BIZ002", CertificateType.LOAN)
        );
        mockList.forEach(file -> file.setUid(uid));

        when(certificateDetailFileMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockList);

        // When
        List<CertificateDetailFile> result = repository.findByUid(uid, certificateType);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        result.forEach(file -> assertEquals(uid, file.getUid()));
    }

    // ==================== findByBillNo 测试 ====================

    /**
     * 测试: 根据订单号查询凭证记录成功
     */
    @Test
    void testFindByBillNo_Success() {
        // Given
        String billNo = "ORDER_001";
        String certificateType = "COMPENSATION";

        CertificateDetailFile mockFile = createCertDetailFile("BATCH001", "BIZ001", CertificateType.COMPENSATION);
        mockFile.setBillNo(billNo);

        when(certificateDetailFileMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Arrays.asList(mockFile));

        // When
        List<CertificateDetailFile> result = repository.findByBillNo(billNo, certificateType);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(billNo, result.get(0).getBillNo());

        verify(certificateDetailFileMapper).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试: 根据订单号查询不到记录
     */
    @Test
    void testFindByBillNo_NoRecordFound() {
        // Given
        when(certificateDetailFileMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<CertificateDetailFile> result = repository.findByBillNo("ORDER_NOT_EXIST", "LOAN");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== countCertificateDetailFile 测试 ====================

    /**
     * 测试: 统计凭证数量成功
     */
    @Test
    void testCountCertificateDetailFile_Success() {
        // Given
        String channel = "RD_JSYH";
        String batchNo = "BATCH001";
        String certificateType = "LOAN";
        List<String> codeList = Arrays.asList("SUCCESS", "INIT");

        when(certificateDetailFileMapper.countByCondition(any(Condition.class)))
                .thenReturn(10L);

        // When
        long count = repository.countCertificateDetailFile(channel, batchNo, certificateType, codeList);

        // Then
        assertEquals(10L, count);
        verify(certificateDetailFileMapper).countByCondition(any(Condition.class));
    }

    /**
     * 测试: 统计结果为0
     */
    @Test
    void testCountCertificateDetailFile_ZeroCount() {
        // Given
        when(certificateDetailFileMapper.countByCondition(any(Condition.class)))
                .thenReturn(0L);

        // When
        long count = repository.countCertificateDetailFile(
                "RD_JSYH", "BATCH001", "LOAN", Arrays.asList("SUCCESS"));

        // Then
        assertEquals(0L, count);
    }

    /**
     * 测试: 统计多个状态码的记录
     */
    @Test
    void testCountCertificateDetailFile_MultipleStatusCodes() {
        // Given
        List<String> codeList = Arrays.asList("SUCCESS", "INIT", "FAILED");

        when(certificateDetailFileMapper.countByCondition(any(Condition.class)))
                .thenReturn(150L);

        // When
        long count = repository.countCertificateDetailFile(
                "RD_JSYH", "BATCH001", "LOAN", codeList);

        // Then
        assertEquals(150L, count);
        verify(certificateDetailFileMapper).countByCondition(any(Condition.class));
    }

    // ==================== updateById 测试 ====================

    /**
     * 测试: 根据 ID 更新成功
     */
    @Test
    void testUpdateById_Success() {
        // Given
        CertificateDetailFile file = createCertDetailFile("BATCH001", "BIZ001", CertificateType.LOAN);
        file.setId(1L);
        file.setCode("SUCCESS");
        file.setMessage("处理成功");
        file.setUpdatedAt(LocalDateTime.now());

        doNothing().when(certificateDetailFileMapper).updateByPrimaryKey(any());

        // When
        repository.updateById(file);

        // Then
        assertNotNull(file.getUpdatedAt());
        verify(certificateDetailFileMapper).updateByPrimaryKey(file);
    }

    /**
     * 测试: 更新时自动设置 updatedAt
     */
    @Test
    void testUpdateById_AutoSetUpdatedAt() {
        // Given
        CertificateDetailFile file = createCertDetailFile("BATCH001", "BIZ001", CertificateType.LOAN);
        file.setId(1L);
        file.setUpdatedAt(null); // 未设置更新时间

        doNothing().when(certificateDetailFileMapper).updateByPrimaryKey(any());

        // When
        repository.updateById(file);

        // Then
        assertNotNull(file.getUpdatedAt(), "updatedAt should be automatically set");
        verify(certificateDetailFileMapper).updateByPrimaryKey(file);
    }

    /**
     * 测试: 更新时不覆盖已设置的 updatedAt
     */
    @Test
    void testUpdateById_PreserveExistingUpdatedAt() {
        // Given
        LocalDateTime existingTime = LocalDateTime.of(2025, 11, 20, 10, 0);
        CertificateDetailFile file = createCertDetailFile("BATCH001", "BIZ001", CertificateType.LOAN);
        file.setId(1L);
        file.setUpdatedAt(existingTime);

        doNothing().when(certificateDetailFileMapper).updateByPrimaryKey(any());

        // When
        repository.updateById(file);

        // Then
        assertEquals(existingTime, file.getUpdatedAt(), "Existing updatedAt should be preserved");
        verify(certificateDetailFileMapper).updateByPrimaryKey(file);
    }

    // ==================== findRechargeCertificateFileByPage 测试 ====================

    /**
     * 测试: 分页查询凭证文件成功
     */
    @Test
    void testFindRechargeCertificateFileByPage_Success() {
        // Given
        String batchNo = "BATCH001";
        String code = "INIT";
        int page = 1;
        int pageSize = 10;
        Integer startLine = 1;
        Integer endLine = 100;

        List<CertificateDetailFile> mockList = Arrays.asList(
                createCertDetailFile(batchNo, "BIZ001", CertificateType.LOAN),
                createCertDetailFile(batchNo, "BIZ002", CertificateType.LOAN)
        );

        when(certificateDetailFileMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(mockList);

        // When
        PageInfo<CertificateDetailFile> result = repository.findRechargeCertificateFileByPage(
                batchNo, code, page, pageSize, startLine, endLine);

        // Then
        assertNotNull(result);
        assertNotNull(result.getList());
        assertEquals(2, result.getList().size());
    }

    /**
     * 测试: 分页查询空结果
     */
    @Test
    void testFindRechargeCertificateFileByPage_EmptyResult() {
        // Given
        when(certificateDetailFileMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        // When
        PageInfo<CertificateDetailFile> result = repository.findRechargeCertificateFileByPage(
                "BATCH001", "INIT", 1, 10, 1, 100);

        // Then
        assertNotNull(result);
        assertTrue(result.getList().isEmpty());
    }

    /**
     * 测试: 分页查询不指定行号区间
     */
    @Test
    void testFindRechargeCertificateFileByPage_WithoutLineRange() {
        // Given
        List<CertificateDetailFile> mockList = Arrays.asList(
                createCertDetailFile("BATCH001", "BIZ001", CertificateType.LOAN)
        );

        when(certificateDetailFileMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(mockList);

        // When
        PageInfo<CertificateDetailFile> result = repository.findRechargeCertificateFileByPage(
                "BATCH001", "INIT", 1, 10, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getList().size());
    }

    // ==================== findCertificateByCodeAndIntervalLine 测试 ====================

    /**
     * 测试: 按行号区间查询成功
     */
    @Test
    void testFindCertificateByCodeAndIntervalLine_WithLineRange_Success() {
        // Given
        String batchNo = "BATCH001";
        String code = "INIT";
        Integer startLine = 1;
        Integer endLine = 100;

        CertificateDetailFile file1 = createCertDetailFile(batchNo, "BIZ001", CertificateType.LOAN);
        file1.setLineNo(50);
        CertificateDetailFile file2 = createCertDetailFile(batchNo, "BIZ002", CertificateType.LOAN);
        file2.setLineNo(75);

        List<CertificateDetailFile> mockList = Arrays.asList(file1, file2);

        when(certificateDetailFileMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(mockList);

        // When
        List<CertificateDetailFile> result = repository.findCertificateByCodeAndIntervalLine(
                batchNo, code, startLine, endLine);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(certificateDetailFileMapper).findAllByConditionHints(
                any(Condition.class), any(Hints.class));
    }

    /**
     * 测试: 不指定行号区间查询
     */
    @Test
    void testFindCertificateByCodeAndIntervalLine_WithoutLineRange() {
        // Given
        String batchNo = "BATCH001";
        String code = "SUCCESS";

        List<CertificateDetailFile> mockList = Arrays.asList(
                createCertDetailFile(batchNo, "BIZ001", CertificateType.LOAN),
                createCertDetailFile(batchNo, "BIZ002", CertificateType.LOAN),
                createCertDetailFile(batchNo, "BIZ003", CertificateType.LOAN)
        );

        when(certificateDetailFileMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(mockList);

        // When
        List<CertificateDetailFile> result = repository.findCertificateByCodeAndIntervalLine(
                batchNo, code, null, null);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(certificateDetailFileMapper).findAllByConditionHints(
                any(Condition.class), any(Hints.class));
    }

    /**
     * 测试: 查询空结果
     */
    @Test
    void testFindCertificateByCodeAndIntervalLine_NoRecordFound() {
        // Given
        when(certificateDetailFileMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<CertificateDetailFile> result = repository.findCertificateByCodeAndIntervalLine(
                "BATCH001", "FAILED", 1, 100);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试: 只指定 startLine 时应走无区间分支
     */
    @Test
    void testFindCertificateByCodeAndIntervalLine_OnlyStartLine() {
        // Given
        when(certificateDetailFileMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<CertificateDetailFile> result = repository.findCertificateByCodeAndIntervalLine(
                "BATCH001", "INIT", 1, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(certificateDetailFileMapper).findAllByConditionHints(
                any(Condition.class), any(Hints.class));
    }

    /**
     * 测试: 只指定 endLine 时应走无区间分支
     */
    @Test
    void testFindCertificateByCodeAndIntervalLine_OnlyEndLine() {
        // Given
        when(certificateDetailFileMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<CertificateDetailFile> result = repository.findCertificateByCodeAndIntervalLine(
                "BATCH001", "INIT", null, 100);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(certificateDetailFileMapper).findAllByConditionHints(
                any(Condition.class), any(Hints.class));
    }

    // ==================== 异常场景测试 ====================

    /**
     * 测试: Mapper 抛出异常时的处理
     */
    @Test
    void testBatchSaveOrUpdate_MapperThrowsException() {
        // Given
        List<CertificateDetailFile> details = Arrays.asList(
                createCertDetailFile("BATCH001", "BIZ001", CertificateType.LOAN)
        );

        when(certificateDetailFileMapper.batchInsertonDupkeyUpd(anyList()))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            repository.batchSaveOrUpdate(details);
        });
    }

    /**
     * 测试: 查询时 Mapper 抛出异常
     */
    @Test
    void testFindByUid_MapperThrowsException() {
        // Given
        when(certificateDetailFileMapper.findAllByCondition(any(Condition.class)))
                .thenThrow(new RuntimeException("Database connection lost"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            repository.findByUid("UID_001", "LOAN");
        });
    }

    // ==================== Helper Methods ====================

    /**
     * 创建凭证详情文件对象
     */
    private CertificateDetailFile createCertDetailFile(String batchNo, String bizSerial, CertificateType certType) {
        CertificateDetailFile file = new CertificateDetailFile();
        file.setId(1L);
        file.setBatchNo(batchNo);
        file.setChannel("RD_JSYH");
        file.setBizSerial(bizSerial);
        file.setUid("UID_001");
        file.setBillNo("ORDER_001");
        file.setBank("JSYH");
        file.setCertificateType(certType);
        file.setBucketName("cert-bucket");
        file.setFilePath("/oss/path/" + bizSerial + ".pdf");
        file.setLineNo(1);
        file.setCode("INIT");
        file.setMessage("初始化");
        file.setCreatedAt(LocalDateTime.now());
        file.setUpdatedAt(LocalDateTime.now());
        return file;
    }
}