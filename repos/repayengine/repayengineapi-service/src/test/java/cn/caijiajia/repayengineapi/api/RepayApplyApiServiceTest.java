package cn.caijiajia.repayengineapi.api;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.repayengine.common.api.req.RepaySubmitReq;
import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.api.resp.RepayResultResp;
import cn.caijiajia.repayengine.common.api.resp.RepaySubmitResp;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayApplyPayItem;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.mockito.Mockito.when;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/14 19:02
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplyApiServiceTest {

    @InjectMocks
    private RepayApplyApiService repayApplyApiService;
    @Mock
    private RepayApplyService repayApplyService;
    @Mock
    private PlanBizSystemTriggerService planBizSystemTriggerService;
    @Mock
    private DeductBillService deductBillService;


    @Test
    public void repayApplySubmit (){
        //被幂等场景
        Mockito.when(repayApplyService.getByBizSerial(Mockito.any(),Mockito.any())).thenReturn(RepayApply.builder().build());
        repayApplyApiService.repayApplySubmit(RepaySubmitReq.builder().build());

        //正常场景
        Mockito.when(repayApplyService.getByBizSerial(Mockito.any(),Mockito.any())).thenReturn(null);
        Mockito.when(planBizSystemTriggerService.dealSystemPlanV2(Mockito.any(),Mockito.any())).thenReturn(BizSystemBo.builder()
                .bizflowResp(BizflowResp.builder().result(BizFlowStatus.SUCCESS).build()).build());
        repayApplyApiService.repayApplySubmit(RepaySubmitReq.builder()
                .stagePlanItemList(Lists.newArrayList())
                .payItemList(Lists.newArrayList())
                .build());

    }

    @Test
    public void applyResult (){
        //不存在场景
        Mockito.when(repayApplyService.getByBizSerial(Mockito.any(),Mockito.any())).thenReturn(null);
        repayApplyApiService.applyResult("RepaySubmitReq.builder().build()");

        //正常场景
        Mockito.when(repayApplyService.getByBizSerial(Mockito.any(),Mockito.any())).thenReturn(RepayApply.builder().repayStatus(RepayStatus.FAILURE).repayApplyNo("ssdfs").build());
        repayApplyApiService.applyResult("RepaySubmitReq.builder().build()");

    }

    @Test
    public void applyResult_1 (){
        // 不存在场景
        Mockito.when(repayApplyService.getByBizSerial(Mockito.any(),Mockito.any())).thenReturn(null);
        RepayResultResp notFoundResult = repayApplyApiService.applyResult("invalid_bizSerial");
        Assert.assertTrue(notFoundResult.getMessage().contains("流水号不存在"));

        // 正常场景 - 验证字段映射
        RepayApply mockRepayApply = RepayApply.builder()
                .bizSerial("TEST_BIZ_SERIAL")
                .uid("USER123")
                .repayApplyNo("APPLY123456")
                .repayAmount(1000)
                .repaySuccessAmount(1000)
                .repayFailureAmount(0)
                .repayStatus(RepayStatus.SUCCESS)
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();
        Mockito.when(repayApplyService.getByBizSerial(Mockito.any(),Mockito.any())).thenReturn(mockRepayApply);

        // 模拟扣款账单数据
        List<DeductBill> mockDeductBills = Arrays.asList(
                DeductBill.builder()
                        .deductBillNo("BILL001")
                        .deductStatus(DeductStatus.DEDUCT_SUCCESS)
                        .build()
        );
        Mockito.when(deductBillService.getByRepayApplyNo("APPLY123456")).thenReturn(mockDeductBills);

        RepayResultResp result = repayApplyApiService.applyResult("TEST_BIZ_SERIAL");

        // 验证基本字段
        Assert.assertEquals("USER123", result.getUid());
        Assert.assertEquals("TEST_BIZ_SERIAL", result.getBizSerial());
        Assert.assertEquals("APPLY123456", result.getRepayApplyNo());
        Assert.assertEquals(RepayStatus.SUCCESS.name(), result.getRepayStatus());
        Assert.assertNotNull(result.getCreateAt());
        Assert.assertNotNull(result.getUpdateAt());

        // 验证扣款账单转换
        Assert.assertEquals(1, result.getDeductBillList().size());
        Assert.assertEquals("BILL001", result.getDeductBillList().get(0).getDeductBillNo());
    }

    @Test
    public void testSynApplySubmit() {
        // Setup
        final SynRepaySubmitReq req = new SynRepaySubmitReq("bizSerial", "uid", 0, Arrays.asList(new SynRepaySubmitReq.StagePlanItem("stageOrderNo", "productCd", 0, 0, 0, 0, 0, 0)), RepayWay.AUTO_DEDUCT, "requestSource",true, new HashMap<>());

        // Configure RepayApplyService.getByBizSerial(...).
        final RepayApply repayApply = new RepayApply(Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)), Arrays.asList(new RepayApplyPayItem(PayType.TOUTIAO_PAY, "payInstrumentNo", 0, "extInfo")), "bizSerial", "repayApplyNo", "uid", 0, RepayCategory.STAGE, RepayStatus.INIT, "statusDesc", "requestSource", RepayWay.AUTO_DEDUCT, "repayLockSerial", new HashMap<>(), 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(repayApplyService.getByBizSerial("bizSerial", false)).thenReturn(repayApply);

        // Run the test
        final RepaySubmitResp result = repayApplyApiService.synApplySubmit(req);

        // Verify the results
        Assert.assertNotNull(result);
    }
}
