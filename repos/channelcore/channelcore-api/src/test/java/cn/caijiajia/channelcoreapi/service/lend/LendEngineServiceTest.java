package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LeLendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.lend.ILendDelegator;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * LendEngineService 单元测试
 *
 * 测试覆盖:
 * - orderInfoQuery: 订单信息查询
 * - queryLendingOrder: 放款中订单查询和过滤
 * - lendRoute: 借款路由(重资产/轻资产)
 * - trailLendScheme: 借款试算
 * - submitLend: 借款申请提交
 * - confirmLend: 借款申请确认
 * - lendResult: 借款结果查询
 * - syncLendResult: 借款结果同步(包含特殊业务逻辑)
 *
 * @author wangtaotao
 * @date 2025-12-17
 */
@RunWith(MockitoJUnitRunner.class)
public class LendEngineServiceTest {

    private static final String TEST_UID = "testUid123";
    private static final String TEST_CHANNEL = "testChannel";
    private static final String TEST_LEND_SERIAL = "LEND20251217001";

    @InjectMocks
    private LendEngineService lendEngineService;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private ILendDelegator lendDelegator;

    @Before
    public void setUp() {
        // 模拟 DelegatorFactory 返回 lendDelegator
        when(delegatorFactory.getDelegator(ILendDelegator.class)).thenReturn(lendDelegator);
    }

    // ==================== orderInfoQuery 测试 ====================

    /**
     * 测试: 订单信息查询成功
     */
    @Test
    public void testOrderInfoQuery_Success() {
        // Given
        LeQueryOrderInfoBO queryBO = new LeQueryOrderInfoBO();
        queryBO.setUid(TEST_UID);
        queryBO.setLendStatues(Collections.singletonList(LeLendStatus.LENDING.getLendStatus()));

        LeQueryOrderInfoResultBO expectedResult = new LeQueryOrderInfoResultBO();
        LeQueryOrderInfoResultBO.OrderInfoBo orderInfo = new LeQueryOrderInfoResultBO.OrderInfoBo();
        orderInfo.setOrderNo(TEST_LEND_SERIAL);
        orderInfo.setLendSource(TEST_CHANNEL);
        expectedResult.setOrderInfoBos(Collections.singletonList(orderInfo));

        when(lendDelegator.orderInfoQuery(queryBO)).thenReturn(expectedResult);

        // When
        LeQueryOrderInfoResultBO result = lendEngineService.orderInfoQuery(queryBO);

        // Then
        assertNotNull("查询结果不应为null", result);
        assertEquals("订单列表大小应为1", 1, result.getOrderInfoBos().size());
        assertEquals("订单流水号应匹配", TEST_LEND_SERIAL, result.getOrderInfoBos().get(0).getOrderNo());
        verify(lendDelegator, times(1)).orderInfoQuery(queryBO);
    }

    /**
     * 测试: 订单信息查询返回null
     */
    @Test
    public void testOrderInfoQuery_ReturnsNull() {
        // Given
        LeQueryOrderInfoBO queryBO = new LeQueryOrderInfoBO();
        queryBO.setUid(TEST_UID);
        when(lendDelegator.orderInfoQuery(queryBO)).thenReturn(null);

        // When
        LeQueryOrderInfoResultBO result = lendEngineService.orderInfoQuery(queryBO);

        // Then
        assertNull("查询结果应为null", result);
        verify(lendDelegator, times(1)).orderInfoQuery(queryBO);
    }

    // ==================== queryLendingOrder 测试 ====================

    /**
     * 测试: 查询放款中订单成功 - 精确匹配渠道
     */
    @Test
    public void testQueryLendingOrder_Success_ExactMatch() {
        // Given
        LeQueryOrderInfoResultBO resultBO = new LeQueryOrderInfoResultBO();
        LeQueryOrderInfoResultBO.OrderInfoBo order1 = new LeQueryOrderInfoResultBO.OrderInfoBo();
        order1.setOrderNo("LEND001");
        order1.setLendSource(TEST_CHANNEL);

        LeQueryOrderInfoResultBO.OrderInfoBo order2 = new LeQueryOrderInfoResultBO.OrderInfoBo();
        order2.setOrderNo("LEND002");
        order2.setLendSource("otherChannel");

        resultBO.setOrderInfoBos(Arrays.asList(order1, order2));

        when(lendDelegator.orderInfoQuery(any(LeQueryOrderInfoBO.class))).thenReturn(resultBO);

        // When
        List<LeQueryOrderInfoResultBO.OrderInfoBo> result =
                lendEngineService.queryLendingOrder(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull("结果不应为null", result);
        assertEquals("应只返回匹配渠道的订单", 1, result.size());
        assertEquals("订单流水号应为LEND001", "LEND001", result.get(0).getOrderNo());
        assertEquals("渠道应匹配", TEST_CHANNEL, result.get(0).getLendSource());
    }

    /**
     * 测试: 查询放款中订单 - 渠道包含匹配
     */
    @Test
    public void testQueryLendingOrder_ContainsMatch() {
        // Given
        LeQueryOrderInfoResultBO resultBO = new LeQueryOrderInfoResultBO();
        LeQueryOrderInfoResultBO.OrderInfoBo order = new LeQueryOrderInfoResultBO.OrderInfoBo();
        order.setOrderNo("LEND003");
        order.setLendSource(TEST_CHANNEL + "_subChannel");  // 包含目标渠道

        resultBO.setOrderInfoBos(Collections.singletonList(order));
        when(lendDelegator.orderInfoQuery(any(LeQueryOrderInfoBO.class))).thenReturn(resultBO);

        // When
        List<LeQueryOrderInfoResultBO.OrderInfoBo> result =
                lendEngineService.queryLendingOrder(TEST_UID, TEST_CHANNEL);

        // Then
        assertEquals("应返回包含目标渠道的订单", 1, result.size());
        assertTrue("渠道名应包含目标渠道", result.get(0).getLendSource().contains(TEST_CHANNEL));
    }

    /**
     * 测试: 查询放款中订单 - 无匹配订单
     */
    @Test
    public void testQueryLendingOrder_NoMatchingOrders() {
        // Given
        LeQueryOrderInfoResultBO resultBO = new LeQueryOrderInfoResultBO();
        LeQueryOrderInfoResultBO.OrderInfoBo order = new LeQueryOrderInfoResultBO.OrderInfoBo();
        order.setLendSource("differentChannel");
        resultBO.setOrderInfoBos(Collections.singletonList(order));

        when(lendDelegator.orderInfoQuery(any(LeQueryOrderInfoBO.class))).thenReturn(resultBO);

        // When
        List<LeQueryOrderInfoResultBO.OrderInfoBo> result =
                lendEngineService.queryLendingOrder(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull("结果不应为null", result);
        assertTrue("应返回空列表", result.isEmpty());
    }

    /**
     * 测试: 查询放款中订单 - 返回null
     */
    @Test
    public void testQueryLendingOrder_ReturnsNull() {
        // Given
        when(lendDelegator.orderInfoQuery(any(LeQueryOrderInfoBO.class))).thenReturn(null);

        // When
        List<LeQueryOrderInfoResultBO.OrderInfoBo> result =
                lendEngineService.queryLendingOrder(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull("结果不应为null", result);
        assertTrue("应返回空列表", result.isEmpty());
    }

    /**
     * 测试: 查询放款中订单 - 订单列表为空
     */
    @Test
    public void testQueryLendingOrder_EmptyOrderList() {
        // Given
        LeQueryOrderInfoResultBO resultBO = new LeQueryOrderInfoResultBO();
        resultBO.setOrderInfoBos(Collections.emptyList());
        when(lendDelegator.orderInfoQuery(any(LeQueryOrderInfoBO.class))).thenReturn(resultBO);

        // When
        List<LeQueryOrderInfoResultBO.OrderInfoBo> result =
                lendEngineService.queryLendingOrder(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull("结果不应为null", result);
        assertTrue("应返回空列表", result.isEmpty());
    }

    // ==================== lendRoute (重资产) 测试 ====================

    /**
     * 测试: 借款路由(重资产)成功
     */
    @Test
    public void testLendRoute_HeavyAsset_Success() {
        // Given
        LendRouteBO lendRouteBO = new LendRouteBO();
        lendRouteBO.setUid(TEST_UID);
        lendRouteBO.setChannel(TEST_CHANNEL);

        LendRouteInfoBO expectedResult = new LendRouteInfoBO();
        expectedResult.setAssetBank("ROUTE001");

        when(lendDelegator.lendRoute(any(LendRouteReqBO.class))).thenReturn(expectedResult);

        // When
        LendRouteInfoBO result = lendEngineService.lendRoute(lendRouteBO);

        // Then
        assertNotNull("路由结果不应为null", result);
        assertEquals("路由代码应匹配", "ROUTE001", result.getAssetBank());
        verify(lendDelegator, times(1)).lendRoute(any(LendRouteReqBO.class));
    }

    /**
     * 测试: 借款路由(重资产)异常 - 应抛出ApiBizException
     */
    @Test
    public void testLendRoute_HeavyAsset_Exception() {
        // Given
        LendRouteBO lendRouteBO = new LendRouteBO();
        lendRouteBO.setUid(TEST_UID);

        when(lendDelegator.lendRoute(any(LendRouteReqBO.class)))
                .thenThrow(new RuntimeException("网络异常"));

        // When & Then
        try {
            lendEngineService.lendRoute(lendRouteBO);
            fail("应抛出ApiBizException异常");
        } catch (ApiBizException e) {
            assertEquals("异常码应为LEND_ROUTE_ERROR",
                    ResponseEnum.LEND_ROUTE_ERROR.getCode(), e.getErrorCode());
        }

        verify(lendDelegator, times(1)).lendRoute(any(LendRouteReqBO.class));
    }

    // ==================== lendRoute (轻资产) 测试 ====================

    /**
     * 测试: 借款路由(轻资产)成功
     */
    @Test
    public void testLendRoute_LightAsset_Success() {
        // Given
        LightLendRouteReq lightReq = new LightLendRouteReq();
        lightReq.setUid(TEST_UID);

        LendRouteV3Resp expectedResp = new LendRouteV3Resp();
        expectedResp.setRespCode(200);

        when(lendDelegator.lendRoute(lightReq)).thenReturn(expectedResp);

        // When
        LendRouteV3Resp result = lendEngineService.lendRoute(lightReq);

        // Then
        assertNotNull("路由结果不应为null", result);
        assertEquals("响应码应为200", 200, result.getRespCode());
        verify(lendDelegator, times(1)).lendRoute(lightReq);
    }

    // ==================== trailLendScheme 测试 ====================

    /**
     * 测试: 借款试算成功
     */
    @Test
    public void testTrailLendScheme_Success() {
        // Given
        LendEngineLendTrialBO trialBO = new LendEngineLendTrialBO();
        trialBO.setUid(TEST_UID);
        trialBO.setLendAmount(10000);
        trialBO.setStage(12);

        LeLendSchemeTrailResultBO expectedResult = new LeLendSchemeTrailResultBO();
        expectedResult.setTotalLendAmount(11000);

        when(lendDelegator.trailLendScheme(trialBO)).thenReturn(expectedResult);

        // When
        LeLendSchemeTrailResultBO result = lendEngineService.trailLendScheme(trialBO);

        // Then
        assertNotNull("试算结果不应为null", result);
        assertEquals("总金额应为11000", Integer.valueOf(11000), result.getTotalLendAmount());
        verify(lendDelegator, times(1)).trailLendScheme(trialBO);
    }

    /**
     * 测试: 借款试算异常 - 应抛出ApiBizException
     */
    @Test
    public void testTrailLendScheme_Exception() {
        // Given
        LendEngineLendTrialBO trialBO = new LendEngineLendTrialBO();
        trialBO.setUid(TEST_UID);

        when(lendDelegator.trailLendScheme(trialBO))
                .thenThrow(new RuntimeException("试算服务异常"));

        // When & Then
        try {
            lendEngineService.trailLendScheme(trialBO);
            fail("应抛出ApiBizException异常");
        } catch (ApiBizException e) {
            assertEquals("异常码应为LEND_TRIAL_ERROR",
                    ResponseEnum.LEND_TRIAL_ERROR.getCode(), e.getErrorCode());
        }

        verify(lendDelegator, times(1)).trailLendScheme(trialBO);
    }

    // ==================== submitLend 测试 ====================

    /**
     * 测试: 借款申请提交成功
     */
    @Test
    public void testSubmitLend_Success() {
        // Given
        LeLendSubmitBO submitBO = new LeLendSubmitBO();
        submitBO.setUid(TEST_UID);
        submitBO.setLendAmount(10000);

        LeLendSubmitResultBO expectedResult = new LeLendSubmitResultBO();
        expectedResult.setGuaranteeOrderNo(TEST_LEND_SERIAL);

        when(lendDelegator.submitLend(submitBO)).thenReturn(expectedResult);

        // When
        LeLendSubmitResultBO result = lendEngineService.submitLend(submitBO);

        // Then
        assertNotNull("提交结果不应为null", result);
        assertEquals("借款流水号应匹配", TEST_LEND_SERIAL, result.getGuaranteeOrderNo());
        verify(lendDelegator, times(1)).submitLend(submitBO);
    }

    // ==================== confirmLend 测试 ====================

    /**
     * 测试: 借款申请确认成功
     */
    @Test
    public void testConfirmLend_Success() {
        // Given
        LeLendConfirmBO confirmBO = new LeLendConfirmBO();
        confirmBO.setBizSerial(TEST_LEND_SERIAL);

        LeLendConfirmResultBO expectedResult = new LeLendConfirmResultBO();
        expectedResult.setRespCode(200);

        when(lendDelegator.confirmLend(confirmBO)).thenReturn(expectedResult);

        // When
        LeLendConfirmResultBO result = lendEngineService.confirmLend(confirmBO);

        // Then
        assertNotNull("确认结果不应为null", result);
        assertTrue("确认应成功", result.isSuccess());
        verify(lendDelegator, times(1)).confirmLend(confirmBO);
    }

    // ==================== lendResult 测试 ====================

    /**
     * 测试: 获取借款结果成功
     */
    @Test
    public void testLendResult_Success() {
        // Given
        LeLendResultBO expectedResult = new LeLendResultBO();
        expectedResult.setSubmitBizSerial(TEST_LEND_SERIAL);
        expectedResult.setLendStatus(LeLendStatus.LENDING.getLendStatus());

        when(lendDelegator.getLendResultV2(any(LeLendResultQueryBO.class)))
                .thenReturn(expectedResult);

        // When
        LeLendResultBO result = lendEngineService.lendResult(TEST_LEND_SERIAL);

        // Then
        assertNotNull("借款结果不应为null", result);
        assertEquals("借款流水号应匹配", TEST_LEND_SERIAL, result.getSubmitBizSerial());
        assertEquals("借款状态应为成功",
                LeLendStatus.LENDING.getLendStatus(), result.getLendStatus());
        verify(lendDelegator, times(1)).getLendResultV2(any(LeLendResultQueryBO.class));
    }

    // ==================== syncLendResult 测试 ====================

    /**
     * 测试: 同步借款结果成功 - respCode=200
     */
    @Test
    public void testSyncLendResult_Success_Code200() {
        // Given
        SyncLendResultBO syncBO = new SyncLendResultBO();
        syncBO.setLendSerial(TEST_LEND_SERIAL);
        syncBO.setLendStatus(LendStatus.SUCCESS);

        SyncLendResultBO resultBO = new SyncLendResultBO();
        resultBO.setLendSerial(TEST_LEND_SERIAL);
        resultBO.setRespCode(200);  // 成功响应码
        resultBO.setRespMsg("同步成功");

        when(lendDelegator.syncLendResult(syncBO)).thenReturn(resultBO);

        // When
        lendEngineService.syncLendResult(syncBO);

        // Then - 不抛出异常即为成功
        verify(lendDelegator, times(1)).syncLendResult(syncBO);
    }

    /**
     * 测试: 同步借款结果 - 订单已终态场景(respCode=2026) - 视为成功
     * 业务背景: BS-6479需求,中禾信渠道订单已终态时视为成功
     */
    @Test
    public void testSyncLendResult_OrderFinalState_TreatedAsSuccess() {
        // Given
        SyncLendResultBO syncBO = new SyncLendResultBO();
        syncBO.setLendSerial(TEST_LEND_SERIAL);

        SyncLendResultBO resultBO = new SyncLendResultBO();
        resultBO.setLendSerial(TEST_LEND_SERIAL);
        resultBO.setRespCode(2026);  // 订单已终态响应码
        resultBO.setRespMsg("订单已终态,无需重复处理");

        when(lendDelegator.syncLendResult(syncBO)).thenReturn(resultBO);

        // When
        lendEngineService.syncLendResult(syncBO);

        // Then - 不抛出异常,视为成功
        verify(lendDelegator, times(1)).syncLendResult(syncBO);
    }

    /**
     * 测试: 同步借款结果 - respCode=2026但消息不包含"订单已终态" - 应失败
     */
    @Test
    public void testSyncLendResult_Code2026WithoutFinalStateMsg_ShouldFail() {
        // Given
        SyncLendResultBO syncBO = new SyncLendResultBO();
        syncBO.setLendSerial(TEST_LEND_SERIAL);

        SyncLendResultBO resultBO = new SyncLendResultBO();
        resultBO.setLendSerial(TEST_LEND_SERIAL);
        resultBO.setRespCode(2026);
        resultBO.setRespMsg("其他错误消息");  // 不包含"订单已终态"

        when(lendDelegator.syncLendResult(syncBO)).thenReturn(resultBO);

        // When & Then
        try {
            lendEngineService.syncLendResult(syncBO);
            fail("应抛出ApiBizException异常");
        } catch (ApiBizException e) {
            assertEquals("异常消息应为respMsg", "其他错误消息", e.getMessage());
        }

        verify(lendDelegator, times(1)).syncLendResult(syncBO);
    }

    /**
     * 测试: 同步借款结果失败 - 其他错误码
     */
    @Test
    public void testSyncLendResult_Failure_OtherErrorCode() {
        // Given
        SyncLendResultBO syncBO = new SyncLendResultBO();
        syncBO.setLendSerial(TEST_LEND_SERIAL);

        SyncLendResultBO resultBO = new SyncLendResultBO();
        resultBO.setLendSerial(TEST_LEND_SERIAL);
        resultBO.setRespCode(500);  // 失败响应码
        resultBO.setRespMsg("同步失败,网络超时");

        when(lendDelegator.syncLendResult(syncBO)).thenReturn(resultBO);

        // When & Then
        try {
            lendEngineService.syncLendResult(syncBO);
            fail("应抛出ApiBizException异常");
        } catch (ApiBizException e) {
            assertEquals("异常消息应为respMsg", "同步失败,网络超时", e.getMessage());
        }

        verify(lendDelegator, times(1)).syncLendResult(syncBO);
    }

    /**
     * 测试: 同步借款结果返回null - 应失败
     */
    @Test
    public void testSyncLendResult_ReturnsNull_ShouldFail() {
        // Given
        SyncLendResultBO syncBO = new SyncLendResultBO();
        syncBO.setLendSerial(TEST_LEND_SERIAL);

        when(lendDelegator.syncLendResult(syncBO)).thenReturn(null);

        // When & Then
        try {
            lendEngineService.syncLendResult(syncBO);
            fail("应抛出ApiBizException异常");
        } catch (ApiBizException e) {
            assertEquals("异常码应为CALL_EXTERNAL_ERROR",
                    ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), e.getErrorCode());
        }

        verify(lendDelegator, times(1)).syncLendResult(syncBO);
    }

    /**
     * 测试: 同步借款结果 - respMsg为null时的订单已终态场景
     */
    @Test
    public void testSyncLendResult_Code2026WithNullMsg_ShouldFail() {
        // Given
        SyncLendResultBO syncBO = new SyncLendResultBO();
        syncBO.setLendSerial(TEST_LEND_SERIAL);

        SyncLendResultBO resultBO = new SyncLendResultBO();
        resultBO.setLendSerial(TEST_LEND_SERIAL);
        resultBO.setRespCode(2026);
        resultBO.setRespMsg(null);  // 消息为null

        when(lendDelegator.syncLendResult(syncBO)).thenReturn(resultBO);

        // When & Then
        try {
            lendEngineService.syncLendResult(syncBO);
            fail("应抛出ApiBizException异常");
        } catch (ApiBizException e) {
            // null消息会导致异常
            assertNotNull("应抛出异常", e);
        }

        verify(lendDelegator, times(1)).syncLendResult(syncBO);
    }

    /**
     * 测试: 验证queryLendingOrder构建的查询参数正确性
     */
    @Test
    public void testQueryLendingOrder_VerifyQueryParameters() {
        // Given
        when(lendDelegator.orderInfoQuery(any(LeQueryOrderInfoBO.class))).thenReturn(null);

        // When
        lendEngineService.queryLendingOrder(TEST_UID, TEST_CHANNEL);

        // Then - 验证调用参数
        verify(lendDelegator, times(1)).orderInfoQuery(argThat(queryBO ->
                TEST_UID.equals(queryBO.getUid()) &&
                queryBO.getLendStatues() != null &&
                queryBO.getLendStatues().contains(LeLendStatus.LENDING.getLendStatus()) &&
                queryBO.getAccountTypes() != null &&
                queryBO.getAccountTypes().contains(ApiBusinessTypeEnum.API_ASSET.name()) &&
                queryBO.getAccountTypes().contains(ApiBusinessTypeEnum.API_LIGHT.name())
        ));
    }

    /**
     * 测试: 验证lendResult构建的查询参数正确性
     */
    @Test
    public void testLendResult_VerifyQueryParameters() {
        // Given
        LeLendResultBO resultBO = new LeLendResultBO();
        resultBO.setSubmitBizSerial(TEST_LEND_SERIAL);
        when(lendDelegator.getLendResultV2(any(LeLendResultQueryBO.class))).thenReturn(resultBO);

        // When
        lendEngineService.lendResult(TEST_LEND_SERIAL);

        // Then - 验证调用参数
        verify(lendDelegator, times(1)).getLendResultV2(argThat(queryBO ->
                TEST_LEND_SERIAL.equals(queryBO.getBizSerial()) &&
                TEST_LEND_SERIAL.equals(queryBO.getSubmitBizSerial())
        ));
    }
}