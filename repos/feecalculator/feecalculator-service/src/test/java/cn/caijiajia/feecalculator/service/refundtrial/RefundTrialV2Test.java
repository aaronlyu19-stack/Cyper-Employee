package cn.caijiajia.feecalculator.service.refundtrial;

import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.v2.bo.RefundConfig;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialOrderResp;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.v2.repaytrial.FundCoreService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.RepaymentTrialService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.compress.utils.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

public class RefundTrialV2Test extends CommonBaseTest {

    @InjectMocks
    private RepaymentTrialService repaymentTrialService;
    @Mock
    private FundCoreService fundCoreService;

    @Test
    public void refundConfigTest() {
        List<RefundTrialOrderV2> repayStageOrders = Lists.newArrayList();
        RefundTrialOrderV2 refundTrialOrderV2 = new RefundTrialOrderV2();
        repayStageOrders.add(refundTrialOrderV2);
        refundTrialOrderV2.setOrderNo("xxxxx");
        refundTrialOrderV2.setProductCd(Constants.BT_ANY_REPAY_PRODUCT_CD);

        mockConfig();

        Map<String, RefundConfig> refundConfigMap = ReflectionTestUtils.invokeMethod(repaymentTrialService, "getStringRefundConfig", repayStageOrders);
        System.out.println(JSONObject.toJSONString(refundConfigMap));
    }

    private void mockConfig() {
        RefundConfig refundConfig = RefundConfig.builder()
                .refundRule("THROUGH_INTEREST")
                .minRefundLimit(50)
                .refundFlag(true)
                .build();
        Mockito.when(fundCoreService.getRefundLimit(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(refundConfig);
    }


//    @Test
//    public void testAmcRefundTrial(){
//        mockConfig();
//        RefundTrialReqV2 refundTrialReqV2 = JSONObject.parseObject("{\"repayStageOrders\":[{\"annualFeeRate\":0.3599,\"assetId\":\"FMXWDBANK_YLC_36\",\"bank\":\"FMXWDBANK\",\"calculatorVersion\":\"ALL_IRR\",\"firstInterestDate\":1753200000000,\"isBill\":false,\"orderNo\":\"CH202507231000024\",\"originalStagePlans\":[{\"amcFee\":0,\"amount\":16621,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":0,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16621,\"repaidAt\":1756137600000,\"repaymentDate\":1761148800000,\"stageNo\":3,\"stagePlanNo\":\"CH2025072310000240602\",\"warrantyFee\":0},{\"amcFee\":84,\"amount\":17767,\"compoundInterest\":0,\"fee\":45,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":0,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":985,\"principal\":16531,\"repaidAt\":1756137600000,\"repaymentDate\":1758556800000,\"stageNo\":2,\"stagePlanNo\":\"CH2025072310000240601\",\"warrantyFee\":122},{\"amcFee\":0,\"amount\":16801,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":0,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16801,\"repaidAt\":1756137600000,\"repaymentDate\":1766419200000,\"stageNo\":5,\"stagePlanNo\":\"CH2025072310000240604\",\"warrantyFee\":0},{\"amcFee\":0,\"amount\":16711,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":0,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16711,\"repaidAt\":1756137600000,\"repaymentDate\":1763827200000,\"stageNo\":4,\"stagePlanNo\":\"CH2025072310000240603\",\"warrantyFee\":0},{\"amcFee\":607,\"amount\":18459,\"compoundInterest\":0,\"fee\":542,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":0,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16442,\"repaidAt\":1756137600000,\"repaymentDate\":1755878400000,\"stageNo\":1,\"stagePlanNo\":\"CH2025072310000240600\",\"warrantyFee\":868},{\"amcFee\":0,\"amount\":16894,\"compoundInterest\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmcFee\":0,\"leftAmount\":0,\"leftCompoundInterest\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":16894,\"repaidAt\":1756137600000,\"repaymentDate\":1769097600000,\"stageNo\":6,\"stagePlanNo\":\"CH2025072310000240605\",\"warrantyFee\":0}],\"principal\":100000,\"productCd\":\"CASH\",\"repayDate\":1756137600000,\"settleConfigs\":{\"couponEffectiveType\":\"REBATE\"},\"totalStage\":6}]}", RefundTrialReqV2.class);
//        RefundTrialRespV2 resultResp = repaymentTrialService.refundTrial(refundTrialReqV2);
//        RefundTrialRespV2 targetResp = JSONObject.parseObject("{\"orderRespList\":[{\"fundFeeRateLimit\":0.359900000000000,\"maxLimitAmt\":103302,\"minRefundLimit\":50,\"notThroughInterestRefundAmount\":1000,\"orderNo\":\"CH202507231000024\",\"orderSettleRate\":0.339797735355960,\"refundAmount\":951,\"refundFlag\":true,\"refundRule\":\"THROUGH_INTEREST\",\"throughInterestRefundAmount\":951}]}", RefundTrialRespV2.class);
//        targetResp.getOrderRespList().forEach(
//                targetOrder -> {
//                    RefundTrialOrderResp resultOrder = resultResp.getOrderRespList().stream().filter(result -> targetOrder.getOrderNo().equals(result.getOrderNo())).findFirst().orElseThrow(CjjClientException::new);
//                    Assert.assertEquals(targetOrder.getRefundAmount(), resultOrder.getRefundAmount());
//                    Assert.assertEquals(targetOrder.getNotThroughInterestRefundAmount(), resultOrder.getNotThroughInterestRefundAmount());
//                    Assert.assertEquals(targetOrder.getThroughInterestRefundAmount(), resultOrder.getThroughInterestRefundAmount());
//                }
//        );
//    }


   /* @InjectMocks
    private FundCoreService fundCoreService;
    @Mock
    private Configs configs;
    @Mock
    private  OrderInfoService orderInfoService;

    @Test
    public void refundConfigTest_002() {
        String aa = "yyyy-MM-dd";
        String start = "2022-04-10";
        String end = "2022-04-12";
        String first = "2022-04-10";
        Date firstInterestDate = DateUtil.convert2Date(first, aa);
        String bank = "zyxj";
        String assetId = "zyxj";
        String key = bank+ "-" + assetId;

        Map<String, AccountingProcess> accountingProcessMap = new HashMap<>();
        AccountingProcess accountingProcess = new AccountingProcess();
        AccountingProcess.MulRefundConfigV2 mulRefundConfigV2 = new AccountingProcess.MulRefundConfigV2();
        mulRefundConfigV2.setMinRefundLimit(new BigDecimal(0.2399));
        List<AccountingProcess.RefundRuleEffectiveTime> refundRuleEffectiveTime = new ArrayList<>();
        AccountingProcess.RefundRuleEffectiveTime reTime = new AccountingProcess.RefundRuleEffectiveTime();
        reTime.setRefundEffectiveStartTime(start);
        reTime.setRefundEffectiveEndTime(end);
        reTime.setRefundFlag(true);
        reTime.setRefundRule("test_mxy");
        refundRuleEffectiveTime.add(reTime);
        mulRefundConfigV2.setRefundRuleEffectiveTime(refundRuleEffectiveTime);
        accountingProcess.setMulRefundConfigV2(mulRefundConfigV2);

        AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig = new AccountingProcess.EarlySettleFeeConfig();
        List<AccountingProcess.FeeRuleEffectiveTime> feeRuleEffectiveTimes = new ArrayList<>();
        AccountingProcess.FeeRuleEffectiveTime time = new AccountingProcess.FeeRuleEffectiveTime();
        time.setEffectiveStartTime(start);
        time.setEffectiveEndTime(end);
        time.setFundFeeLimit(new BigDecimal(10.01));
        feeRuleEffectiveTimes.add(time);
        earlySettleFeeConfig.setFeeRuleEffectiveTimes(feeRuleEffectiveTimes);
        accountingProcess.setEarlySettleFeeConfig(earlySettleFeeConfig);
        accountingProcessMap.put(key,accountingProcess);

        Mockito.when(configs.getAccountingProcess()).thenReturn(accountingProcessMap);

        RefundConfig refundConfig = fundCoreService.getRefundLimit(bank, assetId, firstInterestDate);
        Assert.assertEquals(refundConfig.getRefundFlag(), true);
        Assert.assertEquals(refundConfig.getRefundRule(), "test_mxy");

    }*/
}
