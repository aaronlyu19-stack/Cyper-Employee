package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * LendRecordService 单元测试
 *
 * @author wangtaotao
 * @date 2025/11/11
 */
public class LendRecordServiceTest {

    @InjectMocks
    private LendRecordService lendRecordService;

    @Mock
    private LendRecordRepository lendRecordRepository;

    private AutoCloseable closeable;

    @Before
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @After
    public void tearDown() throws Exception {
        closeable.close();
    }

    // ==================== queryFirstByChannelAndUid ====================

    @Test
    public void testQueryFirstByChannelAndUid_Success() {
        // Given
        String channel = "TEST_CHANNEL";
        String uid = "user_123";
        LendRecord expected = new LendRecord().setId(1L).setChannel(channel).setUid(uid);

        when(lendRecordRepository.queryFirstByChannelAndUid(channel, uid)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryFirstByChannelAndUid(channel, uid);

        // Then
        assertNotNull(actual);
        assertEquals(expected.getId(), actual.getId());
        verify(lendRecordRepository, times(1)).queryFirstByChannelAndUid(channel, uid);
    }

    @Test
    public void testQueryFirstByChannelAndUid_NotFound() {
        // Given
        String channel = "TEST_CHANNEL";
        String uid = "user_123";

        when(lendRecordRepository.queryFirstByChannelAndUid(channel, uid)).thenReturn(null);

        // When
        LendRecord actual = lendRecordService.queryFirstByChannelAndUid(channel, uid);

        // Then
        assertNull(actual);
        verify(lendRecordRepository, times(1)).queryFirstByChannelAndUid(channel, uid);
    }

    // ==================== queryLastByChannelAndUid ====================

    @Test
    public void testQueryLastByChannelAndUid_WithChannel_Success() {
        // Given
        String channel = "TEST_CHANNEL";
        String uid = "user_123";
        LendRecord expected = new LendRecord().setId(1L).setChannel(channel).setUid(uid);

        when(lendRecordRepository.queryLastByChannelAndUid(channel, uid)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryLastByChannelAndUid(channel, uid);

        // Then
        assertNotNull(actual);
        assertEquals(expected.getId(), actual.getId());
        verify(lendRecordRepository, times(1)).queryLastByChannelAndUid(channel, uid);
        verify(lendRecordRepository, never()).queryRdLastByUid(anyString());
    }

    @Test
    public void testQueryLastByChannelAndUid_WithoutChannel_CallRdMethod() {
        // Given
        String channel = "";  // 空渠道
        String uid = "user_123";
        LendRecord expected = new LendRecord().setId(1L).setUid(uid);

        when(lendRecordRepository.queryRdLastByUid(uid)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryLastByChannelAndUid(channel, uid);

        // Then
        assertNotNull(actual);
        assertEquals(expected.getId(), actual.getId());
        verify(lendRecordRepository, never()).queryLastByChannelAndUid(anyString(), anyString());
        verify(lendRecordRepository, times(1)).queryRdLastByUid(uid);
    }

    @Test
    public void testQueryLastByChannelAndUid_NullChannel_CallRdMethod() {
        // Given
        String channel = null;  // null渠道
        String uid = "user_123";
        LendRecord expected = new LendRecord().setId(1L).setUid(uid);

        when(lendRecordRepository.queryRdLastByUid(uid)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryLastByChannelAndUid(channel, uid);

        // Then
        assertNotNull(actual);
        verify(lendRecordRepository, times(1)).queryRdLastByUid(uid);
    }

    @Test(expected = ApiBizException.class)
    public void testQueryLastByChannelAndUid_UidIsNull_ThrowException() {
        // Given
        String channel = "TEST_CHANNEL";
        String uid = null;

        // When & Then
        lendRecordService.queryLastByChannelAndUid(channel, uid);
    }

    @Test(expected = ApiBizException.class)
    public void testQueryLastByChannelAndUid_UidIsBlank_ThrowException() {
        // Given
        String channel = "TEST_CHANNEL";
        String uid = "   ";  // 空白字符串

        // When & Then
        lendRecordService.queryLastByChannelAndUid(channel, uid);
    }

    // ==================== queryByOrderNos ====================

    @Test
    public void testQueryByOrderNos_Success() {
        // Given
        String channel = "TEST_CHANNEL";
        List<String> orderNos = Arrays.asList("ORDER001", "ORDER002");
        List<LendRecord> expected = Arrays.asList(
                new LendRecord().setOrderNo("ORDER001"),
                new LendRecord().setOrderNo("ORDER002")
        );

        when(lendRecordRepository.queryByOrderNos(channel, orderNos)).thenReturn(expected);

        // When
        List<LendRecord> actual = lendRecordService.queryByOrderNos(channel, orderNos);

        // Then
        assertNotNull(actual);
        assertEquals(2, actual.size());
        verify(lendRecordRepository, times(1)).queryByOrderNos(channel, orderNos);
    }

    @Test
    public void testQueryByOrderNos_EmptyList() {
        // Given
        String channel = "TEST_CHANNEL";
        List<String> orderNos = Collections.emptyList();

        when(lendRecordRepository.queryByOrderNos(channel, orderNos)).thenReturn(Collections.emptyList());

        // When
        List<LendRecord> actual = lendRecordService.queryByOrderNos(channel, orderNos);

        // Then
        assertNotNull(actual);
        assertTrue(actual.isEmpty());
    }

    // ==================== queryByUidAndChannelAndOrders ====================

    @Test
    public void testQueryByUidAndChannelAndOrders_Success() {
        // Given
        String uid = "user_123";
        String channel = "TEST_CHANNEL";
        List<String> orderNos = Arrays.asList("ORDER001");
        List<LendRecord> expected = Arrays.asList(new LendRecord().setOrderNo("ORDER001"));

        when(lendRecordRepository.findLoanSuccessByuidAndChannel(uid, channel, orderNos)).thenReturn(expected);

        // When
        List<LendRecord> actual = lendRecordService.queryByUidAndChannelAndOrders(uid, channel, orderNos);

        // Then
        assertNotNull(actual);
        assertEquals(1, actual.size());
        verify(lendRecordRepository, times(1)).findLoanSuccessByuidAndChannel(uid, channel, orderNos);
    }

    // ==================== queryByChannelSerialAndChannel ====================

    @Test
    public void testQueryByChannelSerialAndChannel_Success() {
        // Given
        String channel = "TEST_CHANNEL";
        String channelLendSerial = "SERIAL001";
        LendRecord expected = new LendRecord().setChannelLendSerial(channelLendSerial);

        when(lendRecordRepository.queryByChannelSerialAndChannel(channelLendSerial, channel)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryByChannelSerialAndChannel(channel, channelLendSerial);

        // Then
        assertNotNull(actual);
        assertEquals(channelLendSerial, actual.getChannelLendSerial());
    }

    // ==================== queryByChannelParam ====================

    @Test
    public void testQueryByChannelParam_WithChannelLendSerial() {
        // Given
        String channel = "TEST_CHANNEL";
        String channelLendSerial = "SERIAL001";
        String channelLoanId = null;
        LendRecord expected = new LendRecord().setChannelLendSerial(channelLendSerial);

        when(lendRecordRepository.queryByChannelSerialAndChannel(channelLendSerial, channel)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryByChannelParam(channel, channelLendSerial, channelLoanId);

        // Then
        assertNotNull(actual);
        verify(lendRecordRepository, times(1)).queryByChannelSerialAndChannel(channelLendSerial, channel);
        verify(lendRecordRepository, never()).queryByChannelLoanIdAndChannel(anyString(), anyString());
    }

    @Test
    public void testQueryByChannelParam_WithChannelLoanId() {
        // Given
        String channel = "TEST_CHANNEL";
        String channelLendSerial = null;
        String channelLoanId = "LOAN001";
        LendRecord expected = new LendRecord().setChannelLoanId(channelLoanId);

        when(lendRecordRepository.queryByChannelLoanIdAndChannel(channelLoanId, channel)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryByChannelParam(channel, channelLendSerial, channelLoanId);

        // Then
        assertNotNull(actual);
        verify(lendRecordRepository, never()).queryByChannelSerialAndChannel(anyString(), anyString());
        verify(lendRecordRepository, times(1)).queryByChannelLoanIdAndChannel(channelLoanId, channel);
    }

    @Test
    public void testQueryByChannelParam_BothNull_ReturnNull() {
        // Given
        String channel = "TEST_CHANNEL";
        String channelLendSerial = null;
        String channelLoanId = null;

        // When
        LendRecord actual = lendRecordService.queryByChannelParam(channel, channelLendSerial, channelLoanId);

        // Then
        assertNull(actual);
        verify(lendRecordRepository, never()).queryByChannelSerialAndChannel(anyString(), anyString());
        verify(lendRecordRepository, never()).queryByChannelLoanIdAndChannel(anyString(), anyString());
    }

    @Test
    public void testQueryByChannelParam_PreferChannelLendSerial() {
        // Given - 两个参数都有值时，优先使用channelLendSerial
        String channel = "TEST_CHANNEL";
        String channelLendSerial = "SERIAL001";
        String channelLoanId = "LOAN001";
        LendRecord expected = new LendRecord().setChannelLendSerial(channelLendSerial);

        when(lendRecordRepository.queryByChannelSerialAndChannel(channelLendSerial, channel)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryByChannelParam(channel, channelLendSerial, channelLoanId);

        // Then
        assertNotNull(actual);
        verify(lendRecordRepository, times(1)).queryByChannelSerialAndChannel(channelLendSerial, channel);
        verify(lendRecordRepository, never()).queryByChannelLoanIdAndChannel(anyString(), anyString());
    }

    // ==================== queryByChannelLoanIdAndChannel ====================

    @Test
    public void testQueryByChannelLoanIdAndChannel_Success() {
        // Given
        String channelLoanId = "LOAN001";
        String channel = "TEST_CHANNEL";
        LendRecord expected = new LendRecord().setChannelLoanId(channelLoanId);

        when(lendRecordRepository.queryByChannelLoanIdAndChannel(channelLoanId, channel)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryByChannelLoanIdAndChannel(channelLoanId, channel);

        // Then
        assertNotNull(actual);
        assertEquals(channelLoanId, actual.getChannelLoanId());
    }

    // ==================== getLendRecord ====================

    @Test
    public void testGetLendRecord_WithChannelAndSerial() {
        // Given
        String channel = "TEST_CHANNEL";
        String lendSerial = "LEND001";
        LendRecord expected = new LendRecord().setLendSerial(lendSerial);

        when(lendRecordRepository.queryByLendSerial(channel, lendSerial)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.getLendRecord(channel, lendSerial);

        // Then
        assertNotNull(actual);
        assertEquals(lendSerial, actual.getLendSerial());
    }

    @Test
    public void testGetLendRecord_WithSerialOnly() {
        // Given
        String lendSerial = "LEND001";
        LendRecord expected = new LendRecord().setLendSerial(lendSerial);

        when(lendRecordRepository.queryByLendSerial(lendSerial)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.getLendRecord(lendSerial);

        // Then
        assertNotNull(actual);
        assertEquals(lendSerial, actual.getLendSerial());
    }

    // ==================== getLendRecordLatest ====================

    @Test
    public void testGetLendRecordLatest_Success() {
        // Given
        String channel = "TEST_CHANNEL";
        String uid = "user_123";
        LendRecord expected = new LendRecord().setUid(uid).setChannel(channel);

        when(lendRecordRepository.queryLatestByChannelAndUid(channel, uid)).thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.getLendRecordLatest(channel, uid);

        // Then
        assertNotNull(actual);
        assertEquals(uid, actual.getUid());
    }

    // ==================== queryLatestByChannelAndUidAndAuditStatus ====================

    @Test
    public void testQueryLatestByChannelAndUidAndAuditStatus_Success() {
        // Given
        String channel = "TEST_CHANNEL";
        String uid = "user_123";
        AuditStatus auditStatus = AuditStatus.audited;
        LendRecord expected = new LendRecord()
                .setUid(uid)
                .setChannel(channel)
                .setAuditStatus(auditStatus);

        when(lendRecordRepository.queryLatestByChannelAndUidAndAuditStatus(channel, uid, auditStatus))
                .thenReturn(expected);

        // When
        LendRecord actual = lendRecordService.queryLatestByChannelAndUidAndAuditStatus(channel, uid, auditStatus);

        // Then
        assertNotNull(actual);
        assertEquals(auditStatus, actual.getAuditStatus());
    }

    // ==================== saveLendRecord ====================

    @Test
    public void testSaveLendRecord_Success() {
        // Given
        LendSubmitBO lendSubmitBO = new LendSubmitBO()
                .setChannel("TEST_CHANNEL")
                .setUid("user_123")
                .setLendSerial("LEND001");

        // Mock静态方法
        try (MockedStatic<LendMapping> mockedMapping = mockStatic(LendMapping.class)) {
            LendRecord lendRecord = new LendRecord();
            mockedMapping.when(() -> LendMapping.INSTANCE.convertToLendRecord(lendSubmitBO))
                    .thenReturn(lendRecord);

            doNothing().when(lendRecordRepository).save(any(LendRecord.class));

            // When
            lendRecordService.saveLendRecord(lendSubmitBO);

            // Then
            verify(lendRecordRepository, times(1)).save(lendRecord);
        }
    }

    // ==================== saveApiHalfLendRecord ====================

    @Test
    public void testSaveApiHalfLendRecord_Success() {
        // Given
        LendSubmitBO lendSubmitBO = new LendSubmitBO()
                .setChannel("TEST_CHANNEL")
                .setUid("user_123")
                .setLendSerial("LEND001");

        // Mock静态方法
        try (MockedStatic<LendMapping> mockedMapping = mockStatic(LendMapping.class);
             MockedStatic<JSON> mockedJson = mockStatic(JSON.class)) {

            LendRecord lendRecord = new LendRecord();
            mockedMapping.when(() -> LendMapping.INSTANCE.convertToLendRecord(lendSubmitBO))
                    .thenReturn(lendRecord);

            String jsonString = "{\"lendSerial\":\"LEND001\"}";
            mockedJson.when(() -> JSON.toJSONString(lendSubmitBO)).thenReturn(jsonString);

            doNothing().when(lendRecordRepository).save(any(LendRecord.class));

            // When
            lendRecordService.saveApiHalfLendRecord(lendSubmitBO);

            // Then
            verify(lendRecordRepository, times(1)).save(any(LendRecord.class));
            assertEquals(jsonString, lendRecord.getLendInfo());
        }
    }

    // ==================== updateLendRecord ====================

    @Test
    public void testUpdateLendRecord_Success() {
        // Given
        String channel = "TEST_CHANNEL";
        String lendSerial = "LEND001";
        LendRecord existingRecord = new LendRecord()
                .setChannel(channel)
                .setLendSerial(lendSerial)
                .setLoanStatus(LendStatus.INIT);

        LendSubmitBO updateBO = (LendSubmitBO) new LendSubmitBO()
                .setLendStatus(LendStatus.SUCCESS)
                .setChannelLoanId("LOAN001")
                .setOrderNo("ORDER001")
                .setBusinessType("NORMAL")
                .setLentTime(LocalDateTime.now())
                .setBank("TEST_BANK")
                .setAssetId("ASSET001")
                .setAuditStatus(AuditStatus.audited)
                .setCode(ResponseEnum.SUCCESS)
                .setMsg("SUCCESS");

        when(lendRecordRepository.queryByLendSerial(channel, lendSerial)).thenReturn(existingRecord);

        try (MockedStatic<JSON> mockedJson = mockStatic(JSON.class)) {
            mockedJson.when(() -> JSON.toJSONString(updateBO)).thenReturn("{}");
            doNothing().when(lendRecordRepository).updateByLendSerial(any(LendRecord.class));

            // When
            lendRecordService.updateLendRecord(channel, lendSerial, updateBO);

            // Then
            assertEquals(LendStatus.SUCCESS, existingRecord.getLoanStatus());
            assertEquals(ResponseEnum.SUCCESS, existingRecord.getCode());
            assertEquals("LOAN001", existingRecord.getChannelLoanId());
            assertEquals("SUCCESS", existingRecord.getMessage());
            assertEquals("ORDER001", existingRecord.getOrderNo());
            assertEquals("NORMAL", existingRecord.getBusinessType());
            assertNotNull(existingRecord.getLentTime());
            assertEquals("TEST_BANK", existingRecord.getBank());
            assertEquals("ASSET001", existingRecord.getAssetId());
            assertEquals(AuditStatus.audited, existingRecord.getAuditStatus());

            verify(lendRecordRepository, times(1)).updateByLendSerial(existingRecord);
        }
    }

    @Test(expected = ApiBizException.class)
    public void testUpdateLendRecord_RecordNotFound_ThrowException() {
        // Given
        String channel = "TEST_CHANNEL";
        String lendSerial = "LEND001";
        LendSubmitBO updateBO = new LendSubmitBO();

        when(lendRecordRepository.queryByLendSerial(channel, lendSerial)).thenReturn(null);

        // When & Then
        lendRecordService.updateLendRecord(channel, lendSerial, updateBO);
    }

    @Test
    public void testUpdateLendRecord_PartialUpdate() {
        // Given - 只更新部分字段
        String channel = "TEST_CHANNEL";
        String lendSerial = "LEND001";
        LendRecord existingRecord = new LendRecord()
                .setChannel(channel)
                .setLendSerial(lendSerial)
                .setLoanStatus(LendStatus.INIT)
                .setCode(ResponseEnum.SUCCESS);

        LendSubmitBO updateBO = new LendSubmitBO()
                .setLendStatus(LendStatus.SUCCESS);  // 只更新状态

        when(lendRecordRepository.queryByLendSerial(channel, lendSerial)).thenReturn(existingRecord);

        try (MockedStatic<JSON> mockedJson = mockStatic(JSON.class)) {
            mockedJson.when(() -> JSON.toJSONString(updateBO)).thenReturn("{}");
            doNothing().when(lendRecordRepository).updateByLendSerial(any(LendRecord.class));

            // When
            lendRecordService.updateLendRecord(channel, lendSerial, updateBO);

            // Then
            assertEquals(LendStatus.SUCCESS, existingRecord.getLoanStatus());
            assertEquals(ResponseEnum.SUCCESS, existingRecord.getCode());  // 未更新的字段保持原值
        }
    }

    @Test
    public void testUpdateLendRecord_UpdateUid() {
        // Given - 测试更新uid字段
        String channel = "TEST_CHANNEL";
        String lendSerial = "LEND001";
        String oldUid = "user_123";
        String newUid = "user_456";

        LendRecord existingRecord = new LendRecord()
                .setChannel(channel)
                .setLendSerial(lendSerial)
                .setUid(oldUid)
                .setLoanStatus(LendStatus.INIT);

        LendSubmitBO updateBO = new LendSubmitBO()
                .setUid(newUid);

        when(lendRecordRepository.queryByLendSerial(channel, lendSerial)).thenReturn(existingRecord);

        try (MockedStatic<JSON> mockedJson = mockStatic(JSON.class)) {
            mockedJson.when(() -> JSON.toJSONString(updateBO)).thenReturn("{}");
            doNothing().when(lendRecordRepository).updateByLendSerial(any(LendRecord.class));

            // When
            lendRecordService.updateLendRecord(channel, lendSerial, updateBO);

            // Then
            assertEquals(newUid, existingRecord.getUid());
            verify(lendRecordRepository, times(1)).updateByLendSerial(existingRecord);
        }
    }

    @Test
    public void testUpdateLendRecord_NullFieldsNotUpdated() {
        // Given - 测试null字段不更新
        String channel = "TEST_CHANNEL";
        String lendSerial = "LEND001";

        LendRecord existingRecord = new LendRecord()
                .setChannel(channel)
                .setLendSerial(lendSerial)
                .setLoanStatus(LendStatus.INIT)
                .setCode(ResponseEnum.SUCCESS)
                .setChannelLoanId("LOAN001")
                .setMessage("Old message")
                .setOrderNo("ORDER001")
                .setBusinessType("NORMAL")
                .setBank("OLD_BANK")
                .setAssetId("ASSET001")
                .setAuditStatus(AuditStatus.audited)
                .setUid("user_123");

        // updateBO中所有字段都为null
        LendSubmitBO updateBO = new LendSubmitBO();

        when(lendRecordRepository.queryByLendSerial(channel, lendSerial)).thenReturn(existingRecord);

        try (MockedStatic<JSON> mockedJson = mockStatic(JSON.class)) {
            mockedJson.when(() -> JSON.toJSONString(updateBO)).thenReturn("{}");
            doNothing().when(lendRecordRepository).updateByLendSerial(any(LendRecord.class));

            // When
            lendRecordService.updateLendRecord(channel, lendSerial, updateBO);

            // Then - 所有字段保持原值
            assertEquals(LendStatus.INIT, existingRecord.getLoanStatus());
            assertEquals(ResponseEnum.SUCCESS, existingRecord.getCode());
            assertEquals("LOAN001", existingRecord.getChannelLoanId());
            assertEquals("Old message", existingRecord.getMessage());
            assertEquals("ORDER001", existingRecord.getOrderNo());
            assertEquals("NORMAL", existingRecord.getBusinessType());
            assertEquals("OLD_BANK", existingRecord.getBank());
            assertEquals("ASSET001", existingRecord.getAssetId());
            assertEquals(AuditStatus.audited, existingRecord.getAuditStatus());
            assertEquals("user_123", existingRecord.getUid());
            verify(lendRecordRepository, times(1)).updateByLendSerial(existingRecord);
        }
    }

    @Test
    public void testUpdateLendRecord_BlankStringFieldsNotUpdated() {
        // Given - 测试空白字符串字段不更新
        String channel = "TEST_CHANNEL";
        String lendSerial = "LEND001";

        LendRecord existingRecord = new LendRecord()
                .setChannel(channel)
                .setLendSerial(lendSerial)
                .setChannelLoanId("LOAN001")
                .setMessage("Old message")
                .setOrderNo("ORDER001")
                .setBusinessType("NORMAL")
                .setBank("OLD_BANK")
                .setAssetId("ASSET001");

        // updateBO中字符串字段都为空白
        LendSubmitBO updateBO = new LendSubmitBO();
        updateBO.setChannelLoanId("");
        updateBO.setMsg("   ");
        updateBO.setOrderNo("");
        updateBO.setBusinessType("   ");
        updateBO.setBank("");
        updateBO.setAssetId("");

        when(lendRecordRepository.queryByLendSerial(channel, lendSerial)).thenReturn(existingRecord);

        try (MockedStatic<JSON> mockedJson = mockStatic(JSON.class)) {
            mockedJson.when(() -> JSON.toJSONString(updateBO)).thenReturn("{}");
            doNothing().when(lendRecordRepository).updateByLendSerial(any(LendRecord.class));

            // When
            lendRecordService.updateLendRecord(channel, lendSerial, updateBO);

            // Then - 所有字符串字段保持原值(因为StringUtils.isNotBlank会过滤空白字符串)
            assertEquals("LOAN001", existingRecord.getChannelLoanId());
            assertEquals("Old message", existingRecord.getMessage());
            assertEquals("ORDER001", existingRecord.getOrderNo());
            assertEquals("NORMAL", existingRecord.getBusinessType());
            assertEquals("OLD_BANK", existingRecord.getBank());
            assertEquals("ASSET001", existingRecord.getAssetId());
        }
    }

    // ==================== initLendRecord ====================

    @Test
    public void testInitLendRecord_Success() {
        // Given
        LendSubmitBO lendSubmitBO = new LendSubmitBO()
                .setChannel("TEST_CHANNEL")
                .setUid("user_123")
                .setLendSerial("LEND001");

        try (MockedStatic<LendMapping> mockedMapping = mockStatic(LendMapping.class)) {
            LendRecord lendRecord = new LendRecord();
            mockedMapping.when(() -> LendMapping.INSTANCE.convertToLendRecord(lendSubmitBO))
                    .thenReturn(lendRecord);

            doNothing().when(lendRecordRepository).save(any(LendRecord.class));

            // When
            lendRecordService.initLendRecord(lendSubmitBO);

            // Then
            assertEquals(LendStatus.INIT, lendSubmitBO.getLendStatus());
            verify(lendRecordRepository, times(1)).save(lendRecord);
        }
    }

    // ==================== querySmsProcessingRecord ====================

    @Test
    public void testQuerySmsProcessingRecord_AllParamsProvided() {
        // Given
        String channel = "TEST_CHANNEL";
        Integer limit = 10;
        Integer shardingTotal = 5;
        Integer shardingItem = 1;
        Integer startDiff = 12;
        Integer endDiff = 3;
        TemporalUnit unit = ChronoUnit.HOURS;

        List<LendRecord> mockRecords = Lists.newArrayList(new LendRecord());
        when(lendRecordRepository.queryLendRecordList(
                eq(channel),
                eq(limit),
                eq(shardingTotal),
                eq(shardingItem),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                eq(LendStatus.PRE_PROCESSING)
        )).thenReturn(mockRecords);

        // When
        List<LendRecord> result = lendRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        // Then
        assertNotNull(result);
        assertEquals(mockRecords, result);
    }

    @Test
    public void testQuerySmsProcessingRecord_StartDiffIsNull_UseDefaultValue() {
        // Given
        String channel = "TEST_CHANNEL";
        Integer limit = 10;
        Integer shardingTotal = 5;
        Integer shardingItem = 1;
        Integer startDiff = null;  // 使用默认值24
        Integer endDiff = 3;
        TemporalUnit unit = ChronoUnit.HOURS;

        List<LendRecord> mockRecords = Collections.emptyList();
        when(lendRecordRepository.queryLendRecordList(
                anyString(), anyInt(), anyInt(), anyInt(),
                any(LocalDateTime.class), any(LocalDateTime.class),
                any(LendStatus.class)
        )).thenReturn(mockRecords);

        // When
        List<LendRecord> result = lendRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        // Then
        assertEquals(mockRecords, result);
    }

    @Test
    public void testQuerySmsProcessingRecord_EndDiffIsNull_UseDefaultValue() {
        // Given
        String channel = "TEST_CHANNEL";
        Integer limit = 10;
        Integer shardingTotal = 5;
        Integer shardingItem = 1;
        Integer startDiff = 12;
        Integer endDiff = null;  // 使用默认值6
        TemporalUnit unit = ChronoUnit.HOURS;

        List<LendRecord> mockRecords = Lists.newArrayList();
        when(lendRecordRepository.queryLendRecordList(
                anyString(), anyInt(), anyInt(), anyInt(),
                any(LocalDateTime.class), any(LocalDateTime.class),
                any(LendStatus.class)
        )).thenReturn(mockRecords);

        // When
        List<LendRecord> result = lendRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        // Then
        assertEquals(mockRecords, result);
    }

    @Test
    public void testQuerySmsProcessingRecord_UnitIsNull_UseDefaultHours() {
        // Given
        String channel = "TEST_CHANNEL";
        Integer limit = 10;
        Integer shardingTotal = 5;
        Integer shardingItem = 1;
        Integer startDiff = 12;
        Integer endDiff = 3;
        TemporalUnit unit = null;  // 使用默认单位HOURS

        List<LendRecord> mockRecords = Lists.newArrayList();
        when(lendRecordRepository.queryLendRecordList(
                anyString(), anyInt(), anyInt(), anyInt(),
                any(LocalDateTime.class), any(LocalDateTime.class),
                any(LendStatus.class)
        )).thenReturn(mockRecords);

        // When
        List<LendRecord> result = lendRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        // Then
        assertEquals(mockRecords, result);
    }

    @Test
    public void testQuerySmsProcessingRecord_UnitIsDays() {
        // Given
        String channel = "TEST_CHANNEL";
        Integer limit = 10;
        Integer shardingTotal = 5;
        Integer shardingItem = 1;
        Integer startDiff = 2;
        Integer endDiff = 1;
        TemporalUnit unit = ChronoUnit.DAYS;

        List<LendRecord> mockRecords = Lists.newArrayList();
        when(lendRecordRepository.queryLendRecordList(
                anyString(), anyInt(), anyInt(), anyInt(),
                any(LocalDateTime.class), any(LocalDateTime.class),
                any(LendStatus.class)
        )).thenReturn(mockRecords);

        // When
        List<LendRecord> result = lendRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        // Then
        assertEquals(mockRecords, result);
    }

    @Test
    public void testQuerySmsProcessingRecord_EmptyResult() {
        // Given
        String channel = "TEST_CHANNEL";
        Integer limit = 10;
        Integer shardingTotal = 5;
        Integer shardingItem = 1;
        Integer startDiff = 24;
        Integer endDiff = 6;
        TemporalUnit unit = ChronoUnit.HOURS;

        when(lendRecordRepository.queryLendRecordList(
                anyString(), anyInt(), anyInt(), anyInt(),
                any(LocalDateTime.class), any(LocalDateTime.class),
                any(LendStatus.class)
        )).thenReturn(Collections.emptyList());

        // When
        List<LendRecord> result = lendRecordService.querySmsProcessingRecord(
                channel, limit, shardingTotal, shardingItem, startDiff, endDiff, unit);

        // Then
        assertEquals(Collections.emptyList(), result);
    }
}