package cn.caijiajia.repayengine.service.impl.event.handler;

import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.domain.bill.rebate.RebateBill;
import cn.caijiajia.repayengine.domain.bo.rebate.req.QueryRebateBillResultReq;
import cn.caijiajia.repayengine.domain.bo.rebate.resp.RebateInvokerResponse;
import cn.caijiajia.repayengine.service.bill.IRebateBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.rebate.IRebateService;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * RepayRebateHandler 单元测试
 * 重点测试 syncTransResultService 方法中通知 loan 失败的重试逻辑
 *
 * @author claude
 * @date 2026-03-05
 */
@RunWith(MockitoJUnitRunner.class)
public class RepayRebateHandlerTest {

    @InjectMocks
    private RepayRebateHandler handler;

    @Mock
    private IRebateService rebateService;

    @Mock
    private IRebateBillService rebateBillService;

    @Mock
    private LoanCoreQueryService loanCoreQueryService;

    @Mock
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Mock
    private Configs configs;

    private Event mockEvent;
    private List<String> mockStagePlanList;
    private List<RebateBill> mockRebateBillList;

    @Before
    public void setUp() {
        // 构造测试数据
        Map<String, String> eventData = Maps.newHashMap();
        eventData.put("uid", "123456");
        eventData.put("payNo", "PAY202603050001");
        eventData.put("payType", "ONLINE");
        eventData.put("eventRebateStatus", RebateStatus.REBATING.name());

        mockEvent = new Event();
        mockEvent.setEventNo("EVENT202603050001");
        mockEvent.setEventData(eventData);

        mockStagePlanList = Arrays.asList("SP001", "SP002");

        RebateBill bill1 = new RebateBill();
        bill1.setStagePlanNo("SP001");
        bill1.setUid("123456");
        RebateBill bill2 = new RebateBill();
        bill2.setStagePlanNo("SP002");
        bill2.setUid("123456");
        mockRebateBillList = Arrays.asList(bill1, bill2);
    }

    /**
     * 场景1：查询返回 REBATE_SUCCESS，通知 loan 成功
     * 预期：应该更新为终态
     */
    @Test
    public void testSyncTransResultService_Success_NotifyLoanSuccess() throws Exception {
        // 准备数据
        RebateInvokerResponse response = RebateInvokerResponse.builder()
                .rebateStatus(RebateStatus.REBATE_SUCCESS)
                .build();

        // Mock 行为
        when(rebateService.queryRebateStatus(any(QueryRebateBillResultReq.class))).thenReturn(response);
        doNothing().when(rebateService).notifyRebateInfo2Loan(any(), any());
        doNothing().when(rebateService).updateRebateBillByInvokerResponse(any(), any(), any());

        // 调用私有方法
        ReflectionTestUtils.invokeMethod(handler, "syncTransResultService",
                mockStagePlanList, mockRebateBillList, mockEvent);

        // 验证
        verify(rebateService, times(1)).queryRebateStatus(any(QueryRebateBillResultReq.class));
        verify(rebateService, times(1)).notifyRebateInfo2Loan(mockRebateBillList, RefundIncomeReq.RequestEnum.REFUNDED_REBATE);
        verify(rebateService, times(1)).updateRebateBillByInvokerResponse(mockStagePlanList, response, mockEvent);
    }

    /**
     * 场景2：查询返回 REBATE_SUCCESS，通知 loan 失败
     * 预期：不应该更新状态，直接返回（保持 REBATING 状态以便重试）
     */
    @Test
    public void testSyncTransResultService_Success_NotifyLoanFailed() throws Exception {
        // 准备数据
        RebateInvokerResponse response = RebateInvokerResponse.builder()
                .rebateStatus(RebateStatus.REBATE_SUCCESS)
                .build();

        // Mock 行为：通知 loan 失败
        when(rebateService.queryRebateStatus(any(QueryRebateBillResultReq.class))).thenReturn(response);
        doThrow(new RuntimeException("通知loan失败")).when(rebateService).notifyRebateInfo2Loan(any(), any());

        // 调用私有方法
        ReflectionTestUtils.invokeMethod(handler, "syncTransResultService",
                mockStagePlanList, mockRebateBillList, mockEvent);

        // 验证
        verify(rebateService, times(1)).queryRebateStatus(any(QueryRebateBillResultReq.class));
        verify(rebateService, times(1)).notifyRebateInfo2Loan(mockRebateBillList, RefundIncomeReq.RequestEnum.REFUNDED_REBATE);
        // 关键验证：不应该更新状态为终态
        verify(rebateService, never()).updateRebateBillByInvokerResponse(any(), any(), any());
    }

    /**
     * 场景3：查询返回 REBATE_FAILED
     * 预期：应该直接更新为终态（不需要通知 loan）
     */
    @Test
    public void testSyncTransResultService_Failed() throws Exception {
        // 准备数据
        RebateInvokerResponse response = RebateInvokerResponse.builder()
                .rebateStatus(RebateStatus.REBATE_FAILED)
                .build();

        // Mock 行为
        when(rebateService.queryRebateStatus(any(QueryRebateBillResultReq.class))).thenReturn(response);
        doNothing().when(rebateService).updateRebateBillByInvokerResponse(any(), any(), any());

        // 调用私有方法
        ReflectionTestUtils.invokeMethod(handler, "syncTransResultService",
                mockStagePlanList, mockRebateBillList, mockEvent);

        // 验证
        verify(rebateService, times(1)).queryRebateStatus(any(QueryRebateBillResultReq.class));
        // 不应该通知 loan
        verify(rebateService, never()).notifyRebateInfo2Loan(any(), any());
        // 应该更新为终态
        verify(rebateService, times(1)).updateRebateBillByInvokerResponse(mockStagePlanList, response, mockEvent);
    }

    /**
     * 场景4：查询返回 ABORTED
     * 预期：应该直接更新为终态（不需要通知 loan）
     */
    @Test
    public void testSyncTransResultService_Aborted() throws Exception {
        // 准备数据
        RebateInvokerResponse response = RebateInvokerResponse.builder()
                .rebateStatus(RebateStatus.ABORTED)
                .build();

        // Mock 行为
        when(rebateService.queryRebateStatus(any(QueryRebateBillResultReq.class))).thenReturn(response);
        doNothing().when(rebateService).updateRebateBillByInvokerResponse(any(), any(), any());

        // 调用私有方法
        ReflectionTestUtils.invokeMethod(handler, "syncTransResultService",
                mockStagePlanList, mockRebateBillList, mockEvent);

        // 验证
        verify(rebateService, times(1)).queryRebateStatus(any(QueryRebateBillResultReq.class));
        // 不应该通知 loan
        verify(rebateService, never()).notifyRebateInfo2Loan(any(), any());
        // 应该更新为终态
        verify(rebateService, times(1)).updateRebateBillByInvokerResponse(mockStagePlanList, response, mockEvent);
    }

    /**
     * 场景5：查询返回 null
     * 预期：应该手动置为失败
     */
    @Test
    public void testSyncTransResultService_QueryReturnNull() throws Exception {
        // Mock 行为：查询返回 null
        when(rebateService.queryRebateStatus(any(QueryRebateBillResultReq.class))).thenReturn(null);
        doNothing().when(rebateService).updateRebateBillStatusWithDesc(any(), any(), any(), any());

        // 调用私有方法
        ReflectionTestUtils.invokeMethod(handler, "syncTransResultService",
                mockStagePlanList, mockRebateBillList, mockEvent);

        // 验证
        verify(rebateService, times(1)).queryRebateStatus(any(QueryRebateBillResultReq.class));
        // 不应该通知 loan
        verify(rebateService, never()).notifyRebateInfo2Loan(any(), any());
        // 应该手动置为失败
        ArgumentCaptor<String> descCaptor = ArgumentCaptor.forClass(String.class);
        verify(rebateService, times(1)).updateRebateBillStatusWithDesc(
                eq(mockStagePlanList),
                eq(mockEvent),
                eq(RebateStatus.REBATE_FAILED),
                descCaptor.capture()
        );
        assertEquals("查询返回为空，手动置为失败", descCaptor.getValue());
    }

    /**
     * 场景6：查询返回非终态（REBATING）
     * 预期：不做任何更新操作
     */
    @Test
    public void testSyncTransResultService_QueryReturnNonFinished() throws Exception {
        // 准备数据
        RebateInvokerResponse response = RebateInvokerResponse.builder()
                .rebateStatus(RebateStatus.REBATING)
                .build();

        // Mock 行为
        when(rebateService.queryRebateStatus(any(QueryRebateBillResultReq.class))).thenReturn(response);

        // 调用私有方法
        ReflectionTestUtils.invokeMethod(handler, "syncTransResultService",
                mockStagePlanList, mockRebateBillList, mockEvent);

        // 验证：不应该有任何更新操作
        verify(rebateService, times(1)).queryRebateStatus(any(QueryRebateBillResultReq.class));
        verify(rebateService, never()).notifyRebateInfo2Loan(any(), any());
        verify(rebateService, never()).updateRebateBillByInvokerResponse(any(), any(), any());
        verify(rebateService, never()).updateRebateBillStatusWithDesc(any(), any(), any(), any());
    }

    /**
     * 场景7：查询本身抛出异常
     * 预期：异常应该向上抛出（由 Job 层处理）
     */
    @Test(expected = RuntimeException.class)
    public void testSyncTransResultService_QueryException() throws Exception {
        // Mock 行为：查询抛出异常
        when(rebateService.queryRebateStatus(any(QueryRebateBillResultReq.class)))
                .thenThrow(new RuntimeException("查询服务异常"));

        // 调用私有方法，应该抛出异常
        ReflectionTestUtils.invokeMethod(handler, "syncTransResultService",
                mockStagePlanList, mockRebateBillList, mockEvent);
    }

    /**
     * 场景8：测试 QueryRebateBillResultReq 构造正确性
     */
    @Test
    public void testSyncTransResultService_QueryRequestConstruction() throws Exception {
        // 准备数据
        RebateInvokerResponse response = RebateInvokerResponse.builder()
                .rebateStatus(RebateStatus.REBATING)
                .build();

        ArgumentCaptor<QueryRebateBillResultReq> requestCaptor = ArgumentCaptor.forClass(QueryRebateBillResultReq.class);
        when(rebateService.queryRebateStatus(requestCaptor.capture())).thenReturn(response);

        // 调用私有方法
        ReflectionTestUtils.invokeMethod(handler, "syncTransResultService",
                mockStagePlanList, mockRebateBillList, mockEvent);

        // 验证请求构造正确
        QueryRebateBillResultReq capturedRequest = requestCaptor.getValue();
        assertNotNull(capturedRequest);
        assertEquals("EVENT202603050001", capturedRequest.getIncomeSerialNo());
        assertEquals("PAY202603050001", capturedRequest.getPayNo());
        assertEquals("ONLINE", capturedRequest.getPayType());
        assertEquals("123456", capturedRequest.getUid());
    }
}
