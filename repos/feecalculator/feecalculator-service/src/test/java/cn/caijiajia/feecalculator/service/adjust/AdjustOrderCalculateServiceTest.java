package cn.caijiajia.feecalculator.service.adjust;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustComponentDetail;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderV1Req;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderV1Resp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.adjust.order.AdjustOrderDownV1Service;
import cn.caijiajia.feecalculator.service.adjust.order.PlanAdjustComponentOrderV1;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Slf4j
public class AdjustOrderCalculateServiceTest extends CommonBaseTest {


    private static final String PATH = "case_data/adjust";

    @InjectMocks
    private AdjustOrderDownV1Service adjustOrderDownV1Service;

    @Mock
    private Configs configs;

    @Override
    public void initData() {
        Mockito.when(configs.getAdjustComponentOrders()).thenReturn(org.assertj.core.util.Lists.newArrayList(
                new PlanAdjustComponentOrderV1(ComponentsEnum.LATE_FEE,1),
                new PlanAdjustComponentOrderV1(ComponentsEnum.INTEREST,2),
                new PlanAdjustComponentOrderV1(ComponentsEnum.EARLY_SETTLE_FEE,3),
                new PlanAdjustComponentOrderV1(ComponentsEnum.AMC_FEE,4),
                new PlanAdjustComponentOrderV1(ComponentsEnum.WARRANTY_FEE,5),
                new PlanAdjustComponentOrderV1(ComponentsEnum.FEE,6)
        ));
    }

    private AdjustOrderV1Req build(int amount) {
        /***
         * 分期号    罚息 滞纳金 利息 保费
         * BT001_1  1   0     50 100 [INTEREST,WARRANTY_FEE]
         * BT001_2  1   0     50 100 [WARRANTY_FEE]
         *
         * BT002_1  1   0     50 100  [INTEREST,WARRANTY_FEE]
         * BT002_2  1   0     50  100 [WARRANTY_FEE]
         *
         */

        AdjustOrderV1Req orderV1Req = new AdjustOrderV1Req();
        orderV1Req.setDirection(DirectionEnum.DOWN);
        orderV1Req.setAmount(amount);
        orderV1Req.setOrderInfoV1Req(Lists.newArrayList());
        orderV1Req.getOrderInfoV1Req().add(build("BT002", DateUtil.addMonths(new Date(), 1)));
        orderV1Req.getOrderInfoV1Req().add(build("BT001", new Date()));
        return orderV1Req;
    }

    @Test
    public void adjustV1Test() {
        List <AdjustOrderV1Req> adjustOrderV1Reqs = loadTestObjArray(PATH, "adjust_req.json", AdjustOrderV1Req.class);
        for (int seqNo = 0; seqNo <= adjustOrderV1Reqs.size() - 1; seqNo++) {
            AdjustOrderV1Req adjustOrderV1Req = loadTestObjArray(PATH, "adjust_req.json", AdjustOrderV1Req.class).get(seqNo);
            AdjustOrderV1Resp result = adjustOrderDownV1Service.adjust(adjustOrderV1Req);
            AdjustOrderV1Resp target = loadTestObjArray(PATH, "adjust_resp.json", AdjustOrderV1Resp.class).get(seqNo);
            try {
                checkResult(result, target);
            } catch (Throwable e) {
                log.warn("对比异常，「seq:{},{}」", seqNo, e.getMessage());
                throw e;
            }
        }
    }

    private static void checkResult(AdjustOrderV1Resp result, AdjustOrderV1Resp target) {
        check(result, target);
        target.getOrderInfoV1Res().forEach(targetOrderResp -> {
            AdjustOrderV1Resp.OrderInfoV1Res resultOrderResp = result.getOrderInfoV1Res()
                    .stream()
                    .filter(e -> targetOrderResp.getOrderNo().equals(e.getOrderNo()))
                    .findFirst().orElse(null);
            check(resultOrderResp, targetOrderResp);
            String msg = String.format("对比异常，「%s, 数据为null」", targetOrderResp.getOrderNo());
            Assert.assertNotNull(msg, resultOrderResp);
            try {
                checkPlanInfoList(resultOrderResp, targetOrderResp);
            } catch (Throwable e) {
                log.warn(String.format("【%s, %s】", targetOrderResp.getOrderNo(), e.getMessage()));
                throw e;
            }
        });
    }

    private static void checkPlanInfoList(AdjustOrderV1Resp.OrderInfoV1Res resultOrderResp, AdjustOrderV1Resp.OrderInfoV1Res targetOrderResp) {
        targetOrderResp.getPlanInfo().forEach(targetPlan ->{
            PlanInfo resultPlan = resultOrderResp.getPlanInfo()
                    .stream()
                    .filter(e -> Objects.equals(targetPlan.getStagePlanNo(), e.getStagePlanNo()))
                    .findFirst().orElse(null);
            check(resultPlan, targetPlan);
            String msg = String.format("对比异常，「%s, 数据为null」", targetPlan.getStagePlanNo());
            Assert.assertNotNull(msg, resultPlan);
            try {
                checkComponentList(resultPlan, targetPlan);
            } catch (Throwable e) {
                log.warn(String.format("【%s, %s】", targetPlan.getStagePlanNo(), e.getMessage()));
                throw e;
            }
        });
    }

    private static void checkComponentList(PlanInfo resultPlan, PlanInfo targetPlan) {
        targetPlan.getAdjustComponentDetails().forEach(targetComp->{
            AdjustComponentDetail resultComp = resultPlan.getAdjustComponentDetails()
                    .stream()
                    .filter(e -> Objects.equals(targetComp.getComponents(), e.getComponents()))
                    .findFirst().orElse(null);
            String msg = String.format("对比异常，「%s,%s, 数据为null」", targetPlan.getStagePlanNo(), targetComp.getComponents());
            Assert.assertNotNull(msg, resultComp);
            check(resultComp, targetComp);
        });
    }

//    private static void check(Object result, Object target) {
//        Arrays.stream(target.getClass().getDeclaredFields()).forEach(field ->{
//            if (field.getType().equals(List.class)) {
//                return;
//            }
//            ReflectionUtils.makeAccessible(field);
//            Object resultVal = ReflectionUtils.getField(field, result);
//            Object targetVal = ReflectionUtils.getField(field, target);
//            String msg = String.format("对比异常，「fileName:%s, 实际：%s，期望：%s」", field.getName(), resultVal, targetVal);
//            Assert.assertEquals(msg, resultVal, targetVal);
//        });
//    }


    @Test
    public void adjustOrderV1() {
        AdjustOrderV1Req orderV1Req = build(52);

        AdjustOrderV1Resp v1Resp = adjustOrderDownV1Service.adjust(orderV1Req);
        Assert.assertNotNull(v1Resp);

        AdjustComponentDetail detail = findComponent(v1Resp, "BT001", "BT001_1", ComponentsEnum.INTEREST);
        Assert.assertTrue(detail.getAmount() == 1);
        detail = findComponent(v1Resp, "BT001", "BT001_1", ComponentsEnum.WARRANTY_FEE);
        Assert.assertTrue(detail.getAmount() == 50);
        detail = findComponent(v1Resp, "BT001", "BT001_2", ComponentsEnum.WARRANTY_FEE);
        Assert.assertTrue(detail.getAmount() == 1);

    }

    @Test
    public void adjustOrderV2() {
        AdjustOrderV1Req orderV1Req = build(101);

        AdjustOrderV1Resp v1Resp = adjustOrderDownV1Service.adjust(orderV1Req);
        Assert.assertNotNull(v1Resp);

        AdjustComponentDetail detail = findComponent(v1Resp, "BT001", "BT001_1", ComponentsEnum.INTEREST);
        Assert.assertTrue(detail.getAmount() == 1);
        detail = findComponent(v1Resp, "BT001", "BT001_1", ComponentsEnum.WARRANTY_FEE);
        Assert.assertTrue(detail.getAmount() == 50);
        detail = findComponent(v1Resp, "BT001", "BT001_2", ComponentsEnum.WARRANTY_FEE);
        Assert.assertTrue(detail.getAmount() == 50);

    }

    @Test
    public void adjustOrderV3() {
        AdjustOrderV1Req orderV1Req = build(202);

        AdjustOrderV1Resp v1Resp = adjustOrderDownV1Service.adjust(orderV1Req);
        Assert.assertNotNull(v1Resp);

        AdjustComponentDetail detail = findComponent(v1Resp, "BT001", "BT001_1", ComponentsEnum.INTEREST);
        Assert.assertTrue(detail.getAmount() == 1);
        detail = findComponent(v1Resp, "BT001", "BT001_1", ComponentsEnum.WARRANTY_FEE);
        Assert.assertTrue(detail.getAmount() == 50);
        detail = findComponent(v1Resp, "BT001", "BT001_2", ComponentsEnum.WARRANTY_FEE);
        Assert.assertTrue(detail.getAmount() == 50);

        detail = findComponent(v1Resp, "BT002", "BT002_1", ComponentsEnum.INTEREST);
        Assert.assertTrue(detail.getAmount() == 1);
        detail = findComponent(v1Resp, "BT002", "BT002_1", ComponentsEnum.WARRANTY_FEE);
        Assert.assertTrue(detail.getAmount() == 50);
        detail = findComponent(v1Resp, "BT002", "BT002_2", ComponentsEnum.WARRANTY_FEE);
        Assert.assertTrue(detail.getAmount() == 50);

    }

    @Test
    public void adjustOrderV4() {
        try {
            AdjustOrderV1Req orderV1Req = build(203);

            AdjustOrderV1Resp v1Resp = adjustOrderDownV1Service.adjust(orderV1Req);
        }catch (CjjClientException ex ){
            Assert.assertEquals("计划调整金额不正确 计划:2.03元 实际可调：2.02元", ex.getMessage());
        }


    }

    public AdjustComponentDetail findComponent(AdjustOrderV1Resp v1Resp, String orderNo, String planNo, ComponentsEnum componentsEnum) {
        AdjustOrderV1Resp.OrderInfoV1Res order = findOrder(v1Resp, orderNo);
        PlanInfo plan = findPlan(order.getPlanInfo(), planNo);
        return findComponent(plan.getAdjustComponentDetails(), componentsEnum);
    }

    private AdjustOrderV1Resp.OrderInfoV1Res findOrder(AdjustOrderV1Resp v1Resp, String orderNo) {
        return v1Resp.getOrderInfoV1Res().stream().filter(it -> it.getOrderNo().equals(orderNo)).findFirst().get();
    }

    private PlanInfo findPlan(List<PlanInfo> planInfo, String planNo) {
        return planInfo.stream().filter(it -> it.getStagePlanNo().equals(planNo)).findFirst().get();
    }

    private AdjustComponentDetail findComponent(List<AdjustComponentDetail> details, ComponentsEnum componentsEnum) {
        return details.stream().filter(it -> it.getComponents().equals(componentsEnum)).findFirst().get();
    }

    private AdjustOrderV1Req.OrderInfoV1 build(String orderNo, Date firstDate) {
        AdjustOrderV1Req.OrderInfoV1 orderInfoV1 = new AdjustOrderV1Req.OrderInfoV1();
        orderInfoV1.setOrderNo(orderNo);
        orderInfoV1.setPlanInfo(Lists.newArrayList());
        List<AdjustOrderV1Req.PlanAdjustComponentV1> a = Lists.newArrayList();
        a.add(new AdjustOrderV1Req.PlanAdjustComponentV1(ComponentsEnum.WARRANTY_FEE, 50));

        List<AdjustOrderV1Req.PlanAdjustComponentV1> b = Lists.newArrayList();
        b.add(new AdjustOrderV1Req.PlanAdjustComponentV1(ComponentsEnum.INTEREST, 50));
        b.add(new AdjustOrderV1Req.PlanAdjustComponentV1(ComponentsEnum.WARRANTY_FEE, 50));

        orderInfoV1.getPlanInfo().add(build(orderNo + "_2", 2, DateUtil.addMonths(firstDate, 1), a));
        orderInfoV1.getPlanInfo().add(build(orderNo + "_1", 1, firstDate, b));

        return orderInfoV1;
    }


    private AdjustOrderV1Req.PlanInfoV1 build(String planNo, Integer stage, Date repaymentDate, List<AdjustOrderV1Req.PlanAdjustComponentV1> planAdjustComponentV1s) {
        AdjustOrderV1Req.PlanInfoV1 planInfoV1 = new AdjustOrderV1Req.PlanInfoV1();
        planInfoV1.setStagePlanNo(planNo);
        planInfoV1.setStageNo(stage);
        planInfoV1.setRepaymentDate(repaymentDate);
        planInfoV1.setInterest(1);
        planInfoV1.setLateFee(0);
        planInfoV1.setFee(50);
        planInfoV1.setWarrantyFee(100);

        planInfoV1.setAdjustDownTotalFee(0);
        planInfoV1.setAdjustDownTotalWarrantyFee(0);
        planInfoV1.setAdjustDownTotalInterest(0);
        planInfoV1.setAdjustDownTotalLateFee(0);

        planInfoV1.setPlanAdjustComponentV1s(planAdjustComponentV1s);

        return planInfoV1;

    }

}
