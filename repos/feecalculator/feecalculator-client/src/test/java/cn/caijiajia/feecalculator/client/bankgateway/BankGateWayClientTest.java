package cn.caijiajia.feecalculator.client.bankgateway;

import cn.caijiajia.bankgateway.common.bo.AmountComponentBo;
import cn.caijiajia.bankgateway.common.bo.TrialStagePlanInfo;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class BankGateWayClientTest {
    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = CjjClientException.class)
    public void transferLightTrialPlan_shouldThrowExceptionWhenInputNull() {
        // 测试空输入异常
        BankGateWayClient.transferLightTrialPlan(null);
    }

    @Test(expected = CjjClientException.class)
    public void transferLightTrialPlan_shouldThrowExceptionWhenInputEmpty() {
        // 测试空列表
        BankGateWayClient.transferLightTrialPlan(Collections.emptyList());
    }

    @Test
    public void transferLightTrialPlan_shouldConvertBasicFieldsCorrectly() {
        // 准备测试数据
        TrialStagePlanInfo stagePlan = new TrialStagePlanInfo();
        stagePlan.setStage(1);
        stagePlan.setPrincipal(1000);
        stagePlan.setInterest(50);
        stagePlan.setRepayDate(DateUtil.conver2Date("20231001"));

        // 执行转换
        List<TrialPlanLightAssetDetail> result =
                BankGateWayClient.transferLightTrialPlan(Collections.singletonList(stagePlan));

        // 验证基础字段
        assertEquals(1, result.size());
        TrialPlanLightAssetDetail detail = result.get(0);
        assertEquals((Integer)1, detail.getStageNo());
        assertEquals((Integer)1000, detail.getPrincipal());
        assertEquals((Integer)50, detail.getInterest());
        assertEquals("20231001", DateUtil.conver2Str(detail.getRepaymentDate()));
    }

    @Test
    public void transferLightTrialPlan_shouldHandleComponentMapping() {
        // 准备测试数据（含费用成分）
        AmountComponentBo warrantyFee = new AmountComponentBo();
        warrantyFee.setType("WARRANTY_FEE");
        warrantyFee.setAmount(200);

        AmountComponentBo merchantFee = new AmountComponentBo();
        merchantFee.setType("MERCHANT_FEE");
        merchantFee.setAmount(150);

        TrialStagePlanInfo stagePlan = new TrialStagePlanInfo();
        stagePlan.setComponentList(Arrays.asList(warrantyFee, merchantFee));

        // 执行转换
        List<TrialPlanLightAssetDetail> result =
                BankGateWayClient.transferLightTrialPlan(Collections.singletonList(stagePlan));

        // 验证费用字段映射
        TrialPlanLightAssetDetail detail = result.get(0);
        assertEquals((Integer)200, detail.getWarrantyFee());
        assertEquals((Integer)150, detail.getMerchantFee());
    }

    @Test
    public void transferLightTrialPlan_shouldIgnoreUnknownComponents() {
        // 准备测试数据（含未知费用类型）
        AmountComponentBo unknownFee = new AmountComponentBo();
        unknownFee.setType("UNKNOWN_FEE");
        unknownFee.setAmount(300);

        TrialStagePlanInfo stagePlan = new TrialStagePlanInfo();
        stagePlan.setComponentList(Collections.singletonList(unknownFee));

        // 执行转换
        List<TrialPlanLightAssetDetail> result =
                BankGateWayClient.transferLightTrialPlan(Collections.singletonList(stagePlan));

        // 验证未知类型未被映射
        TrialPlanLightAssetDetail detail = result.get(0);
        assertEquals(null, detail.getWarrantyFee()); // 默认值
        assertEquals(null, detail.getMerchantFee());  // 默认值
    }

    @Test
    public void transferLightTrialPlan_shouldHandleMultiplePlans() {
        // 准备两个分期计划
        TrialStagePlanInfo plan1 = new TrialStagePlanInfo();
        plan1.setStage(1);
        plan1.setPrincipal(1000);
        plan1.setInterest(50);
        plan1.setRepayDate(DateUtil.conver2Date("20231001"));

        TrialStagePlanInfo plan2 = new TrialStagePlanInfo();
        plan2.setStage(2);
        plan2.setPrincipal(2000);
        plan2.setInterest(100);
        plan2.setRepayDate(DateUtil.conver2Date("20231001"));

        // 执行转换
        List<TrialPlanLightAssetDetail> result =
                BankGateWayClient.transferLightTrialPlan(Arrays.asList(plan1, plan2));

        // 验证数量
        assertEquals(2, result.size());
        // 验证第一个计划
        TrialPlanLightAssetDetail detail1 = result.get(0);
        assertEquals((Integer)1, detail1.getStageNo());
        assertEquals((Integer)1000, detail1.getPrincipal());
        // 验证第二个计划
        TrialPlanLightAssetDetail detail2 = result.get(1);
        assertEquals((Integer)2, detail2.getStageNo());
        assertEquals((Integer)2000, detail2.getPrincipal());
    }

    @Test
    public void transferLightTrialPlan_shouldHandleMixedComponents() {
        // 准备混合费用类型
        AmountComponentBo warrantyFee = new AmountComponentBo();
        warrantyFee.setType("WARRANTY_FEE");
        warrantyFee.setAmount(200);

        AmountComponentBo unknownFee = new AmountComponentBo();
        unknownFee.setType("UNKNOWN_FEE");
        unknownFee.setAmount(300);

        TrialStagePlanInfo stagePlan = new TrialStagePlanInfo();
        stagePlan.setComponentList(Arrays.asList(warrantyFee, unknownFee));

        // 执行转换
        List<TrialPlanLightAssetDetail> result =
                BankGateWayClient.transferLightTrialPlan(Collections.singletonList(stagePlan));

        // 验证只映射已知类型
        TrialPlanLightAssetDetail detail = result.get(0);
        assertEquals((Integer)200, detail.getWarrantyFee()); // 已知类型被映射
        assertEquals(null, detail.getMerchantFee());   // 未知类型被忽略
    }
}
