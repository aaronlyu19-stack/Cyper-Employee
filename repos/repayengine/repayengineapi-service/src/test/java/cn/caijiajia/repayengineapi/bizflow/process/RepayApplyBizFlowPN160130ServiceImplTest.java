package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepaymentBill;
import cn.caijiajia.repayengineapi.service.split.DeductBillSplitService;
import com.google.common.collect.Lists;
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
 * 测试RepayApplyBizFlowPN160130ServiceImpl
 * 该节点用于拆扣款单
 * @author: wqw
 * @date: 2025/12/19
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplyBizFlowPN160130ServiceImplTest {

    @InjectMocks
    private RepayApplyBizFlowPN160130ServiceImpl bizFlowService;

    @Mock
    private DeductBillSplitService deductBillSplitService;

    @Test
    public void testProcess_Success() {
        // Setup
        RepayApply repayApply = RepayApply.builder()
                .repayApplyNo("APPLY_123")
                .uid("test_uid")
                .build();

        // 原始扣款单列表
        DeductBill orgDeductBill = DeductBill.builder()
                .deductBillNo("DEDUCT_001")
                .payChannel(PayChannel.PAYMENT)
                .deductAmount(10000)
                .payType(PayType.DEBIT_CARD)
                .deductBillExtend(new DeductBillExtend())
                .build();

        List<DeductBill> orgDeductBillList = Arrays.asList(orgDeductBill);

        // 还款单列表
        RepaymentBill repaymentBill = RepaymentBill.builder()
                .repaymentBillNo("REPAY_BILL_001")
                .assetId("ASSET_001")
                .deductBillExtend(new DeductBillExtend())
                .build();

        List<RepaymentBill> repaymentBillList = Arrays.asList(repaymentBill);

        // 创建后的扣款单列表
        DeductBill createdDeductBill = DeductBill.builder()
                .deductBillNo("DEDUCT_001")
                .uid("test_uid")
                .repayApplyNo("APPLY_123")
                .repaymentBillNo("REPAY_BILL_001")
                .deductAmount(10000)
                .realDeductAmount(0)
                .deductStatus(DeductStatus.DEDUCT_SUCCESS)
                .deductBillType(DeductBillType.NORMAL)
                .build();

        List<DeductBill> createdDeductBillList = Arrays.asList(createdDeductBill);

        RepayFlowContext repayContext = RepayFlowContext.builder()
                .repayApply(repayApply)
                .deductBillList(orgDeductBillList)
                .repaymentBillList(repaymentBillList)
                .build();

        // Mock服务调用
        Mockito.when(deductBillSplitService.createDeductBill(repayApply, orgDeductBillList, repaymentBillList))
                .thenReturn(createdDeductBillList);

        // Run the test
        ProcessResult result = bizFlowService.process(repayContext);

        // Verify the results
        Assert.assertNotNull(result);

        // 验证context中的扣款单列表被更新
        Assert.assertNotNull(repayContext.getDeductBillList());
        Assert.assertEquals(1, repayContext.getDeductBillList().size());
        Assert.assertEquals("DEDUCT_001", repayContext.getDeductBillList().get(0).getDeductBillNo());

        // 验证服务被调用
        Mockito.verify(deductBillSplitService, Mockito.times(1))
                .createDeductBill(repayApply, orgDeductBillList, repaymentBillList);
    }

    @Test
    public void testProcess_EmptyDeductBillList() {
        // 测试空扣款单列表场景
        RepayApply repayApply = RepayApply.builder()
                .repayApplyNo("APPLY_123")
                .build();

        RepaymentBill repaymentBill = RepaymentBill.builder()
                .repaymentBillNo("REPAY_BILL_001")
                .deductBillExtend(new DeductBillExtend())
                .build();

        RepayFlowContext repayContext = RepayFlowContext.builder()
                .repayApply(repayApply)
                .deductBillList(Collections.emptyList())
                .repaymentBillList(Arrays.asList(repaymentBill))
                .build();

        // Mock服务返回空列表
        Mockito.when(deductBillSplitService.createDeductBill(
                Mockito.any(), Mockito.anyList(), Mockito.anyList()))
                .thenReturn(Collections.emptyList());

        // Run the test
        ProcessResult result = bizFlowService.process(repayContext);

        // Verify the results
        Assert.assertNotNull(result);
        Assert.assertTrue(repayContext.getDeductBillList().isEmpty());
    }

    @Test
    public void testGetName() {
        // 测试节点名称
        String name = bizFlowService.getName();
        Assert.assertEquals("PN160130", name);
    }
}