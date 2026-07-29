package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.domain.AccountAdjustHandleInfo;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.accountingoperation.repository.adjust.AccountAdjustHandleInfoRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class AccountAdjustProxyTest{

    @Mock
    private AccountAdjustWorkOrderRepository workOrderRepository;

    @Mock
    private AccountAdjustHandleInfoRepository handleInfoRepository;

    @InjectMocks
    private AccountAdjustProxy accountAdjustProxy;

    @Test
    public void testUpdateRecordByWorkOrderNo() {
        // 准备测试数据
        String workOrderNo = "WO123456";
        WorkOrderStatusEnum status = WorkOrderStatusEnum.APPROVING;
        String taskNo = null;

        // 执行测试方法
        accountAdjustProxy.updateRecordByWorkOrderNo(workOrderNo, status, taskNo);

        // 验证仓库方法调用
        verify(workOrderRepository).updateRecordWithWorkerOrderNo(eq(workOrderNo), any(AccountAdjustWorkOrder.class));
        verify(handleInfoRepository).update(any(AccountAdjustHandleInfo.class), eq(workOrderNo));
    }

    @Test
    public void testUpdateRecordByWorkOrderNo_noStatus() {
        // 准备测试数据
        String workOrderNo = "WO123456";
        WorkOrderStatusEnum status = null;
        String taskNo = "TSK789";

        // 执行测试方法
        accountAdjustProxy.updateRecordByWorkOrderNo(workOrderNo, status, taskNo);

        // 验证仓库方法调用
        verify(workOrderRepository).updateRecordWithWorkerOrderNo(eq(workOrderNo), any(AccountAdjustWorkOrder.class));
        verify(handleInfoRepository).update(any(AccountAdjustHandleInfo.class), eq(workOrderNo));
    }
}
