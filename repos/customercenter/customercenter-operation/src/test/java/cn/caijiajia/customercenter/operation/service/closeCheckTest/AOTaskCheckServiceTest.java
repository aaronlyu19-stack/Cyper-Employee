package cn.caijiajia.customercenter.operation.service.closeCheckTest;

import cn.caijiajia.accountingoperation.common.req.WorkOrderQueryReq;
import cn.caijiajia.accountingoperation.common.resp.WorkOrderQueryResp;
import cn.caijiajia.accountingoperation.feignclient.WorkOrderManageFeignClient;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.AOTaskCheckService;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 功能描述：运营工单注销校验单元测试
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
class AOTaskCheckServiceTest {

    @InjectMocks
    private AOTaskCheckService aoTaskCheckService;

    @Mock
    private WorkOrderManageFeignClient workerOrderManageFeignClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckClose_NoUnfinishedWorkOrder() {
        // Given
        String uid = "testUid";
        WorkOrderQueryReq workOrderQueryReq = WorkOrderQueryReq.builder()
                .uid(uid)
                .build();
        
        WorkOrderQueryResp workOrderQueryResp = new WorkOrderQueryResp();
        workOrderQueryResp.setWorkOrderDetailVoList(null); // 没有未完成工单

        when(workerOrderManageFeignClient.queryUnfinishWorkOrder(any(WorkOrderQueryReq.class))).thenReturn(workOrderQueryResp);

        // When
        SystemCheckResult result = aoTaskCheckService.checkClose(uid);

        // Then
        assertTrue(result.isPassed());
        assertEquals(InternalCheckSystemEnum.AO_TASK, result.getSystemType());
        assertNull(result.getDetail());
        assertNull(result.getError());
        verify(workerOrderManageFeignClient, times(1)).queryUnfinishWorkOrder(any(WorkOrderQueryReq.class));
    }

    @Test
    void testCheckClose_HasUnfinishedWorkOrder() {
        // Given
        String uid = "testUid";
        WorkOrderQueryReq workOrderQueryReq = WorkOrderQueryReq.builder()
                .uid(uid)
                .build();

        WorkOrderQueryResp.WorkOrderDetailVo workOrder1 = new WorkOrderQueryResp.WorkOrderDetailVo();
        workOrder1.setWorkOrderNo("WO001");
        workOrder1.setWorkOrderType("补偿退款");

        WorkOrderQueryResp.WorkOrderDetailVo workOrder2 = new WorkOrderQueryResp.WorkOrderDetailVo();
        workOrder2.setWorkOrderNo("WO002");
        workOrder2.setWorkOrderType("还款冲销");

        List<WorkOrderQueryResp.WorkOrderDetailVo> workOrderList = Arrays.asList(workOrder1, workOrder2);

        WorkOrderQueryResp workOrderQueryResp = new WorkOrderQueryResp();
        workOrderQueryResp.setWorkOrderDetailVoList(workOrderList);

        when(workerOrderManageFeignClient.queryUnfinishWorkOrder(any(WorkOrderQueryReq.class))).thenReturn(workOrderQueryResp);

        // When
        SystemCheckResult result = aoTaskCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNotNull(result.getDetail());
        assertNull(result.getError());
        assertEquals(InternalCheckSystemEnum.AO_TASK, result.getSystemType());

        // 验证详情内容
        CloseCheckDetail detail = result.getDetail();
        assertNotNull(detail.getWorkerOrders());
        assertEquals(2, detail.getWorkerOrders().size());
        assertEquals("WO001", detail.getWorkerOrders().get(0).getWorkOrderNo());
        assertEquals("补偿退款", detail.getWorkerOrders().get(0).getWorkOrderType());
        assertEquals("WO002", detail.getWorkerOrders().get(1).getWorkOrderNo());
        assertEquals("还款冲销", detail.getWorkerOrders().get(1).getWorkOrderType());

        verify(workerOrderManageFeignClient, times(1)).queryUnfinishWorkOrder(any(WorkOrderQueryReq.class));
    }

    @Test
    void testCheckClose_EmptyWorkOrderList() {
        // Given
        String uid = "testUid";
        WorkOrderQueryReq workOrderQueryReq = WorkOrderQueryReq.builder()
                .uid(uid)
                .build();

        WorkOrderQueryResp workOrderQueryResp = new WorkOrderQueryResp();
        workOrderQueryResp.setWorkOrderDetailVoList(Arrays.asList()); // 空列表

        when(workerOrderManageFeignClient.queryUnfinishWorkOrder(any(WorkOrderQueryReq.class))).thenReturn(workOrderQueryResp);

        // When
        SystemCheckResult result = aoTaskCheckService.checkClose(uid);

        // Then
        assertTrue(result.isPassed());
        assertEquals(InternalCheckSystemEnum.AO_TASK, result.getSystemType());
        assertNull(result.getDetail());
        assertNull(result.getError());
        verify(workerOrderManageFeignClient, times(1)).queryUnfinishWorkOrder(any(WorkOrderQueryReq.class));
    }

    @Test
    void testCheckClose_Exception() {
        // Given
        String uid = "testUid";
        WorkOrderQueryReq workOrderQueryReq = WorkOrderQueryReq.builder()
                .uid(uid)
                .build();

        when(workerOrderManageFeignClient.queryUnfinishWorkOrder(any(WorkOrderQueryReq.class)))
                .thenThrow(new RuntimeException("Feign Exception"));

        // When
        SystemCheckResult result = aoTaskCheckService.checkClose(uid);

        // Then
        assertFalse(result.isPassed());
        assertNull(result.getDetail());
        assertNotNull(result.getError());
        assertEquals(InternalCheckSystemEnum.AO_TASK, result.getSystemType());
        verify(workerOrderManageFeignClient, times(1)).queryUnfinishWorkOrder(any(WorkOrderQueryReq.class));
    }

    @Test
    void testGetSystemType() {
        // When
        InternalCheckSystemEnum systemType = aoTaskCheckService.getSystemType();

        // Then
        assertEquals(InternalCheckSystemEnum.AO_TASK, systemType);
    }
}
