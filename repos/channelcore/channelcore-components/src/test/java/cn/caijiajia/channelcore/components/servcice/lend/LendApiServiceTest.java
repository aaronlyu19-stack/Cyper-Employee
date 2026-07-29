package cn.caijiajia.channelcore.components.servcice.lend;


import cn.caijiajia.channelcore.components.api.LendApiService;
import cn.caijiajia.channelcore.components.config.Configs;
import cn.caijiajia.channelcore.components.domain.lend.*;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.lend.LendCheckService;
import cn.caijiajia.channelcore.components.service.lend.LendIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendParamEnhanceService;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.vo.StageOrderVO;
import cn.caijiajia.channelcore.vo.SubStageOrderInfo;
import cn.caijiajia.channelcore.vo.SubStageOrderVO;
import cn.caijiajia.channelcore.vo.TrialStageOrderVO;
import cn.caijiajia.channelcore.vo.TrialStagePlanVO;
import cn.caijiajia.channelcore.vo.TrialSubOrderVO;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.tradengine.apply.feignclient.TradengineApplyFeignClient;
import cn.caijiajia.tradengine.lend.common.resp.LendSchemeTrialResp;
import cn.caijiajia.tradengine.lend.common.resp.bo.SubLoanTrialBo;
import cn.caijiajia.tradengine.lend.common.resp.bo.SubTermTrialBo;
import cn.caijiajia.tradengine.lend.common.resp.bo.TermTrialBo;
import org.apache.commons.lang.time.DateUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LendApiServiceTest {
    @InjectMocks
    private LendApiService lendApiService;
    @InjectMocks
    private LendIntegrationService lendIntegrationService;
    @InjectMocks
    private TradeEngineProxy tradeEngineProxy;
    @Mock
    private LendParamEnhanceService lendParamEnhanceService;
    @Mock
    private LendCheckService lendCheckService;
    @Mock
    private TradengineApplyFeignClient tradengineApplyFeignClient;
    @Mock
    private Configs configs;


    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        lendApiService.setLendIntegrationService(lendIntegrationService);
        lendApiService.setConfigs(configs);
        lendIntegrationService.setTradeEngineProxy(tradeEngineProxy);
    }

    @Test
    public void testLendTrial_success() {
        // Arrange
        LendTrialBo input = new LendTrialBo();
        input.setChannel("testChannel");
        input.setUid("user123");
        input.setAssetBank("bank");
        input.setAssetId("assetId");
        input.setLendAmount(1000);
        input.setLendDate(new Date());
        input.setStage(6);
        input.setRepayMethod("A");
        input.setFirstRepaymentDate(DateUtils.addDays(new Date(), 30));
        input.setCycleIntervalValue(30);
        input.setLendFeeRate(new BigDecimal("0.05"));
        input.setProductCd("productCd");
        input.setCycleIntervalValue(30);
        input.setRepayMethod("A");
        input.setReqSerial("req");


        LendTrialBo result = new LendTrialBo();
        result.setLendAmount(10000);

        LendSchemeTrialResp trialResp = normalTrialResp();
        when(tradengineApplyFeignClient.trial(any())).thenReturn(normalTrialResp());

        // Act
        LendTrialBo output = lendApiService.lendTrial(input);

        // Assert
        assertNotNull(output);
        assertNotNull(output.getTrialStageOrderVO());
        assertNotNull(output.getTrialStageOrderVO().getTrialStagePlanVOList());

        TrialStageOrderVO trialStageOrderVO = output.getTrialStageOrderVO();
        assertEquals(trialStageOrderVO.getAprIntRate(), trialResp.getAprIntRate());
        assertEquals(trialStageOrderVO.getAmount(), trialResp.getTotalAmt());
        assertEquals(trialStageOrderVO.getPrinciple(), trialResp.getTotalPrincipal());
        assertEquals(trialStageOrderVO.getInterest(), trialResp.getTotalInterest());
        assertEquals(trialStageOrderVO.getWarrantyFee(), trialResp.getTotalGuaranteeFee());

        List<TrialStagePlanVO> trialStagePlanVOList = trialStageOrderVO.getTrialStagePlanVOList();
        for (int i = 0; i < trialStagePlanVOList.size(); i++) {
            assertEquals(trialStagePlanVOList.get(i).getPrinciple(), trialResp.getTermList().get(i).getPrincipal());
            assertEquals(trialStagePlanVOList.get(i).getInterest(), trialResp.getTermList().get(i).getInterest());
            assertEquals(trialStagePlanVOList.get(i).getWarrantyFee(), trialResp.getTermList().get(i).getGuaranteeFee());
        }
    }

    @Test
    public void testLendTrial_sub_success() {
        // Arrange
        LendTrialBo input = new LendTrialBo();
        input.setChannel("testChannel");
        input.setUid("user123");
        input.setAssetBank("bank");
        input.setAssetId("assetId");
        input.setLendAmount(1000);
        input.setLendDate(new Date());
        input.setStage(6);
        input.setRepayMethod("A");
        input.setFirstRepaymentDate(DateUtils.addDays(new Date(), 30));
        input.setCycleIntervalValue(30);
        input.setLendFeeRate(new BigDecimal("0.05"));
        input.setProductCd("productCd");
        input.setCycleIntervalValue(30);
        input.setRepayMethod("A");
        input.setReqSerial("req");

        LendTrialBo result = new LendTrialBo();
        result.setLendAmount(10000);

        LendSchemeTrialResp trialResp = subTrialResp();
        when(tradengineApplyFeignClient.trial(any())).thenReturn(trialResp);

        // Act
        LendTrialBo output = lendApiService.lendTrial(input);

        // Assert
        assertNotNull(output);
        assertNotNull(output.getTrialStageOrderVO());
        assertNotNull(output.getTrialStageOrderVO().getTrialStagePlanVOList());

        TrialStageOrderVO trialStageOrderVO = output.getTrialStageOrderVO();
        assertEquals(trialStageOrderVO.getAprIntRate(), trialResp.getAprIntRate());
        assertEquals(trialStageOrderVO.getAmount(), trialResp.getTotalAmt());
        assertEquals(trialStageOrderVO.getPrinciple(), trialResp.getTotalPrincipal());
        assertEquals(trialStageOrderVO.getInterest(), trialResp.getTotalInterest());
        assertEquals(trialStageOrderVO.getWarrantyFee(), trialResp.getTotalGuaranteeFee());

        List<TrialStagePlanVO> trialStagePlanVOList = trialStageOrderVO.getTrialStagePlanVOList();
        for (int i = 0; i < trialStagePlanVOList.size(); i++) {
            assertEquals(trialStagePlanVOList.get(i).getPrinciple(), trialResp.getTermList().get(i).getPrincipal());
            assertEquals(trialStagePlanVOList.get(i).getInterest(), trialResp.getTermList().get(i).getInterest());
            assertEquals(trialStagePlanVOList.get(i).getWarrantyFee(), trialResp.getTermList().get(i).getGuaranteeFee());
        }

        TrialSubOrderVO trialSubOrderVO = trialStageOrderVO.getTrialSubOrderVOList().get(0);

        SubStageOrderInfo subStageOrderInfo = trialSubOrderVO.getSubStageOrderInfo();
        SubLoanTrialBo subLoanTrialBo = trialResp.getSubLoanTrialList().get(0);
        assertEquals(subStageOrderInfo.getPrinciple(), subLoanTrialBo.getPrincipal());
        assertEquals(subStageOrderInfo.getSubAssetId(), subLoanTrialBo.getSubAssetId());

        List<TrialStagePlanVO> trialStagePlanVOList1 = trialSubOrderVO.getTrialStagePlanVOList();
        for (int i = 0; i < trialStagePlanVOList1.size(); i++) {
            assertEquals(trialStagePlanVOList1.get(i).getPrinciple(), subLoanTrialBo.getSubTermTrials().get(i).getPrincipal());
            assertEquals(trialStagePlanVOList1.get(i).getInterest(), subLoanTrialBo.getSubTermTrials().get(i).getInterest());
            assertEquals(trialStagePlanVOList1.get(i).getWarrantyFee(), subLoanTrialBo.getSubTermTrials().get(i).getGuaranteeFee());
        }
    }

    @Test
    public void testLendTrial_userNotExists_throwException() {
        // Arrange
        LendTrialBo input = new LendTrialBo();
        input.setChannel("testChannel");
        input.setUid("invalidUser");

        doThrow(Checker.newSeverException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST))
                .when(lendCheckService).checkUserApplyByUid("testChannel", "invalidUser");

        // Act & Assert
        CjjException exception = assertThrows(CjjException.class, () -> {
            lendApiService.lendTrial(input);
        });
        assertEquals(exception.getCode(),ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getInnerCode());
    }

    private LendSchemeTrialResp subTrialResp() {
        LendSchemeTrialResp trialResp = normalTrialResp();
        SubLoanTrialBo bo = new SubLoanTrialBo();
        bo.setPrincipal(5000);
        bo.setSubAssetId("ASSET_12345");
        bo.setContributionRatio(new BigDecimal("0.6"));
        bo.setBackUp(true);
        bo.setSubTermTrials(Arrays.asList(genSub(1, new Date()),
                genSub(2, DateUtils.addDays(new Date(), 2))));
        trialResp.setSubLoanTrialList(Arrays.asList(bo));
        return trialResp;
    }


    private LendSchemeTrialResp normalTrialResp() {
        LendSchemeTrialResp resp = new LendSchemeTrialResp();
        // 响应码和描述
        resp.setRespCode(200);
        resp.setRespMsg("Success");

        // 利率信息
        resp.setInterestRate(new BigDecimal("5.75")); // 年化利率
        resp.setAprIntRate(new BigDecimal("6.20"));   // APR年化利率
        // 金额信息
        resp.setTotalAmt(100);             // 总金额
        resp.setTotalPrincipal(90);        // 总本金
        resp.setTotalInterest(10);          // 总利息
        resp.setTotalGuaranteeFee(20);      // 总担保费
        resp.setTotalCouponAmt(1);          // 总优惠金额
        resp.setTotalAdjAmt(2);             // 总调整金额

        // 还款计划列表 (TermTrialBo)
        List<TermTrialBo> termList = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            TermTrialBo term = new TermTrialBo();
            termList.add(generateTestTermTrialBo(i, new Date()));
        }
        resp.setTermList(termList);
        return resp;
    }

    public static TermTrialBo generateTestTermTrialBo(int termNo, Date repaymentDate) {
        TermTrialBo termTrialBo = new TermTrialBo();
        // 期数
        termTrialBo.setTermNo(termNo);
        // 还款日
        termTrialBo.setRepaymentDate(repaymentDate);
        // 原始金额信息
        termTrialBo.setOriginalTotalAmount(10000);
        termTrialBo.setOriginalPrincipal(8000);
        termTrialBo.setOriginalInterest(1500);
        termTrialBo.setOriginalGuaranteeFee(500);
        // 应还金额信息
        termTrialBo.setTotalAmount(100);
        termTrialBo.setPrincipal(90);
        termTrialBo.setInterest(10);
        termTrialBo.setGuaranteeFee(5);
        // 优惠项
        termTrialBo.setCouponInterest(1);
        termTrialBo.setCouponGuaranteeFee(2);
        // 调整项
        termTrialBo.setAdjustPrincipal(3);
        termTrialBo.setAdjustInterest(4);
        termTrialBo.setAdjustGuaranteeFee(5);
        return termTrialBo;
    }

    public static SubTermTrialBo genSub(int termNo, Date repaymentDate) {
        SubTermTrialBo termTrialBo = new SubTermTrialBo();
        // 期数
        termTrialBo.setTermNo(termNo);
        // 还款日
        termTrialBo.setRepaymentDate(repaymentDate);
        // 原始金额信息
        termTrialBo.setOriginalTotalAmount(10000);
        termTrialBo.setOriginalPrincipal(8000);
        termTrialBo.setOriginalInterest(1500);
        termTrialBo.setOriginalGuaranteeFee(500);
        // 应还金额信息
        termTrialBo.setTotalAmount(100);
        termTrialBo.setPrincipal(90);
        termTrialBo.setInterest(10);
        termTrialBo.setGuaranteeFee(5);
        // 优惠项
        termTrialBo.setCouponInterest(1);
        termTrialBo.setCouponGuaranteeFee(2);
        // 调整项
        termTrialBo.setAdjustPrincipal(3);
        termTrialBo.setAdjustInterest(4);
        termTrialBo.setAdjustGuaranteeFee(5);
        return termTrialBo;
    }

    // ============ queryLendResult 单元测试 ============

    @Test
    public void testQueryLendResult_WhenResultIsNull_ShouldReturnNull() {
        // Arrange
        LendApplyInfoBo input = new LendApplyInfoBo();
        input.setOrderNo("ORDER123");

        when(lendIntegrationService.queryLendResult(input)).thenReturn(null);

        // Act
        LendApplyInfoBo result = lendApiService.queryLendResult(input);

        // Assert
        assertNull(result);
        verify(lendIntegrationService, times(1)).queryLendResult(input);
        verify(lendIntegrationService, never()).queryLendPlan(any());
    }

    @Test
    public void testQueryLendResult_WhenStatusIsNotLendSuccess_ShouldReturnWithoutQueryingPlan() {
        // Arrange
        LendApplyInfoBo input = new LendApplyInfoBo();
        input.setOrderNo("ORDER123");

        LendApplyInfoBo mockResult = new LendApplyInfoBo();
        mockResult.setOrderNo("ORDER123");
        mockResult.setSubmitStatus(LendSubmitStatusEnum.PROCESSING);

        when(lendIntegrationService.queryLendResult(input)).thenReturn(mockResult);

        // Act
        LendApplyInfoBo result = lendApiService.queryLendResult(input);

        // Assert
        assertNotNull(result);
        assertEquals("ORDER123", result.getOrderNo());
        assertEquals(LendSubmitStatusEnum.PROCESSING, result.getSubmitStatus());
        verify(lendIntegrationService, times(1)).queryLendResult(input);
        verify(lendIntegrationService, never()).queryLendPlan(any());
    }

    @Test
    public void testQueryLendResult_WhenUserLendInfoIsNull_ShouldQueryPlan() {
        // Arrange
        LendApplyInfoBo input = new LendApplyInfoBo();
        input.setOrderNo("ORDER123");

        LendApplyInfoBo mockResult = new LendApplyInfoBo();
        mockResult.setOrderNo("ORDER123");
        mockResult.setSubmitStatus(LendSubmitStatusEnum.LEND_SUCCESS);
        mockResult.setUserLendInfo(null); // userLendInfo 为 null

        LendPlanInfoBo mockPlan = createMockLendPlanWithSubStageOrders();

        when(lendIntegrationService.queryLendResult(input)).thenReturn(mockResult);
        when(lendIntegrationService.queryLendPlan(any())).thenReturn(mockPlan);

        // Act
        LendApplyInfoBo result = lendApiService.queryLendResult(input);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getStageOrderInfoList());
        assertEquals(2, result.getStageOrderInfoList().size());
        verify(lendIntegrationService, times(1)).queryLendResult(input);
        verify(lendIntegrationService, times(1)).queryLendPlan(any());
    }

    @Test
    public void testQueryLendResult_WhenAssetIdIsNull_ShouldQueryPlan() {
        // Arrange
        LendApplyInfoBo input = new LendApplyInfoBo();
        input.setOrderNo("ORDER123");

        UserLendInfoBO userLendInfo = new UserLendInfoBO();
        userLendInfo.setAssetId(null); // assetId 为 null

        LendApplyInfoBo mockResult = new LendApplyInfoBo();
        mockResult.setOrderNo("ORDER123");
        mockResult.setSubmitStatus(LendSubmitStatusEnum.LEND_SUCCESS);
        mockResult.setUserLendInfo(userLendInfo);

        LendPlanInfoBo mockPlan = createMockLendPlanWithSubStageOrders();

        when(lendIntegrationService.queryLendResult(input)).thenReturn(mockResult);
        when(lendIntegrationService.queryLendPlan(any())).thenReturn(mockPlan);

        // Act
        LendApplyInfoBo result = lendApiService.queryLendResult(input);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getStageOrderInfoList());
        assertEquals(2, result.getStageOrderInfoList().size());
        verify(lendIntegrationService, times(1)).queryLendResult(input);
        verify(lendIntegrationService, times(1)).queryLendPlan(any());
    }

    @Test
    public void testQueryLendResult_WhenUnsecuredLoan_ShouldSkipPlanQuery() {
        // Arrange
        LendApplyInfoBo input = new LendApplyInfoBo();
        input.setOrderNo("ORDER123");

        UserLendInfoBO userLendInfo = new UserLendInfoBO();
        userLendInfo.setAssetId("UNSECURED_ASSET_001");

        LendApplyInfoBo mockResult = new LendApplyInfoBo();
        mockResult.setOrderNo("ORDER123");
        mockResult.setSubmitStatus(LendSubmitStatusEnum.LEND_SUCCESS);
        mockResult.setUserLendInfo(userLendInfo);

        when(lendIntegrationService.queryLendResult(input)).thenReturn(mockResult);
        when(configs.getUnsecuredAssetList()).thenReturn(Arrays.asList("UNSECURED_ASSET_001", "UNSECURED_ASSET_002"));

        // Act
        LendApplyInfoBo result = lendApiService.queryLendResult(input);

        // Assert
        assertNotNull(result);
        assertEquals("ORDER123", result.getOrderNo());
        assertNull(result.getStageOrderInfoList()); // 未查询还款计划，所以为 null
        verify(lendIntegrationService, times(1)).queryLendResult(input);
        verify(lendIntegrationService, never()).queryLendPlan(any()); // 验证没有查询还款计划
    }

    @Test
    public void testQueryLendResult_WhenNormalLoan_ShouldQueryPlanWithSubStageOrders() {
        // Arrange
        LendApplyInfoBo input = new LendApplyInfoBo();
        input.setOrderNo("ORDER123");

        UserLendInfoBO userLendInfo = new UserLendInfoBO();
        userLendInfo.setAssetId("NORMAL_ASSET_001");

        LendApplyInfoBo mockResult = new LendApplyInfoBo();
        mockResult.setOrderNo("ORDER123");
        mockResult.setSubmitStatus(LendSubmitStatusEnum.LEND_SUCCESS);
        mockResult.setUserLendInfo(userLendInfo);

        LendPlanInfoBo mockPlan = createMockLendPlanWithSubStageOrders();

        when(lendIntegrationService.queryLendResult(input)).thenReturn(mockResult);
        when(lendIntegrationService.queryLendPlan(any())).thenReturn(mockPlan);
        when(configs.getUnsecuredAssetList()).thenReturn(Arrays.asList("UNSECURED_ASSET_001"));

        // Act
        LendApplyInfoBo result = lendApiService.queryLendResult(input);

        // Assert
        assertNotNull(result);
        assertEquals("ORDER123", result.getOrderNo());
        assertNotNull(result.getStageOrderInfoList());
        assertEquals(2, result.getStageOrderInfoList().size());
        assertEquals("SUB_ORDER_1", result.getStageOrderInfoList().get(0).getSubOrderNo());
        assertEquals("SUB_ORDER_2", result.getStageOrderInfoList().get(1).getSubOrderNo());
        verify(lendIntegrationService, times(1)).queryLendResult(input);
        verify(lendIntegrationService, times(1)).queryLendPlan(any());
    }

    @Test
    public void testQueryLendResult_WhenNormalLoanButNoSubStageOrders_ShouldNotSetStageOrderInfoList() {
        // Arrange
        LendApplyInfoBo input = new LendApplyInfoBo();
        input.setOrderNo("ORDER123");

        UserLendInfoBO userLendInfo = new UserLendInfoBO();
        userLendInfo.setAssetId("NORMAL_ASSET_001");

        LendApplyInfoBo mockResult = new LendApplyInfoBo();
        mockResult.setOrderNo("ORDER123");
        mockResult.setSubmitStatus(LendSubmitStatusEnum.LEND_SUCCESS);
        mockResult.setUserLendInfo(userLendInfo);

        LendPlanInfoBo mockPlan = createMockLendPlanWithoutSubStageOrders();

        when(lendIntegrationService.queryLendResult(input)).thenReturn(mockResult);
        when(lendIntegrationService.queryLendPlan(any())).thenReturn(mockPlan);
        when(configs.getUnsecuredAssetList()).thenReturn(Arrays.asList("UNSECURED_ASSET_001"));

        // Act
        LendApplyInfoBo result = lendApiService.queryLendResult(input);

        // Assert
        assertNotNull(result);
        assertEquals("ORDER123", result.getOrderNo());
        assertNull(result.getStageOrderInfoList()); // subStageOrderVOList 为 null，所以不设置
        verify(lendIntegrationService, times(1)).queryLendResult(input);
        verify(lendIntegrationService, times(1)).queryLendPlan(any());
    }

    // ============ 辅助方法 ============

    /**
     * 创建包含 SubStageOrders 的还款计划
     */
    private LendPlanInfoBo createMockLendPlanWithSubStageOrders() {
        LendPlanInfoBo planInfoBo = new LendPlanInfoBo();
        StageOrderBO stageOrderVO = new StageOrderBO();

        // 创建 SubStageOrderVO 列表
        SubStageOrderVO subOrder1 = new SubStageOrderVO();
        SubStageOrderInfo subInfo1 = new SubStageOrderInfo();
        subInfo1.setSubOrderNo("SUB_ORDER_1");
        subInfo1.setPrinciple(5000);
        subOrder1.setSubStageOrderInfo(subInfo1);

        SubStageOrderVO subOrder2 = new SubStageOrderVO();
        SubStageOrderInfo subInfo2 = new SubStageOrderInfo();
        subInfo2.setSubOrderNo("SUB_ORDER_2");
        subInfo2.setPrinciple(3000);
        subOrder2.setSubStageOrderInfo(subInfo2);

        stageOrderVO.setSubStageOrderVOList(Arrays.asList(subOrder1, subOrder2));
        planInfoBo.setStageOrder(stageOrderVO);

        return planInfoBo;
    }

    /**
     * 创建不包含 SubStageOrders 的还款计划
     */
    private LendPlanInfoBo createMockLendPlanWithoutSubStageOrders() {
        LendPlanInfoBo planInfoBo = new LendPlanInfoBo();
        StageOrderBO stageOrderVO = new StageOrderBO();
        stageOrderVO.setSubStageOrderVOList(null);
        planInfoBo.setStageOrder(stageOrderVO);

        return planInfoBo;
    }
}
