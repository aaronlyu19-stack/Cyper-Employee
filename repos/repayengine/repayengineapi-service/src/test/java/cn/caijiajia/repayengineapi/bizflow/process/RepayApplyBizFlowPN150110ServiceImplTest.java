package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.service.repay.RepayDealService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.ActiveProfiles;

/**
 * 测试RepayApplyBizFlowPN150110ServiceImpl
 * 该节点用于启动异步流程
 * @author: wqw
 * @date: 2025/12/19
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplyBizFlowPN150110ServiceImplTest {

    @InjectMocks
    private RepayApplyBizFlowPN150110ServiceImpl bizFlowService;

    @Mock
    private RepayDealService repayDealService;

    @Mock
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    @Mock
    private ThreadPoolTaskExecutor repayApplyProcessExecutor;

    @Mock
    private RepayApplyService repayApplyService;

    @Test
    public void testProcess_Success() {
        // Setup
        RepayApply repayApply = RepayApply.builder()
                .repayApplyNo("APPLY_123")
                .uid("test_uid")
                .repayStatus(RepayStatus.INIT)
                .build();

        RepayFlowContext repayContext = RepayFlowContext.builder()
                .bizSerial("BIZ_SERIAL_001")
                .repayApply(repayApply)
                .build();

        // Mock线程池执行成功
        Mockito.doNothing().when(repayApplyProcessExecutor).execute(Mockito.any(Runnable.class));
        Mockito.doNothing().when(repayApplyService).updateStatus(Mockito.any(), Mockito.any(), Mockito.any());

        // Run the test
        ProcessResult result = bizFlowService.process(repayContext);

        // Verify the results
        Assert.assertNotNull(result);

        // 验证异步任务被提交
        Mockito.verify(repayApplyProcessExecutor, Mockito.times(1)).execute(Mockito.any(Runnable.class));
        // 验证状态更新
        Mockito.verify(repayApplyService, Mockito.times(1)).updateStatus(
                Mockito.eq("APPLY_123"),
                Mockito.eq(RepayStatus.PROCESSING),
                Mockito.any()
        );
    }

    @Test
    public void testProcess_ExecutorException() {
        // Setup
        RepayApply repayApply = RepayApply.builder()
                .repayApplyNo("APPLY_123")
                .uid("test_uid")
                .repayStatus(RepayStatus.INIT)
                .build();

        RepayFlowContext repayContext = RepayFlowContext.builder()
                .bizSerial("BIZ_SERIAL_001")
                .repayApply(repayApply)
                .build();

        // Mock线程池执行失败
        Mockito.doThrow(new RuntimeException("线程池异常")).when(repayApplyProcessExecutor).execute(Mockito.any(Runnable.class));

        // Run the test
        ProcessResult result = bizFlowService.process(repayContext);

        // Verify the results - 应该返回暂停状态
        Assert.assertNotNull(result);
    }

    @Test
    public void testGetName() {
        // 测试节点名称
        String name = bizFlowService.getName();
        Assert.assertEquals("PN150110", name);
    }
}