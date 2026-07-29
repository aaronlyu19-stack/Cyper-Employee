package cn.caijiajia.accountingoperation.service.workorder;


import cn.caijiajia.accountingoperation.common.constants.RecreateOrderSnapshotStatus;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.WorkOrderQueryReq;
import cn.caijiajia.accountingoperation.common.resp.WorkOrderQueryResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.PayTradeHandleStatus;
import cn.caijiajia.accountingoperation.repository.RefundRepository;
import cn.caijiajia.accountingoperation.service.recreate.RecreateMapperProxy;
import cn.caijiajia.accountingoperation.service.repayreverse.WorkOrderRepayReverseRepository;
import cn.caijiajia.loan.feignclient.service.StageOrderInfoService;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class WorkOrderManageServiceTest {

    @Mock
    private Configs configs;

    @Mock
    private RefundRepository refundRepository;
    @Mock
    private WorkOrderRepayReverseRepository workOrderRepayReverseRepository;
    @Mock
    private RecreateMapperProxy recreateMapperProxy;

    @Mock
    private LoanCoreFeignClient loanCoreFeignClient;
    @Mock
    private StageOrderInfoService stageOrderInfoService;
    @InjectMocks
    private WorkOrderManageService workOrderManageService;

    @Test
    public void testQueryUnfinishWorkOrder() {
        // 准备测试数据
        String uid = "TEST123456";
        WorkOrderQueryReq req = new WorkOrderQueryReq();
        req.setUid(uid);
        Date afterDate = new Date();

        // 模拟配置和依赖方法
        when(configs.getQueryBeforeDay()).thenReturn(7);
        when(refundRepository.queryRefundPaymentByStatusAndUpdateAt(Lists.newArrayList(PayTradeHandleStatus.SUCCESS), afterDate)).thenReturn(null);
        when(recreateMapperProxy.queryReOrderByStatusAndUpdateAt(Lists.newArrayList(RecreateOrderSnapshotStatus.SUCCESS), afterDate)).thenReturn(Lists.newArrayList());
        when(workOrderRepayReverseRepository.queryReverseByStatusAndUpdateAt(Lists.newArrayList(WorkOrderStatusEnum.SUCCESS), afterDate,"anyString")).thenReturn(Lists.newArrayList());

        // 执行测试方法
        WorkOrderQueryResp result = workOrderManageService.queryUnfinishWorkOrder(req);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertTrue(CollectionUtils.isEmpty(result.getWorkOrderDetailVoList()));
        assertEquals(0, result.getWorkOrderDetailVoList().size());
    }

    @Test
    public void testQueryUnfinishWorkOrder_EmptyResult() {
        // 准备测试数据
        WorkOrderQueryReq req = new WorkOrderQueryReq();
        req.setUid("EMPTY123");
        Date afterDate = new Date();

        // 模拟所有查询返回空列表
        when(configs.getQueryBeforeDay()).thenReturn(7);
        when(refundRepository.queryRefundPaymentByStatusAndUpdateAt(Lists.newArrayList(PayTradeHandleStatus.SUCCESS), afterDate)).thenReturn(null);
        when(recreateMapperProxy.queryReOrderByStatusAndUpdateAt(Lists.newArrayList(RecreateOrderSnapshotStatus.SUCCESS), afterDate)).thenReturn(Lists.newArrayList());
        when(workOrderRepayReverseRepository.queryReverseByStatusAndUpdateAt(Lists.newArrayList(WorkOrderStatusEnum.SUCCESS), afterDate,"anyString()")).thenReturn(Lists.newArrayList());

        // 执行测试方法
        WorkOrderQueryResp result = workOrderManageService.queryUnfinishWorkOrder(req);

        // 验证结果
        assertNotNull(result);
        assertTrue(CollectionUtils.isEmpty(result.getWorkOrderDetailVoList()));
    }

    @Test
    public void testQueryUnfinishWorkOrder_WithData() {
        // 准备测试数据
        WorkOrderQueryReq req = new WorkOrderQueryReq();
        req.setUid("TEST123");
        Date afterDate = new Date();
        // 模拟查询返回数据
        when(configs.getQueryBeforeDay()).thenReturn(1);
        when(refundRepository.queryRefundPaymentByStatusAndUpdateAt(Lists.newArrayList(PayTradeHandleStatus.SUCCESS), afterDate)).thenReturn(Lists.newArrayList());
        when(recreateMapperProxy.queryReOrderByStatusAndUpdateAt(Lists.newArrayList(RecreateOrderSnapshotStatus.SUCCESS), afterDate)).thenReturn(Lists.newArrayList());
        when(workOrderRepayReverseRepository.queryReverseByStatusAndUpdateAt(Lists.newArrayList(WorkOrderStatusEnum.SUCCESS), afterDate,"anyString()")).thenReturn(Lists.newArrayList());
        // 执行测试方法
        WorkOrderQueryResp result = workOrderManageService.queryUnfinishWorkOrder(req);
        // 验证结果
        assertNotNull(result);
        assertTrue(CollectionUtils.isNotEmpty(result.getWorkOrderDetailVoList()));
        // 验证返回的工单数量是否符合预期
        assertEquals(3, result.getWorkOrderDetailVoList().size());

    }

}