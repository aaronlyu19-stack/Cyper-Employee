package cn.caijiajia.feecalculator.service.lendtrial;

import cn.caijiajia.feecalculator.common.req.repay.RefundTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RefundTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.RefundTrialOrderResp;
import cn.caijiajia.feecalculator.common.resp.repay.RefundTrialResp;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.service.interest.impl.EqualPrincipalAndFeeService;
import cn.caijiajia.feecalculator.service.repaytrial.RefundTrialService;
import cn.caijiajia.feecalculator.service.repaytrial.impl.EarlySettleByHighestIrr;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-09-10 14:33
 */
public class RefundTrialServiceTest {

    @InjectMocks
    private RefundTrialService refundTrialService;

    @Spy
    private EarlySettleByHighestIrr earlySettleByHighestIrr;
    @Spy
    private EqualPrincipalAndFeeService equalPrincipalAndFeeService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(earlySettleByHighestIrr, "equalPrincipalAndFeeService", equalPrincipalAndFeeService);
    }

    @Test
    public void refundTrialByApr(){
        RefundTrialOrder order = new RefundTrialOrder();
        order.setOrderNo("BT20200910000001");
        order.setFirstInterestDate(DateUtil.convert2Date("2020-08-10", "yyyy-MM-dd"));
        order.setRepayDate(DateUtil.convert2Date("2020-10-08", "yyyy-MM-dd"));
        order.setTotalStage(12);
        order.setPrincipal(100000);

        List<OrdersInfo.PlanInfo> originalStagePlans = Lists.newArrayList();
        originalStagePlans.add(buildPlanInfo(1, 7776, 1250, 591, 211, DateUtil.convert2Date("2020-09-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(2, 7873, 1061, 0, 0, DateUtil.convert2Date("2020-10-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(3, 7971, 0, 0, 0, DateUtil.convert2Date("2020-11-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(4, 8071, 0, 0, 0, DateUtil.convert2Date("2020-12-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(5, 8172, 0, 0, 0, DateUtil.convert2Date("2021-01-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(6, 8274, 0, 0, 0, DateUtil.convert2Date("2021-02-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(7, 8378, 0, 0, 0, DateUtil.convert2Date("2021-03-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(8, 8482, 0, 0, 0, DateUtil.convert2Date("2021-04-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(9, 8588, 0, 0, 0, DateUtil.convert2Date("2021-05-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(10, 8696, 0, 0, 0, DateUtil.convert2Date("2021-06-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(11, 8804, 0, 0, 0, DateUtil.convert2Date("2021-07-10", "yyyy-MM-dd")));
        originalStagePlans.add(buildPlanInfo(12, 8914, 0, 0, 0, DateUtil.convert2Date("2021-08-10", "yyyy-MM-dd")));

        order.setOriginalStagePlans(originalStagePlans);

//        RefundTrialOrderResp resp = refundTrialService.refundTrialByApr(order);

//        assertThat(resp.getThroughInterestRefundAmount(), is(335));

//        System.out.println(resp.getNotThroughInterestRefundAmount());
    }

    private OrdersInfo.PlanInfo buildPlanInfo(int stage, int principal, int fee, int warranty, int interest, Date repaymentDate){
        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();
        planInfo.setStageNo(stage);
        planInfo.setPrincipal(principal);
        planInfo.setFee(fee);
        planInfo.setWarrantyFee(warranty);
        planInfo.setInterest(interest);
        planInfo.setAmount(principal + fee + warranty + interest);
        planInfo.setRepaymentDate(repaymentDate);
        return planInfo;
    }


    @Test
    public void testAmcRefundTrial(){
        RefundTrialReq refundTrialReq = JSONObject.parseObject("{\"repayStageOrders\":[{\"annualFeeRate\":0.3599,\"firstInterestDate\":1753200000000,\"fundFeeRateLimit\":0.359900000000000,\"fundRate\":0.06500000,\"isBill\":false,\"orderNo\":\"CH202507231000024\",\"originalStagePlans\":[{\"amcFee\":607,\"amount\":16621,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16621,\"repaidAt\":1756137600000,\"repaymentDate\":1761148800000,\"stageNo\":3,\"stagePlanNo\":\"CH2025072310000240602\",\"warrantyFee\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":607,\"amount\":17767,\"compoundInterest\":0,\"fee\":45,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":985,\"principal\":16531,\"repaidAt\":1756137600000,\"repaymentDate\":1758556800000,\"stageNo\":2,\"stagePlanNo\":\"CH2025072310000240601\",\"warrantyFee\":122,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":607,\"amount\":16801,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16801,\"repaidAt\":1756137600000,\"repaymentDate\":1766419200000,\"stageNo\":5,\"stagePlanNo\":\"CH2025072310000240604\",\"warrantyFee\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":607,\"amount\":16711,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16711,\"repaidAt\":1756137600000,\"repaymentDate\":1763827200000,\"stageNo\":4,\"stagePlanNo\":\"CH2025072310000240603\",\"warrantyFee\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":607,\"amount\":19459,\"compoundInterest\":0,\"fee\":542,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":1000,\"principal\":16442,\"repaidAt\":1756137600000,\"repaymentDate\":1755878400000,\"stageNo\":1,\"stagePlanNo\":\"CH2025072310000240600\",\"warrantyFee\":868,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":608,\"amount\":16894,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":608,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16894,\"repaidAt\":1756137600000,\"repaymentDate\":1769097600000,\"stageNo\":6,\"stagePlanNo\":\"CH2025072310000240605\",\"warrantyFee\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0}],\"penRate\":0.00098600,\"principal\":100000,\"refundCalcMethod\":\"HB\",\"repayDate\":1756137600000,\"riskIntRate\":0.35990000,\"totalStage\":6}]}", RefundTrialReq.class);
        RefundTrialResp resultResp = refundTrialService.refundTrial(refundTrialReq);
        RefundTrialResp targetResp = JSONObject.parseObject("{\"orderRespList\":[{\"maxLimitAmt\":103302,\"notThroughInterestRefundAmount\":1000,\"orderNo\":\"CH202507231000024\",\"orderSettleRate\":0.339797735355960,\"throughInterestRefundAmount\":951}]}", RefundTrialResp.class);
        targetResp.getOrderRespList().forEach(
                targetOrder -> {
                    RefundTrialOrderResp resultOrder = resultResp.getOrderRespList().stream().filter(result -> targetOrder.getOrderNo().equals(result.getOrderNo())).findFirst().orElseThrow(CjjClientException::new);
                    Assert.assertEquals(targetOrder.getNotThroughInterestRefundAmount(), resultOrder.getNotThroughInterestRefundAmount());
                    Assert.assertEquals(targetOrder.getThroughInterestRefundAmount(), resultOrder.getThroughInterestRefundAmount());
                    Assert.assertEquals(targetOrder.getMaxLimitAmt(), resultOrder.getMaxLimitAmt());
                }
        );
    }
    @Test
    public void testRefundTrialOverdueOver90(){
        RefundTrialReq refundTrialReq = JSONObject.parseObject("{\"repayStageOrders\":[{\"annualFeeRate\":0.3599,\"firstInterestDate\":1753200000000,\"fundFeeRateLimit\":0.359900000000000,\"fundRate\":0.06500000,\"isBill\":false,\"orderNo\":\"CH202507231000024\",\"originalStagePlans\":[{\"amcFee\":607,\"amount\":16621,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16621,\"repaidAt\":1756137600000,\"repaymentDate\":1761148800000,\"stageNo\":3,\"stagePlanNo\":\"CH2025072310000240602\",\"warrantyFee\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":607,\"amount\":17767,\"compoundInterest\":0,\"fee\":45,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":985,\"principal\":16531,\"repaidAt\":1756137600000,\"repaymentDate\":1758556800000,\"stageNo\":2,\"stagePlanNo\":\"CH2025072310000240601\",\"warrantyFee\":122,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":607,\"amount\":16801,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16801,\"repaidAt\":1756137600000,\"repaymentDate\":1766419200000,\"stageNo\":5,\"stagePlanNo\":\"CH2025072310000240604\",\"warrantyFee\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":607,\"amount\":16711,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16711,\"repaidAt\":1756137600000,\"repaymentDate\":1763827200000,\"stageNo\":4,\"stagePlanNo\":\"CH2025072310000240603\",\"warrantyFee\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":607,\"amount\":19459,\"compoundInterest\":0,\"fee\":542,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":607,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":1000,\"principal\":16442,\"repaidAt\":1756137600000,\"repaymentDate\":1755878400000,\"stageNo\":1,\"stagePlanNo\":\"CH2025072310000240600\",\"warrantyFee\":868,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0},{\"amcFee\":608,\"amount\":17894,\"compoundInterest\":0,\"fee\":0,\"interest\":1000,\"lateFee\":0,\"leftAmcFee\":608,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16894,\"repaidAt\":1856137600000,\"repaymentDate\":1769097600000,\"stageNo\":6,\"stagePlanNo\":\"CH2025072310000240605\",\"warrantyFee\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0}],\"penRate\":0.00098600,\"principal\":100000,\"refundCalcMethod\":\"HB\",\"repayDate\":1756137600000,\"riskIntRate\":0.35990000,\"totalStage\":6}]}", RefundTrialReq.class);
        RefundTrialResp resultResp = refundTrialService.refundTrial(refundTrialReq);
        RefundTrialResp targetResp = JSONObject.parseObject("{\"orderRespList\":[{\"maxLimitAmt\":103302,\"notThroughInterestRefundAmount\":2000,\"orderNo\":\"CH202507231000024\",\"orderSettleRate\":0.339797735355960,\"throughInterestRefundAmount\":452}]}", RefundTrialResp.class);
        targetResp.getOrderRespList().forEach(
                targetOrder -> {
                    RefundTrialOrderResp resultOrder = resultResp.getOrderRespList().stream().filter(result -> targetOrder.getOrderNo().equals(result.getOrderNo())).findFirst().orElseThrow(CjjClientException::new);
                    Assert.assertEquals(targetOrder.getNotThroughInterestRefundAmount(), resultOrder.getNotThroughInterestRefundAmount());
                    Assert.assertEquals(targetOrder.getThroughInterestRefundAmount(), resultOrder.getThroughInterestRefundAmount());
                    Assert.assertEquals(targetOrder.getMaxLimitAmt(), resultOrder.getMaxLimitAmt());
                }
        );
    }
}
