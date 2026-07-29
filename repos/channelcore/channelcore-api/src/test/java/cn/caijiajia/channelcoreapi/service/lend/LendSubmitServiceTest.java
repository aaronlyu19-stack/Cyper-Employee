package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendSubmitBusinessType;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.card.QueryCardService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LendSubmitServiceTest {

    @InjectMocks
    private LendSubmitService lendSubmitService;

    @Mock
    private LendRecordService lendRecordService;

    @Mock
    private LendEngineService lendEngineService;

    @Mock
    private RiskAccountService riskAccountService;

    @Mock
    private RepayPlanQueryService repayPlanQueryService;

    @Mock
    private LendMapping lendMapping;

    @Mock
    private QueryCardService queryCardService;

    private LendSubmitBO lendSubmitBO;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        lendSubmitBO = new LendSubmitBO()
                .setLendSerial("TEST_SERIAL")
                .setBankCardNo("6228480402564890018")
                .setBank("ICBC")
                .setAssetId("ASSET_001")
                .setAmount(1000)
                .setUsableCouponId("COUPON_001")
                .setProductCode("PROD_001")
                .setPurpose("消费")
                .setChannel("CHANNEL_001")
                .setUid("UID_001")
                .setCuid("CUID_001")
                .setLentTime(LocalDateTime.now())
                .setLendSubmitBusinessType(LendSubmitBusinessType.LOAN_PLAN_RETURNED);
    }

    /**
     * 测试回灌模式下的借款提交
     */
    @Test
    public void testLendSubmit_LoanPlanPulled_Success() {
        // 准备数据
        lendSubmitBO.setLendSubmitBusinessType(LendSubmitBusinessType.LOAN_PLAN_PULLED);

        LeLendSubmitResultBO submitResultBO = new LeLendSubmitResultBO()
                .setOrderNo("ORDER_001")
                .setRespCode(ResponseEnum.SUCCESS.getCode())
                .setRespMsg(ResponseEnum.SUCCESS.getMsg());

        when(lendEngineService.submitLend(any(LeLendSubmitBO.class))).thenReturn(submitResultBO);

        // 执行测试
        LeLendConfirmResultBO result = lendSubmitService.lendSubmit(lendSubmitBO);

        // 验证结果
        assertNotNull(result);
        assertEquals("ORDER_001", result.getOrderNo());
        verify(lendEngineService, times(1)).submitLend(any(LeLendSubmitBO.class));
    }

    /**
     * 测试幂等性检查通过的情况
     */
    @Test
    public void testLendSubmit_IdempotentCheckPass() {
        LeLendResultBO resultBO = new LeLendResultBO()
                .setOrderNo("EXISTING_ORDER")
                .setAssetBank("ICBC")
                .setAssetProductId("ASSET_001");

        when(lendEngineService.lendResult(anyString())).thenReturn(resultBO);

        // 执行测试
        LeLendConfirmResultBO result = lendSubmitService.lendSubmit(lendSubmitBO);

        // 验证结果
        assertNotNull(result);
        assertEquals("EXISTING_ORDER", result.getOrderNo());
        assertEquals("ICBC", result.getAssetBank());
        verify(lendEngineService, times(1)).lendResult(anyString());
        verify(queryCardService, never()).getCardIdByBankCardNo(anyString());
    }

    /**
     * 测试正常借款流程成功的情况
     */
    @Test
    public void testLendSubmit_NormalFlow_Success() {
        // 设置幂等检查无记录
        when(lendEngineService.lendResult(anyString())).thenReturn(null);

        // 设置获取卡ID
        when(queryCardService.getCardIdByBankCardNo(anyString())).thenReturn("CARD_001");

        // 设置提交借款成功
        LeLendSubmitResultBO submitResultBO = new LeLendSubmitResultBO()
                .setOrderNo("ORDER_001")
                .setRespCode(ResponseEnum.SUCCESS.getCode())
                .setRespMsg(ResponseEnum.SUCCESS.getMsg());

        when(lendEngineService.submitLend(any(LeLendSubmitBO.class))).thenReturn(submitResultBO);

        // 设置确认借款成功
        LeLendConfirmResultBO confirmResultBO = new LeLendConfirmResultBO()
                .setOrderNo("ORDER_001")
                .setAssetBank("ICBC")
                .setAssetProductId("ASSET_001")
                .setRespCode(ResponseEnum.SUCCESS.getCode())
                .setRespMsg(ResponseEnum.SUCCESS.getMsg());

        when(lendEngineService.confirmLend(any(LeLendConfirmBO.class))).thenReturn(confirmResultBO);

        // 执行测试
        LeLendConfirmResultBO result = lendSubmitService.lendSubmit(lendSubmitBO);

        // 验证结果
        assertNotNull(result);
        assertEquals("ORDER_001", result.getOrderNo());
        assertEquals("ICBC", result.getAssetBank());
        verify(lendEngineService, times(1)).submitLend(any(LeLendSubmitBO.class));
        verify(lendEngineService, times(1)).confirmLend(any(LeLendConfirmBO.class));
    }

    /**
     * 测试借款提交失败的情况
     */
    @Test
    public void testLendSubmit_SubmitFailed() {
        when(lendEngineService.lendResult(anyString())).thenReturn(null);
        when(queryCardService.getCardIdByBankCardNo(anyString())).thenReturn("CARD_001");
        when(lendEngineService.submitLend(any(LeLendSubmitBO.class))).thenReturn(null);

        // 执行测试并验证异常
        try {
            lendSubmitService.lendSubmit(lendSubmitBO);
            fail("Expected ApiBizException to be thrown");
        } catch (ApiBizException e) {
            assertEquals(ResponseEnum.LEND_SUBMIT_FAIL.getCode(), e.getErrorCode());
        }
    }

    /**
     * 测试借款确认失败的情况
     */
    @Test
    public void testLendSubmit_ConfirmFailed() {
        when(lendEngineService.lendResult(anyString())).thenReturn(null);
        when(queryCardService.getCardIdByBankCardNo(anyString())).thenReturn("CARD_001");

        LeLendSubmitResultBO submitResultBO = new LeLendSubmitResultBO()
                .setOrderNo("ORDER_001")
                .setRespCode(ResponseEnum.SUCCESS.getCode())
                .setRespMsg(ResponseEnum.SUCCESS.getMsg());

        when(lendEngineService.submitLend(any(LeLendSubmitBO.class))).thenReturn(submitResultBO);
        when(lendEngineService.confirmLend(any(LeLendConfirmBO.class))).thenReturn(null);

        // 执行测试并验证异常
        try {
            lendSubmitService.lendSubmit(lendSubmitBO);
            fail("Expected ApiBizException to be thrown");
        } catch (ApiBizException e) {
            assertEquals(ResponseEnum.LEND_SUBMIT_FAIL.getCode(), e.getErrorCode());
        }
    }

    /**
     * 测试过程中发生异常的情况
     */
    @Test
    public void testLendSubmit_ExceptionThrown() {
        when(lendEngineService.lendResult(anyString())).thenThrow(new RuntimeException("System Error"));

        // 执行测试并验证异常
        try {
            lendSubmitService.lendSubmit(lendSubmitBO);
            fail("Expected Exception to be thrown");
        } catch (Exception e) {
            assertEquals("System Error", e.getMessage());
        }
    }

    @Test
    public void test_queryLendResult_when_channelLoanId_and_channelLendSerial_are_blank() {
        // Arrange
        LendResultQueryReq req = (LendResultQueryReq) new LendResultQueryReq()
                .setChannelLendSerial("")
                .setChannelLoanId("")
                .setChannel("testChannel");

        // Act & Assert
        LendResultQueryResp resp = lendSubmitService.queryLendResult(req);
        assertEquals(ResponseEnum.PARAM_ERROR.getCode(), resp.getCode());
        assertEquals("渠道订单号和渠道借款流水号不能同时为空", resp.getMsg());
    }

    @Test
    public void test_queryLendResult_when_lendRecord_not_found() {
        // Arrange
        LendResultQueryReq req = (LendResultQueryReq) new LendResultQueryReq()
                .setChannelLendSerial("serial")
                .setChannel("testChannel");

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), isNull())).thenReturn(null);

        // Act & Assert
        LendResultQueryResp resp = lendSubmitService.queryLendResult(req);
        assertEquals(ResponseEnum.LEND_RECORD_NOT_EXIST.getCode(), resp.getCode());
    }

    @Test
    public void test_queryLendResult_when_querLocalLendRecord_is_true() {
        // Arrange
        LendResultQueryReq req = (LendResultQueryReq) new LendResultQueryReq()
                .setChannelLendSerial("serial")
                .setQuerLocalLendRecord(true)
                .setChannel("testChannel");

        LendRecord record = new LendRecord()
                .setLoanStatus(LendStatus.SUBMIT_FAIL)
                .setMessage("本地失败")
                .setAuditStatus(AuditStatus.rejected)
                .setLendSerial("lendSerial")
                .setStage(12)
                .setAmount(10000)
                .setOrderNo("order123");

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), isNull())).thenReturn(record);

        // Act
        LendResultQueryResp resp = lendSubmitService.queryLendResult(req);

        // Assert
        assertEquals(ResponseEnum.SUCCESS.getCode(), resp.getCode());
        assertEquals("本地失败", resp.getMsg());
        assertEquals(LendStatus.SUBMIT_FAIL.getStatus(), resp.getLendStatus());
        assertEquals("lendSerial", resp.getLendSerial());
        assertEquals("rejected", resp.getAuditStatus());
    }

    @Test
    public void test_queryLendResult_when_loan_status_processing_or_submit_failed() {
        // Arrange
        LendResultQueryReq req = (LendResultQueryReq) new LendResultQueryReq()
                .setChannelLendSerial("serial")
                .setChannel("testChannel");

        LendRecord record = new LendRecord()
                .setLoanStatus(LendStatus.PROCESSING)
                .setMessage("处理中")
                .setLendSerial("lendSerial");

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), isNull())).thenReturn(record);

        // Act
        LendResultQueryResp resp = lendSubmitService.queryLendResult(req);

        // Assert
        assertEquals(ResponseEnum.SUCCESS.getCode(), resp.getCode());
        assertEquals("处理中", resp.getMsg());
        assertEquals(LendStatus.PROCESSING.getStatus(), resp.getLendStatus());
        assertEquals("lendSerial", resp.getLendSerial());
    }

    @Test
    public void test_queryLendResult_when_leLendResultBO_null() {
        // Arrange
        LendResultQueryReq req = (LendResultQueryReq) new LendResultQueryReq()
                .setChannelLendSerial("serial")
                .setChannel("testChannel");

        LendRecord record = new LendRecord()
                .setLoanStatus(LendStatus.PRE_PROCESSING)
                .setMessage("等待中")
                .setLendSerial("lendSerial");

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), isNull())).thenReturn(record);
        when(lendEngineService.lendResult("lendSerial")).thenReturn(null);

        final LendResultQueryResp resp = lendSubmitService.queryLendResult(req);
        assertNotNull(resp);
        assertEquals(ResponseEnum.SUCCESS.getCode(), resp.getCode());
        assertEquals("等待中", resp.getMsg());
        assertEquals(LendStatus.PRE_PROCESSING.getStatus(), resp.getLendStatus());
    }

    @Test
    public void test_queryLendResult_when_transferLendStatus_returns_null() {
        // Arrange
        LendResultQueryReq req = (LendResultQueryReq) new LendResultQueryReq()
                .setChannelLendSerial("serial")
                .setChannel("testChannel");

        LendRecord record = new LendRecord()
                .setLoanStatus(LendStatus.PRE_PROCESSING)
                .setMessage("等待中")
                .setLendSerial("lendSerial");

        LeLendResultBO leLendResultBO = new LeLendResultBO()
                .setLendStatus("UNKNOWN");

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), isNull())).thenReturn(record);
        when(lendEngineService.lendResult("lendSerial")).thenReturn(leLendResultBO);
        when(lendMapping.transferLendStatus("UNKNOWN")).thenReturn(null);

        final LendResultQueryResp resp = lendSubmitService.queryLendResult(req);
        assertNotNull(resp);
        assertEquals(ResponseEnum.SUCCESS.getCode(), resp.getCode());
        assertEquals("等待中", resp.getMsg());
        assertEquals(LendStatus.PRE_PROCESSING.getStatus(), resp.getLendStatus());
    }

    @Test
    public void test_queryLendResult_success_with_order_info() {
        // Arrange
        LendResultQueryReq req = (LendResultQueryReq) new LendResultQueryReq()
                .setChannelLendSerial("serial")
                .setChannel("testChannel");

        LendRecord record = new LendRecord()
                .setLoanStatus(LendStatus.PRE_PROCESSING)
                .setMessage("等待中")
                .setLendSerial("lendSerial")
                .setUid("uid123")
                .setCuid("cuid123")
                .setUpdatedAt(LocalDateTime.now());

        LeLendResultBO leLendResultBO = new LeLendResultBO()
                .setLendStatus(LendStatus.SUCCESS.name())
                .setStatusDesc("成功")
                .setOrderNo("order123");

        when(lendRecordService.queryByChannelParam(anyString(), anyString(), isNull())).thenReturn(record);
        when(lendEngineService.lendResult("lendSerial")).thenReturn(leLendResultBO);
        when(lendMapping.transferLendStatus(LendStatus.SUCCESS.name())).thenReturn(LendStatus.SUCCESS);

        StageOrderBO stageOrderBO = new StageOrderBO()
                .setTotalStage(12)
                .setLendAmount(10000)
                .setAnnualFeeRate(BigDecimal.valueOf(0.1))
                .setFirstInterestDate(LocalDate.now());

        when(repayPlanQueryService.stageOrderQuery("uid123", "order123", null)).thenReturn(stageOrderBO);

        RiskAccountLimitBO riskAccountLimitBO = new RiskAccountLimitBO();
        riskAccountLimitBO.setAvailableLimit(50000);

        when(riskAccountService.queryRiskAccountLimit("testChannel", "uid123")).thenReturn(riskAccountLimitBO);

        // Act
        LendResultQueryResp resp = lendSubmitService.queryLendResult(req);

        // Assert
        assertNotNull(resp);
        assertEquals(ResponseEnum.SUCCESS.getCode(), resp.getCode());
        assertEquals("等待中", resp.getMsg());
        assertEquals(LendStatus.PRE_PROCESSING.getStatus(), resp.getLendStatus());
    }
}
