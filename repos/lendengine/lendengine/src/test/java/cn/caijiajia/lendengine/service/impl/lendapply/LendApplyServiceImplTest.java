package cn.caijiajia.lendengine.service.impl.lendapply;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.mq.LendIntervalMsg;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.domain.TLendRecord;
import cn.caijiajia.lendengine.domain.TLendRecordExample;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.mapper.TLendRecordMapper;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendenginelog.ILendengineLogService;
import cn.caijiajia.lendengine.service.lendenginelog.LendengineLog;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LendApplyServiceImpl 单元测试
 *
 * @author test
 */
@Slf4j
@RunWith(MockitoJUnitRunner.Silent.class)
public class LendApplyServiceImplTest {

    @InjectMocks
    private LendApplyServiceImpl lendApplyService;

    @Mock
    private LendengineProducer lendengineProducer;

    @Mock
    private TLendApplyMapper tLendApplyMapper;

    @Mock
    private TLendRecordMapper tLendRecordMapper;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private ILendengineLogService iLendengineLogService;

    @Mock
    private IExtendService iExtendService;

    private String testUid = "testUid123";
    private String testOrderNo = "ORDER123456";
    private String testBizSerial = "BIZ123456";
    private String testLendApplyNo = "APPLY123456";
    private String testOperator = "testOperator";

    @Before
    public void setUp() {
        // 通用Mock配置
    }

    // ==================== saveNewV2 测试 ====================

    /**
     * 测试保存新借款申请 - 正常场景
     */
    @Test
    public void testSaveNewV2_Success() {
        // Given
        LendApply lendApply = buildLendApply();
        lendApply.setLendApplyNo(testLendApplyNo);
        Map<String, Object> extField = Maps.newHashMap();
        extField.put("key1", "value1");
        lendApply.setExtField(extField);

        when(tLendApplyMapper.insertSelective(any(TLendApply.class))).thenReturn(1);

        // When
        lendApplyService.saveNewV2(lendApply, testOperator);

        // Then
        verify(modelMapper, times(1)).map(eq(lendApply), any(TLendApply.class));
        verify(tLendApplyMapper, times(1)).insertSelective(any(TLendApply.class));
    }

    /**
     * 测试保存新借款申请 - 无扩展字段
     */
    @Test
    public void testSaveNewV2_WithoutExtField() {
        // Given
        LendApply lendApply = buildLendApply();
        lendApply.setLendApplyNo(testLendApplyNo);
        lendApply.setExtField(null);

        when(tLendApplyMapper.insertSelective(any(TLendApply.class))).thenReturn(1);

        // When
        lendApplyService.saveNewV2(lendApply, testOperator);

        // Then
        verify(iExtendService, never()).save(anyString(), anyString());
        verify(tLendApplyMapper, times(1)).insertSelective(any(TLendApply.class));
    }

    /**
     * 测试保存新借款申请 - OrderNo为空时使用ApplyNo
     */
    @Test
    public void testSaveNewV2_EmptyOrderNo() {
        // Given
        LendApply lendApply = buildLendApply();
        lendApply.setLendApplyNo(testLendApplyNo);
        lendApply.setOrderNo(null);

        ArgumentCaptor<TLendApply> captor = ArgumentCaptor.forClass(TLendApply.class);
        when(tLendApplyMapper.insertSelective(captor.capture())).thenReturn(1);

        // When
        lendApplyService.saveNewV2(lendApply, testOperator);

        // Then
        verify(tLendApplyMapper, times(1)).insertSelective(any(TLendApply.class));
    }

    // ==================== updateStatus 测试 ====================

    /**
     * 测试更新状态 - 从init到confirmed正常流转
     */
    @Test
    public void testUpdateStatus_InitToConfirmed_Success() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setApplyStatus(LendApplyStatus.init.name());
        srcApply.setVersionNumber(1);

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateStatus(testOrderNo, LendApplyStatus.confirmed, "用户确认", testOperator);

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
        verify(iLendengineLogService, times(1)).saveLog(any(LendengineLog.class), eq(testOperator));
    }

    /**
     * 测试更新状态 - 从confirmed到audited正常流转
     */
    @Test
    public void testUpdateStatus_ConfirmedToAudited_Success() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setApplyStatus(LendApplyStatus.confirmed.name());
        srcApply.setVersionNumber(1);

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateStatus(testOrderNo, LendApplyStatus.audited, "审核通过", testOperator);

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    /**
     * 测试更新状态 - 状态相同直接返回
     */
    @Test
    public void testUpdateStatus_SameStatus_NoUpdate() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setApplyStatus(LendApplyStatus.confirmed.name());

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));

        // When
        lendApplyService.updateStatus(testOrderNo, LendApplyStatus.confirmed, "状态相同", testOperator);

        // Then
        verify(tLendApplyMapper, never()).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    /**
     * 测试更新状态 - 非法状态转换(已放款不能再改)
     */
    @Test(expected = CjjServerException.class)
    public void testUpdateStatus_IllegalUpdate_Lent() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setApplyStatus(LendApplyStatus.lent.name());

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));

        // When
        lendApplyService.updateStatus(testOrderNo, LendApplyStatus.lendFailed, "非法操作", testOperator);

        // Then - 期望抛出异常
    }

    /**
     * 测试更新状态 - 非法状态转换(审核拒绝不能再改)
     */
    @Test(expected = CjjServerException.class)
    public void testUpdateStatus_IllegalUpdate_Rejected() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setApplyStatus(LendApplyStatus.rejected.name());

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));

        // When
        lendApplyService.updateStatus(testOrderNo, LendApplyStatus.audited, "非法操作", testOperator);

        // Then - 期望抛出异常
    }

    /**
     * 测试更新状态 - 乐观锁失败
     */
    @Test(expected = CjjServerException.class)
    public void testUpdateStatus_OptimisticLockFailed() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setApplyStatus(LendApplyStatus.init.name());
        srcApply.setVersionNumber(1);

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(0);

        // When
        lendApplyService.updateStatus(testOrderNo, LendApplyStatus.confirmed, "确认", testOperator);

        // Then - 期望抛出异常
    }

    /**
     * 测试更新状态 - 订单不存在
     */
    @Test(expected = CjjServerException.class)
    public void testUpdateStatus_OrderNotFound() {
        // Given
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.emptyList());

        // When
        lendApplyService.updateStatus(testOrderNo, LendApplyStatus.confirmed, "确认", testOperator);

        // Then - 期望抛出异常
    }

    /**
     * 测试更新状态 - 更新到lent状态发送MQ消息
     */
    @Test
    public void testUpdateStatus_ToLent_SendMQMessage() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setApplyStatus(LendApplyStatus.lending.name());
        srcApply.setVersionNumber(1);
        srcApply.setCreatedAt(new Date());

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateStatus(testOrderNo, LendApplyStatus.lent, "放款成功", testOperator);

        // Then
        verify(lendengineProducer, times(1)).sendLendIntervalMsg(any(LendIntervalMsg.class));
    }

    // ==================== updateStatusBySerial 测试 ====================

    /**
     * 测试根据bizSerial更新状态
     */
    @Test
    public void testUpdateStatusBySerial_Success() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setApplyStatus(LendApplyStatus.init.name());
        srcApply.setVersionNumber(1);

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateStatusBySerial(testBizSerial, LendApplyStatus.confirmed, "确认", testOperator);

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    // ==================== updateStatusNoLockByOrderNo 测试 ====================

    /**
     * 测试无锁更新状态 - 成功
     */
    @Test
    public void testUpdateStatusNoLockByOrderNo_Success() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateStatusNoLockByOrderNo(LendApplyStatus.lent, "放款成功", testOrderNo);

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
        verify(iLendengineLogService, times(1)).saveLog(any(LendengineLog.class), anyString());
    }

    /**
     * 测试无锁更新状态 - 更新失败
     */
    @Test(expected = CjjServerException.class)
    public void testUpdateStatusNoLockByOrderNo_UpdateFailed() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(0);

        // When
        lendApplyService.updateStatusNoLockByOrderNo(LendApplyStatus.lent, "放款成功", testOrderNo);

        // Then - 期望抛出异常
    }

    /**
     * 测试无锁更新状态 - 使用默认描述
     */
    @Test
    public void testUpdateStatusNoLockByOrderNo_UseDefaultDesc() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateStatusNoLockByOrderNo(LendApplyStatus.lent, null, testOrderNo);

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    // ==================== getByOrderNo 测试 ====================

    /**
     * 测试根据订单号查询 - 存在记录
     */
    @Test
    public void testGetByOrderNo_Found() {
        // Given
        TLendApply tLendApply = buildTLendApply();
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(tLendApply));

        LendApply lendApply = LendApply.builder().build();
        doAnswer(invocation -> {
            return null;
        }).when(modelMapper).map(eq(tLendApply), eq(lendApply));

        // When
        LendApply result = lendApplyService.getByOrderNo(testOrderNo, false);

        // Then
        assertNotNull(result);
        verify(tLendApplyMapper, times(1)).selectByExample(any(TLendApplyExample.class));
    }

    /**
     * 测试根据订单号查询 - 不存在记录
     */
    @Test
    public void testGetByOrderNo_NotFound() {
        // Given
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.emptyList());

        // When
        LendApply result = lendApplyService.getByOrderNo(testOrderNo, false);

        // Then
        assertNull(result);
    }

    /**
     * 测试根据订单号查询 - 空订单号
     */
    @Test
    public void testGetByOrderNo_NullOrderNo() {
        // When
        LendApply result = lendApplyService.getByOrderNo(null, false);

        // Then
        assertNull(result);
        verify(tLendApplyMapper, never()).selectByExample(any(TLendApplyExample.class));
    }

    /**
     * 测试根据订单号查询 - 获取扩展字段
     */
    @Test
    public void testGetByOrderNo_WithExtField() {
        // Given
        TLendApply tLendApply = buildTLendApply();
        tLendApply.setExtNo("EXT123");
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(tLendApply));
        when(iExtendService.getContent("EXT123"))
                .thenReturn("{\"key\":\"value\"}");

        // When
        LendApply result = lendApplyService.getByOrderNo(testOrderNo, true);

        // Then
        assertNotNull(result);
        verify(iExtendService, times(1)).getContent("EXT123");
    }

    // ==================== getByBizSerial 测试 ====================

    /**
     * 测试根据业务流水号查询 - 存在记录
     */
    @Test
    public void testGetByBizSerial_Found() {
        // Given
        TLendApply tLendApply = buildTLendApply();
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(tLendApply));

        // When
        LendApply result = lendApplyService.getByBizSerial(testBizSerial, false);

        // Then
        assertNotNull(result);
    }

    /**
     * 测试根据业务流水号查询 - 不存在记录
     */
    @Test
    public void testGetByBizSerial_NotFound() {
        // Given
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.emptyList());

        // When
        LendApply result = lendApplyService.getByBizSerial(testBizSerial, false);

        // Then
        assertNull(result);
    }

    // ==================== switchAssetV2 测试 ====================

    /**
     * 测试切换资产方 - 成功
     */
    @Test
    public void testSwitchAssetV2_Success() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setVersionNumber(1);
        srcApply.setAssetBank("OLD_BANK");
        srcApply.setAssetProductId("OLD_PRODUCT");

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.switchAssetV2(testBizSerial, "NEW_BANK", "NEW_PRODUCT", testOperator);

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
        verify(iLendengineLogService, times(1)).saveLog(any(LendengineLog.class), eq(testOperator));
    }

    /**
     * 测试切换资产方 - 乐观锁失败
     */
    @Test(expected = CjjServerException.class)
    public void testSwitchAssetV2_OptimisticLockFailed() {
        // Given
        TLendApply srcApply = buildTLendApply();
        srcApply.setVersionNumber(1);

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(srcApply));
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(0);

        // When
        lendApplyService.switchAssetV2(testBizSerial, "NEW_BANK", "NEW_PRODUCT", testOperator);

        // Then - 期望抛出异常
    }

    // ==================== updateFeeRate 测试 ====================

    /**
     * 测试更新费率 - 成功
     */
    @Test
    public void testUpdateFeeRate_Success() {
        // Given
        BigDecimal lendFeeRate = new BigDecimal("0.12");
        BigDecimal customerIrr = new BigDecimal("0.15");
        BigDecimal feeRate = new BigDecimal("0.10");

        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateFeeRate(testOrderNo, lendFeeRate, customerIrr, feeRate);

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    /**
     * 测试更新费率 - 异常捕获
     */
    @Test
    public void testUpdateFeeRate_ExceptionCaught() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenThrow(new RuntimeException("数据库异常"));

        // When - 不抛出异常,只记录warn日志
        lendApplyService.updateFeeRate(testOrderNo, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    // ==================== updateLendAmount 测试 ====================

    /**
     * 测试更新借款金额 - 成功
     */
    @Test
    public void testUpdateLendAmount_Success() {
        // Given
        Integer lendAmount = 100000;

        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);
        when(tLendRecordMapper.updateByExampleSelective(any(TLendRecord.class), any(TLendRecordExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateLendAmount(testOrderNo, lendAmount);

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
        verify(tLendRecordMapper, times(1)).updateByExampleSelective(any(TLendRecord.class), any(TLendRecordExample.class));
    }

    /**
     * 测试更新借款金额 - 异常抛出
     */
    @Test(expected = CjjClientException.class)
    public void testUpdateLendAmount_ExceptionThrown() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenThrow(new RuntimeException("数据库异常"));

        // When
        lendApplyService.updateLendAmount(testOrderNo, 100000);

        // Then - 期望抛出异常
    }

    // ==================== safeUpdateApplyStatus 测试 ====================

    /**
     * 测试安全更新状态 - 成功
     */
    @Test
    public void testSafeUpdateApplyStatus_Success() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        boolean result = lendApplyService.safeUpdateApplyStatus(
                testBizSerial,
                LendApplyStatus.audited,
                LendApplyStatus.confirmed,
                "审核通过",
                new Date(),
                testLendApplyNo,
                null
        );

        // Then
        assertTrue(result);
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
        verify(iLendengineLogService, times(1)).saveLog(any(LendengineLog.class));
    }

    /**
     * 测试安全更新状态 - 状态相同返回false
     */
    @Test
    public void testSafeUpdateApplyStatus_SameStatus() {
        // When
        boolean result = lendApplyService.safeUpdateApplyStatus(
                testBizSerial,
                LendApplyStatus.confirmed,
                LendApplyStatus.confirmed,
                "状态相同",
                null,
                testLendApplyNo,
                null
        );

        // Then
        assertFalse(result);
        verify(tLendApplyMapper, never()).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    /**
     * 测试安全更新状态 - 终态拒绝更新
     */
    @Test
    public void testSafeUpdateApplyStatus_FinalStatus() {
        // When - 已放款状态不能再改
        boolean result = lendApplyService.safeUpdateApplyStatus(
                testBizSerial,
                LendApplyStatus.audited,
                LendApplyStatus.lent,
                "尝试修改",
                null,
                testLendApplyNo,
                null
        );

        // Then
        assertFalse(result);
    }

    /**
     * 测试安全更新状态 - 更新失败返回false
     */
    @Test
    public void testSafeUpdateApplyStatus_UpdateFailed() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(0);

        // When
        boolean result = lendApplyService.safeUpdateApplyStatus(
                testBizSerial,
                LendApplyStatus.audited,
                LendApplyStatus.confirmed,
                "更新失败",
                null,
                testLendApplyNo,
                null
        );

        // Then
        assertFalse(result);
    }

    // ==================== queryLendApply 测试 ====================

    /**
     * 测试查询借款申请 - 完整条件
     */
    @Test
    public void testQueryLendApply_WithAllConditions() {
        // Given
        Date startTime = new Date();
        Date endTime = new Date();
        List<TLendApply> mockList = Lists.newArrayList(buildTLendApply());

        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(mockList);

        // When
        List<TLendApply> result = lendApplyService.queryLendApply(
                testUid,
                LendApplyStatus.lent.name(),
                "ASSET_001",
                startTime,
                endTime
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * 测试查询借款申请 - 空UID返回空列表
     */
    @Test
    public void testQueryLendApply_EmptyUid() {
        // When
        List<TLendApply> result = lendApplyService.queryLendApply(
                null,
                null,
                null,
                null,
                null
        );

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== countLightPreLoanNotTerminal 测试 ====================

    /**
     * 测试统计轻资产预借款非终态订单
     */
    @Test
    public void testCountLightPreLoanNotTerminal_Success() {
        // Given
        when(tLendApplyMapper.countByExample(any(TLendApplyExample.class)))
                .thenReturn(5);

        // When
        int count = lendApplyService.countLightPreLoanNotTerminal(testUid);

        // Then
        assertEquals(5, count);
    }

    // ==================== updateBizTypeTag 测试 ====================

    /**
     * 测试更新业务类型标签 - 成功
     */
    @Test
    public void testUpdateBizTypeTag_Success() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateBizTypeTag(testOrderNo, "NEW_TAG");

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    /**
     * 测试更新业务类型标签 - 异常捕获并重新抛出
     */
    @Test(expected = CjjClientException.class)
    public void testUpdateBizTypeTag_ExceptionThrown() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenThrow(new RuntimeException("数据库异常"));

        // When
        lendApplyService.updateBizTypeTag(testOrderNo, "NEW_TAG");

        // Then - 期望抛出异常
    }

    // ==================== updateApplyByApplyNo 测试 ====================

    /**
     * 测试根据ApplyNo更新 - 成功
     */
    @Test
    public void testUpdateApplyByApplyNo_Success() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateApplyByApplyNo(testLendApplyNo, LendApplyStatus.lent, testOrderNo, "放款成功");

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    /**
     * 测试根据ApplyNo更新 - status为null
     */
    @Test
    public void testUpdateApplyByApplyNo_NullStatus() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateApplyByApplyNo(testLendApplyNo, null, testOrderNo, "更新订单号");

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    // ==================== updateCutLineMode 测试 ====================

    /**
     * 测试更新切线模式 - 成功
     */
    @Test
    public void testUpdateCutLineMode_Success() {
        // Given
        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        lendApplyService.updateCutLineMode(testLendApplyNo, "MANUAL");

        // Then
        verify(tLendApplyMapper, times(1)).updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class));
    }

    // ==================== updateByApplyNo 测试 ====================

    /**
     * 测试根据ApplyNo更新LendApply对象 - 成功
     */
    @Test
    public void testUpdateByApplyNo_Success() {
        // Given
        LendApply lendApply = LendApply.builder()
                .lendApplyNo(testLendApplyNo)
                .customerIrr(new BigDecimal("0.12"))
                .lendFeeRate(new BigDecimal("0.10"))
                .bizTypeTag("TAG001")
                .build();

        when(tLendApplyMapper.updateByExampleSelective(any(TLendApply.class), any(TLendApplyExample.class)))
                .thenReturn(1);

        // When
        int result = lendApplyService.updateByApplyNo(lendApply);

        // Then
        assertEquals(1, result);
    }

    // ==================== getLendApplies 测试 ====================

    /**
     * 测试获取借款申请列表 - 成功
     */
    @Test
    public void testGetLendApplies_Success() {
        // Given
        List<TLendApply> mockList = Lists.newArrayList(buildTLendApply());
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(mockList);

        // When
        List<TLendApply> result = lendApplyService.getLendApplies(testOrderNo);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ==================== getByBizSerialCompatible 测试 ====================

    /**
     * 测试兼容查询 - 找到parentBizSerial记录
     */
    @Test
    public void testGetByBizSerialCompatible_FoundByParentBizSerial() {
        // Given
        TLendApply tLendApply = buildTLendApply();
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.singletonList(tLendApply));

        // When
        LendApply result = lendApplyService.getByBizSerialCompatible(testBizSerial, false);

        // Then
        assertNotNull(result);
    }

    /**
     * 测试兼容查询 - fallback到bizSerial查询
     */
    @Test
    public void testGetByBizSerialCompatible_FallbackToBizSerial() {
        // Given
        TLendApply tLendApply = buildTLendApply();
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.emptyList())  // 第一次查parent返回空
                .thenReturn(Collections.singletonList(tLendApply));  // 第二次查bizSerial返回数据

        // When
        LendApply result = lendApplyService.getByBizSerialCompatible(testBizSerial, false);

        // Then
        assertNotNull(result);
    }

    // ==================== queryRebuildOrdersByUid 测试 ====================

    /**
     * 测试查询重建订单 - 成功
     */
    @Test
    public void testQueryRebuildOrdersByUid_Success() {
        // Given
        List<TLendApply> mockList = Lists.newArrayList(buildTLendApply());
        when(tLendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(mockList);
        when(modelMapper.map(any(TLendApply.class), eq(LendApply.class)))
                .thenReturn(LendApply.builder().build());

        // When
        List<LendApply> result = lendApplyService.queryRebuildOrdersByUid(testUid);

        // Then
        assertNotNull(result);
    }

    /**
     * 测试查询重建订单 - 空UID返回空列表
     */
    @Test
    public void testQueryRebuildOrdersByUid_EmptyUid() {
        // When
        List<LendApply> result = lendApplyService.queryRebuildOrdersByUid(null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== Helper Methods ====================

    /**
     * 构建测试用LendApply对象
     */
    private LendApply buildLendApply() {
        return LendApply.builder()
                .uid(testUid)
                .orderNo(testOrderNo)
                .bizSerial(testBizSerial)
                .lendApplyNo(testLendApplyNo)
                .lendAmount(100000)
                .stage(12)
                .assetBank("TEST_BANK")
                .assetProductId("TEST_PRODUCT")
                .bizType(BizTypeCode.CASH)
                .source("APP")
                .build();
    }

    /**
     * 构建测试用TLendApply对象
     */
    private TLendApply buildTLendApply() {
        TLendApply tLendApply = new TLendApply();
        tLendApply.setId(1L);
        tLendApply.setUid(testUid);
        tLendApply.setOrderNo(testOrderNo);
        tLendApply.setBizSerial(testBizSerial);
        tLendApply.setLendApplyNo(testLendApplyNo);
        tLendApply.setLendAmount(100000);
        tLendApply.setStage((byte) 12);
        tLendApply.setAssetBank("TEST_BANK");
        tLendApply.setAssetProductId("TEST_PRODUCT");
        tLendApply.setBizType("CASH");
        tLendApply.setSource("APP");
        tLendApply.setApplyStatus(LendApplyStatus.init.name());
        tLendApply.setVersionNumber(1);
        tLendApply.setCreatedAt(new Date());
        tLendApply.setUpdatedAt(new Date());
        return tLendApply;
    }
}
