package cn.caijiajia.channelcoreapi.service.settlecert;


import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertQueryBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertResultBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.fundcore.IFundCoreDelegator;
import cn.caijiajia.channelcoreapi.repository.SettleCertRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.SettleCertRecord;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.channelcoreapi.constants.fundcore.FundCoreSettleCertStatusEnum.PROCESS;
import static cn.caijiajia.channelcoreapi.constants.fundcore.FundCoreSettleCertStatusEnum.SUCCESS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 结清证明服务单元测试
 *
 * @author liuchenglong
 * @date 2025-09-01 15:59
 */
@ExtendWith(MockitoExtension.class)
class SettleCertServiceTest {

    @InjectMocks
    private SettleCertService settleCertService;

    @Mock
    private LendRecordService lendRecordService;

    @Mock
    private RepayPlanQueryService repayPlanQueryService;

    @Mock
    private SettleCertRecordRepository settleCertRecordRepository;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private IFundCoreDelegator fundCoreDelegator;

    @Mock
    private ChannelApiConfigs channelApiConfigs;


    private SettleCertApplyBO settleCertApplyBO;
    private SettleCertQueryBO settleCertQueryBO;
    private Map<String, String> bizFlowKeyMapping;


    @BeforeEach
    void setUp() {
        settleCertApplyBO = new SettleCertApplyBO()
                .setChannel("testChannel")
                .setApplySerial("testApplySerial")
                .setChannelLoanId("testChannelLoanId")
                .setCuid("testCuid")
                .setChannelCreditSerial("testChannelCreditSerial");

        settleCertQueryBO = new SettleCertQueryBO()
                .setChannel("testChannel")
                .setApplySerial("testApplySerial")
                .setChannelLoanId("testChannelLoanId");

        bizFlowKeyMapping = new HashMap<>(2);
        bizFlowKeyMapping.put("settleCertQuery", "mockBizKey");
    }

    /**
     * TC001: 正常申请结清证明
     */
    @Test
    void testSettleCertApply_NormalCase_Success() {
        // Given
        LendRecord lendRecord = new LendRecord();
        lendRecord.setCuid("testCuid");
        lendRecord.setUid("testUid");
        lendRecord.setOrderNo("testOrderNo");
        lendRecord.setChannelLoanId("testChannelLoanId");
        when(lendRecordService.queryByChannelParam(anyString(), any(), anyString())).thenReturn(lendRecord);

        StageOrderBO stageOrderBO = new StageOrderBO();
        stageOrderBO.setOrderStatus(OrderStatus.PAY_OFF);
        stageOrderBO.setAssetBank("testBank");
        stageOrderBO.setAssetId("testAssetId");
        when(repayPlanQueryService.stageOrderQuery(anyString(), anyString(), any())).thenReturn(stageOrderBO);

        when(settleCertRecordRepository.findByChannelParams(anyString(), anyString(), anyString())).thenReturn(null);

        when(delegatorFactory.getDelegator(IFundCoreDelegator.class)).thenReturn(fundCoreDelegator);
        OrderSettleCertApplyResultBO resultBO = new OrderSettleCertApplyResultBO().setResult(SUCCESS.name());
        when(fundCoreDelegator.applySettleCert(any(OrderSettleCertApplyBO.class))).thenReturn(resultBO);
        when(channelApiConfigs.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // When
        SettleCertResultBO result = settleCertService.settleCertApply(settleCertApplyBO);

        // Then
        assertNotNull(result);
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        verify(settleCertRecordRepository, times(1)).save(any(SettleCertRecord.class));
    }

    /**
     * TC002: 参数校验失败
     */
    @Test
    void testSettleCertApply_ValidateFailed_ThrowException() {
        // Given
        // 缺少必要参数
        SettleCertApplyBO invalidBO = new SettleCertApplyBO();

        // When & Then
        ApiBizException apiBizException = assertThrows(ApiBizException.class, () -> settleCertService.settleCertApply(invalidBO));
        assertEquals(apiBizException.getErrorCode(), ResponseEnum.PARAM_ERROR.getCode());
    }

    /**
     * TC003: 幂等性检查-已存在记录
     */
    @Test
    void testSettleCertApply_IdempotentCheck_RecordExists() {
        // Given
        SettleCertRecord existedRecord = new SettleCertRecord();
        existedRecord.setSettleCertStatus(SettleCertStatusEnum.ISSUED);
        existedRecord.setChannelLoanId("existedChannelLoanId");
        existedRecord.setRequestSerial("existedApplySerial");
        when(settleCertRecordRepository.findByChannelParams(anyString(), anyString(), anyString())).thenReturn(existedRecord);

        // When
        SettleCertResultBO result = settleCertService.settleCertApply(settleCertApplyBO);

        // Then
        assertNotNull(result);
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals(SettleCertStatusEnum.ISSUED, result.getSettleCertStatus());
    }

    /**
     * TC004：用户uid不存在
     */
    @Test
    void testSettleCertApply_UidNotExists() {
        // Given
        when(settleCertRecordRepository.findByChannelParams(anyString(), anyString(), anyString())).thenReturn(null);
        LendRecord lendRecord = new LendRecord();
        lendRecord.setCuid("testCuid");
        lendRecord.setOrderNo("testOrderNo");
        lendRecord.setChannelLoanId("testChannelLoanId");
        when(lendRecordService.queryByChannelParam(anyString(), any(), anyString())).thenReturn(lendRecord);

        // When & Then
        ApiBizException apiBizException = assertThrows(ApiBizException.class, () -> settleCertService.settleCertApply(settleCertApplyBO));
        assertEquals(ResponseEnum.SETTLE_CERT_APPLY_ERROR.getCode(), apiBizException.getErrorCode());
        assertNull(settleCertApplyBO.getUid());
    }

    /**
     * TC005：订单号不存在
     */
    @Test
    void testSettleCertApply_OrderNoNotExists() {
        // Given
        when(settleCertRecordRepository.findByChannelParams(anyString(), anyString(), anyString())).thenReturn(null);

        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid("testUid");
        lendRecord.setCuid("testCuid");
        lendRecord.setChannelLoanId("testChannelLoanId");
        when(lendRecordService.queryByChannelParam(anyString(), any(), anyString())).thenReturn(lendRecord);

        // When & Then
        ApiBizException apiBizException = assertThrows(ApiBizException.class, () -> settleCertService.settleCertApply(settleCertApplyBO));
        assertEquals(ResponseEnum.SETTLE_CERT_APPLY_ERROR.getCode(), apiBizException.getErrorCode());
        assertNotNull(settleCertApplyBO.getUid());
        assertNull(settleCertApplyBO.getOrderNo());
    }

    /**
     * TC006: 订单未结清
     */
    @Test
    void testSettleCertApply_OrderNotPayOff_ThrowException() {
        // Given
        when(settleCertRecordRepository.findByChannelParams(anyString(), anyString(), anyString())).thenReturn(null);

        LendRecord lendRecord = new LendRecord();
        lendRecord.setOrderNo("testOrderNo");
        lendRecord.setUid("testUid");
        when(lendRecordService.queryByChannelParam(anyString(), any(), anyString())).thenReturn(lendRecord);

        StageOrderBO stageOrderBO = new StageOrderBO();
        // 订单未结清
        stageOrderBO.setOrderStatus(OrderStatus.LENDING);
        when(repayPlanQueryService.stageOrderQuery(anyString(), anyString(), any())).thenReturn(stageOrderBO);

        // When & Then
        ApiBizException exception = assertThrows(ApiBizException.class, () -> settleCertService.settleCertApply(settleCertApplyBO));
        assertEquals(ResponseEnum.SETTLE_CERT_APPLY_ERROR.getCode(), exception.getCode());
        assertEquals("订单未结清", exception.getErrorMsg());
    }

    /**
     * TC007
     * 资金方信息缺失
     * 抛出资金方信息缺失异常
     */
    @Test
    void testSettleCertApply_BankInfoMissing_ThrowException() {
        // Given
        when(settleCertRecordRepository.findByChannelParams(anyString(), anyString(), anyString())).thenReturn(null);

        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid("testUid");
        lendRecord.setOrderNo("testOrderNo");
        when(lendRecordService.queryByChannelParam(anyString(), any(), anyString())).thenReturn(lendRecord);

        StageOrderBO stageOrderBO = new StageOrderBO();
        // 订单未结清
        stageOrderBO.setOrderStatus(OrderStatus.PAY_OFF);
        when(repayPlanQueryService.stageOrderQuery(anyString(), anyString(), any())).thenReturn(stageOrderBO);

        // When & Then
        ApiBizException exception = assertThrows(ApiBizException.class, () -> settleCertService.settleCertApply(settleCertApplyBO));
        assertEquals(ResponseEnum.SETTLE_CERT_APPLY_ERROR.getCode(), exception.getCode());
        assertEquals("资金方信息缺失", exception.getErrorMsg());
    }

    /**
     * TC008
     * 测试资金方返回非成功
     */
    @Test
    void testSettleCertApply_FundCoreNotSuccess_ThrowException() {
        // Given
        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid("testUid");
        lendRecord.setOrderNo("testOrderNo");
        lendRecord.setChannelLoanId("testChannelLoanId");
        when(lendRecordService.queryByChannelParam(anyString(), any(), anyString())).thenReturn(lendRecord);

        StageOrderBO stageOrderBO = new StageOrderBO();
        stageOrderBO.setOrderStatus(OrderStatus.PAY_OFF);
        stageOrderBO.setAssetBank("testBank");
        stageOrderBO.setAssetId("testAssetId");
        when(repayPlanQueryService.stageOrderQuery(anyString(), anyString(), any())).thenReturn(stageOrderBO);

        when(settleCertRecordRepository.findByChannelParams(anyString(), anyString(), anyString())).thenReturn(null);

        when(delegatorFactory.getDelegator(IFundCoreDelegator.class)).thenReturn(fundCoreDelegator);
        OrderSettleCertApplyResultBO resultBO = new OrderSettleCertApplyResultBO().setResult(PROCESS.name());
        when(fundCoreDelegator.applySettleCert(any(OrderSettleCertApplyBO.class))).thenReturn(resultBO);

        // When & Then
        ApiBizException exception = assertThrows(ApiBizException.class, () -> settleCertService.settleCertApply(settleCertApplyBO));
        assertEquals(ResponseEnum.SETTLE_CERT_APPLY_ERROR.getCode(), exception.getCode());
    }


    /**
     * TC009: 正常查询已开具证明
     */
    @Test
    void testQuerySettleCert_NormalCase_CertIssued() {
        // Given
        SettleCertRecord settleCertRecord = new SettleCertRecord();
        settleCertRecord.setSettleCertStatus(SettleCertStatusEnum.ISSUED);
        when(settleCertRecordRepository.findByChannelParams(anyString(), anyString(), anyString())).thenReturn(settleCertRecord);

        // When
        SettleCertResultBO result = settleCertService.querySettleCert(settleCertQueryBO);

        // Then
        assertNotNull(result);
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals(SettleCertStatusEnum.ISSUED, result.getSettleCertStatus());
    }

    /**
     * TC010: 参数缺失
     */
    @Test
    void testQuerySettleCert_ParamMissing_ThrowException() {
        // Given
        SettleCertQueryBO invalidBO = new SettleCertQueryBO()
                .setChannel("testChannel");
        // applySerial 和 channelLoanId 都为空

        // When & Then
        ApiBizException apiBizException = assertThrows(ApiBizException.class, () -> settleCertService.querySettleCert(invalidBO));
        assertEquals(ResponseEnum.PARAM_ERROR.getCode(), apiBizException.getCode());
    }

    /**
     * TC011: 无申请记录
     */
    @Test
    void testQuerySettleCert_NoApplyRecord_ThrowException() {
        // Given
        SettleCertQueryBO invalidBO = new SettleCertQueryBO()
                .setChannel("testChannel")
                .setChannelLoanId("testChannelLoanId");
        when(settleCertRecordRepository.findByChannelParams(anyString(), any(), any())).thenReturn(null);

        // When & Then
        ApiBizException apiBizException = assertThrows(ApiBizException.class, () -> settleCertService.querySettleCert(invalidBO));
        assertEquals(ResponseEnum.SETTLE_CERT_APPLY_NOT_EXIST.getCode(), apiBizException.getCode());
    }

    /**
     * TC012
     * 结清证明已开具
     */
    @Test
    void testQuerySettleCert_SettleCertIssued() {
        // Given
        SettleCertRecord settleCertRecord = new SettleCertRecord()
                .setChannel("testChannel")
                .setRequestSerial("testApplySerial")
                .setSettleCertStatus(SettleCertStatusEnum.ISSUED);
        when(settleCertRecordRepository.findByChannelParams(anyString(), any(), any())).thenReturn(settleCertRecord);

        // When
        SettleCertResultBO resultBO = settleCertService.querySettleCert(settleCertQueryBO);
        // Then
        assertEquals(ResponseEnum.SUCCESS, resultBO.getCode());
        assertEquals(SettleCertStatusEnum.ISSUED, resultBO.getSettleCertStatus());
    }


    /**
     * TC013
     * 测试订单对应资方，暂不支持结清证明开具
     */
    @Test
    void testSettleCertApply_BankNotSupport_ThrowException() {
        // Given
        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid("testUid");
        lendRecord.setOrderNo("testOrderNo");
        lendRecord.setChannelLoanId("testChannelLoanId");
        when(lendRecordService.queryByChannelParam(anyString(), any(), anyString())).thenReturn(lendRecord);

        StageOrderBO stageOrderBO = new StageOrderBO();
        stageOrderBO.setOrderStatus(OrderStatus.PAY_OFF);
        stageOrderBO.setAssetBank("testBank");
        stageOrderBO.setAssetId("testAssetId");
        when(repayPlanQueryService.stageOrderQuery(anyString(), anyString(), any())).thenReturn(stageOrderBO);

        when(settleCertRecordRepository.findByChannelParams(anyString(), anyString(), anyString())).thenReturn(null);

        when(channelApiConfigs.getUnSupportSettleCertBank()).thenReturn(Collections.singletonList("testBank"));

        // When & Then
        ApiBizException exception = assertThrows(ApiBizException.class, () -> settleCertService.settleCertApply(settleCertApplyBO));
        assertEquals(ResponseEnum.SETTLE_CERT_APPLY_ERROR.getCode(), exception.getCode());
        assertEquals("该订单对应资方，暂不支持结清证明开具", exception.getErrorMsg());
    }

}