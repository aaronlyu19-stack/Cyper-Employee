package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 测试RepayApplyBizFlowPN170136ServiceImpl
 * 该节点用于模拟客账入账，将扣款成功的扣款单状态更新为入账成功
 * @author: wqw
 * @date: 2025/12/19
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplyBizFlowPN170136ServiceImplTest {

    @InjectMocks
    private RepayApplyBizFlowPN170136ServiceImpl bizFlowService;

    @Mock
    private DeductBillService deductBillService;

    @Test
    public void testProcess_Success() {
        // Setup
        RepayApply repayApply = RepayApply.builder()
                .repayApplyNo("APPLY_123")
                .uid("test_uid")
                .build();

        // 构造扣款单列表，包含扣款成功的单据
        DeductBill deductBill1 = DeductBill.builder()
                .deductBillNo("DEDUCT_001")
                .deductStatus(DeductStatus.DEDUCT_SUCCESS)  // 扣款成功
                .build();

        DeductBill deductBill2 = DeductBill.builder()
                .deductBillNo("DEDUCT_002")
                .deductStatus(DeductStatus.DEDUCTING)  // 扣款处理中，不应被更新
                .build();

        DeductBill deductBill3 = DeductBill.builder()
                .deductBillNo("DEDUCT_003")
                .deductStatus(DeductStatus.DEDUCT_SUCCESS)  // 扣款成功
                .build();

        List<DeductBill> deductBillList = Arrays.asList(deductBill1, deductBill2, deductBill3);

        RepayFlowContext repayContext = RepayFlowContext.builder()
                .repayApply(repayApply)
                .build();

        // Mock服务调用
        Mockito.when(deductBillService.getByRepayApplyNo("APPLY_123"))
                .thenReturn(deductBillList);
        Mockito.doNothing().when(deductBillService)
                .batchUpdateRecordStatus(Mockito.anyList(), Mockito.eq(DeductStatus.RECORD_SUCCESS));

        // Run the test
        ProcessResult result = bizFlowService.process(repayContext);

        // Verify the results
        Assert.assertNotNull(result);

        // 验证只有扣款成功的单据被批量更新
        Mockito.verify(deductBillService, Mockito.times(1))
                .batchUpdateRecordStatus(
                        Mockito.argThat(list -> list != null && list.size() == 2),  // 应该只有2条扣款成功的记录
                        Mockito.eq(DeductStatus.RECORD_SUCCESS)
                );
    }

    @Test
    public void testProcess_NoFinishedDeductBills() {
        // 测试没有扣款完成的单据
        RepayApply repayApply = RepayApply.builder()
                .repayApplyNo("APPLY_123")
                .build();

        // 所有扣款单都是处理中状态
        DeductBill deductBill1 = DeductBill.builder()
                .deductBillNo("DEDUCT_001")
                .deductStatus(DeductStatus.DEDUCTING)
                .build();

        DeductBill deductBill2 = DeductBill.builder()
                .deductBillNo("DEDUCT_002")
                .deductStatus(DeductStatus.INIT)
                .build();

        List<DeductBill> deductBillList = Arrays.asList(deductBill1, deductBill2);

        RepayFlowContext repayContext = RepayFlowContext.builder()
                .repayApply(repayApply)
                .build();

        Mockito.when(deductBillService.getByRepayApplyNo("APPLY_123"))
                .thenReturn(deductBillList);

        // Run the test
        ProcessResult result = bizFlowService.process(repayContext);

        // Verify the results
        Assert.assertNotNull(result);

        // 验证不应该调用批量更新
        Mockito.verify(deductBillService, Mockito.never())
                .batchUpdateRecordStatus(Mockito.anyList(), Mockito.any());
    }

    @Test
    public void testProcess_EmptyDeductBillList() {
        // 测试空扣款单列表
        RepayApply repayApply = RepayApply.builder()
                .repayApplyNo("APPLY_123")
                .build();

        RepayFlowContext repayContext = RepayFlowContext.builder()
                .repayApply(repayApply)
                .build();

        Mockito.when(deductBillService.getByRepayApplyNo("APPLY_123"))
                .thenReturn(Collections.emptyList());

        // Run the test
        ProcessResult result = bizFlowService.process(repayContext);

        // Verify the results
        Assert.assertNotNull(result);

        // 验证不应该调用批量更新
        Mockito.verify(deductBillService, Mockito.never())
                .batchUpdateRecordStatus(Mockito.anyList(), Mockito.any());
    }

    @Test
    public void testGetName() {
        // 测试节点名称
        String name = bizFlowService.getName();
        Assert.assertEquals("PN170136", name);
    }
}