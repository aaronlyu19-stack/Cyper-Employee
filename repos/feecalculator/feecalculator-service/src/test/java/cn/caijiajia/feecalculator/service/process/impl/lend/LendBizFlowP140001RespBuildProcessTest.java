package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.feecalculator.common.v2.bo.SubTrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.v2.loantrial.LoanTrialService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;

public class LendBizFlowP140001RespBuildProcessTest {

    static List<TrialStagePlan> trialStagePlans;
    static List<SubTrialStagePlan> subTrialStagePlans;
    static LoanTrialBo loanTrialBo;
    static String msg;

    static {
        LendRule lendRule = LendRule.builder().build();
        lendRule.setDoubleGuaranteeFeePointcut(BigDecimal.valueOf(23.99));
        loanTrialBo = LoanTrialBo.builder()
                .principal(100000)
                .totalStage(3)
                .lendRule(lendRule)
                .build();
    }

    @Test
    public void calcSubPlans1() {
        msg = "有券无调整,券优惠<保2";
        // 无券无调整，保1：785，保2：621
        trialStagePlans = JSONObject.parseArray("[{\"principal\":33057,\"originalPrincipal\":33057,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":833,\"originalInterest\":833,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":1,\"repaymentDate\":1640966400000,\"cutInterestRates\":56},{\"principal\":33332,\"originalPrincipal\":33332,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":558,\"originalInterest\":558,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":2,\"repaymentDate\":1643644800000,\"cutInterestRates\":56},{\"principal\":33611,\"originalPrincipal\":33611,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":280,\"originalInterest\":280,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35297,\"originalTotalAmount\":35297,\"stageNo\":3,\"repaymentDate\":1646064000000,\"cutInterestRates\":56}]", TrialStagePlan.class);
        subTrialStagePlans = LoanTrialService.calcSubPlans(loanTrialBo, trialStagePlans);
        System.out.println(msg + ":" + JSONObject.toJSONString(subTrialStagePlans));
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeIn().intValue(), 785);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeIn().intValue(), 785);
    }

    @Test
    public void calcSubPlans2() {
        msg = "有券无调整,券优惠<保2";
        // 有券无调整,券优惠小于保2,券500
        trialStagePlans = JSONObject.parseArray("[{\"principal\":33057,\"originalPrincipal\":33057,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":833,\"originalInterest\":833,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":906,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":500,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":34796,\"originalTotalAmount\":35296,\"stageNo\":1,\"repaymentDate\":1640966400000,\"cutInterestRates\":56},{\"principal\":33332,\"originalPrincipal\":33332,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":558,\"originalInterest\":558,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":2,\"repaymentDate\":1643644800000,\"cutInterestRates\":56},{\"principal\":33611,\"originalPrincipal\":33611,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":280,\"originalInterest\":280,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35297,\"originalTotalAmount\":35297,\"stageNo\":3,\"repaymentDate\":1646064000000,\"cutInterestRates\":56}]", TrialStagePlan.class);
        subTrialStagePlans = LoanTrialService.calcSubPlans(loanTrialBo, trialStagePlans);
        System.out.println(msg + ":" + JSONObject.toJSONString(subTrialStagePlans));
        Assert.assertEquals(msg, subTrialStagePlans.get(0).getCoupGuarFeeOut().intValue(), 500);
        Assert.assertEquals(msg, subTrialStagePlans.get(0).getCoupGuarFeeIn().intValue(), 0);
        Assert.assertEquals(msg, subTrialStagePlans.get(0).getOrigSchdGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg, subTrialStagePlans.get(0).getOrigSchdGuarFeeIn().intValue(), 785);
        Assert.assertEquals(msg, subTrialStagePlans.get(0).getSchdTotalGuarFeeOut().intValue(), 121);
        Assert.assertEquals(msg, subTrialStagePlans.get(0).getSchdTotalGuarFeeIn().intValue(), 785);
    }
    @Test
    public void calcSubPlans3() {
        msg = "有券无调整,券优惠>保2";
        // 有券无调整,券优>保2，券1000
        trialStagePlans = JSONObject.parseArray("[{\"principal\":33057,\"originalPrincipal\":33057,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":833,\"originalInterest\":833,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":1000,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":34296,\"originalTotalAmount\":35296,\"stageNo\":1,\"repaymentDate\":1640966400000,\"cutInterestRates\":56},{\"principal\":33332,\"originalPrincipal\":33332,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":558,\"originalInterest\":558,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":2,\"repaymentDate\":1643644800000,\"cutInterestRates\":56},{\"principal\":33611,\"originalPrincipal\":33611,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":280,\"originalInterest\":280,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35297,\"originalTotalAmount\":35297,\"stageNo\":3,\"repaymentDate\":1646064000000,\"cutInterestRates\":56}]", TrialStagePlan.class);
        subTrialStagePlans = LoanTrialService.calcSubPlans(loanTrialBo, trialStagePlans);
        System.out.println(msg + ":" + JSONObject.toJSONString(subTrialStagePlans));
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeIn().intValue(), 379);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeIn().intValue(), 785);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeOut().intValue(), 0);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeIn().intValue(), 406);
    }

    @Test
    public void calcSubPlans4() {
        msg = "有券有调整,券<保2，券+调<保2";
        // 有券有调整,券<保2，券+调<保2，券200，调300
        trialStagePlans = JSONObject.parseArray("[{\"principal\":33057,\"originalPrincipal\":33057,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":833,\"originalInterest\":833,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":906,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":200,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":300,\"totalAmount\":34796,\"originalTotalAmount\":35296,\"stageNo\":1,\"repaymentDate\":1640966400000,\"cutInterestRates\":56},{\"principal\":33332,\"originalPrincipal\":33332,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":558,\"originalInterest\":558,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":2,\"repaymentDate\":1643644800000,\"cutInterestRates\":56},{\"principal\":33611,\"originalPrincipal\":33611,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":280,\"originalInterest\":280,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35297,\"originalTotalAmount\":35297,\"stageNo\":3,\"repaymentDate\":1646064000000,\"cutInterestRates\":56}]", TrialStagePlan.class);
        subTrialStagePlans = LoanTrialService.calcSubPlans(loanTrialBo, trialStagePlans);
        System.out.println(msg + ":" + JSONObject.toJSONString(subTrialStagePlans));
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeOut().intValue(), 200);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeIn().intValue(), 0);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getAdjGuarFeeOut().intValue(), 300);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getAdjGuarFeeIn().intValue(), 0);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeIn().intValue(), 785);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeOut().intValue(), 121);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeIn().intValue(), 785);
    }

    @Test
    public void calcSubPlans5(){
        msg = "有券有调整,券<保2，券+调>保2";
        // 有券有调整,券<保2，券+调>保2，券200，调800
        trialStagePlans = JSONObject.parseArray("[{\"principal\":33057,\"originalPrincipal\":33057,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":833,\"originalInterest\":833,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":200,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":800,\"totalAmount\":34296,\"originalTotalAmount\":35296,\"stageNo\":1,\"repaymentDate\":1640966400000,\"cutInterestRates\":56},{\"principal\":33332,\"originalPrincipal\":33332,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":558,\"originalInterest\":558,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":2,\"repaymentDate\":1643644800000,\"cutInterestRates\":56},{\"principal\":33611,\"originalPrincipal\":33611,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":280,\"originalInterest\":280,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35297,\"originalTotalAmount\":35297,\"stageNo\":3,\"repaymentDate\":1646064000000,\"cutInterestRates\":56}]", TrialStagePlan.class);
        subTrialStagePlans = LoanTrialService.calcSubPlans(loanTrialBo, trialStagePlans);
        System.out.println(msg + ":" + JSONObject.toJSONString(subTrialStagePlans));
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeOut().intValue(), 200);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeIn().intValue(), 0);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getAdjGuarFeeOut().intValue(), 421);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getAdjGuarFeeIn().intValue(), 379);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeIn().intValue(), 785);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeOut().intValue(), 0);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeIn().intValue(), 406);
    }

    @Test
    public void calcSubPlans6(){
        msg = "有券有调整,券>保2，券+调>保2";
        // 有券有调整,券>保2，券+调>保2，券800，调200
        trialStagePlans = JSONObject.parseArray("[{\"principal\":33057,\"originalPrincipal\":33057,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":833,\"originalInterest\":833,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":800,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":200,\"totalAmount\":34296,\"originalTotalAmount\":35296,\"stageNo\":1,\"repaymentDate\":1640966400000,\"cutInterestRates\":56},{\"principal\":33332,\"originalPrincipal\":33332,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":558,\"originalInterest\":558,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":2,\"repaymentDate\":1643644800000,\"cutInterestRates\":56},{\"principal\":33611,\"originalPrincipal\":33611,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":280,\"originalInterest\":280,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35297,\"originalTotalAmount\":35297,\"stageNo\":3,\"repaymentDate\":1646064000000,\"cutInterestRates\":56}]", TrialStagePlan.class);
        subTrialStagePlans = LoanTrialService.calcSubPlans(loanTrialBo, trialStagePlans);
        System.out.println(msg + ":" + JSONObject.toJSONString(subTrialStagePlans));
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeIn().intValue(), 179);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getAdjGuarFeeOut().intValue(), 0);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getAdjGuarFeeIn().intValue(), 200);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeIn().intValue(), 785);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeOut().intValue(), 0);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeIn().intValue(), 406);
    }
    @Test
    public void calcSubPlans7(){
        msg = "有券有调整,券>保2，券+调=保1+保2";
        // 有券有调整,券>保2，券+调=保1+保2，券800，调606
        trialStagePlans = JSONObject.parseArray("[{\"principal\":33057,\"originalPrincipal\":33057,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":833,\"originalInterest\":833,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":0,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":800,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":606,\"totalAmount\":34296,\"originalTotalAmount\":35296,\"stageNo\":1,\"repaymentDate\":1640966400000,\"cutInterestRates\":56},{\"principal\":33332,\"originalPrincipal\":33332,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":558,\"originalInterest\":558,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":2,\"repaymentDate\":1643644800000,\"cutInterestRates\":56},{\"principal\":33611,\"originalPrincipal\":33611,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":280,\"originalInterest\":280,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35297,\"originalTotalAmount\":35297,\"stageNo\":3,\"repaymentDate\":1646064000000,\"cutInterestRates\":56}]", TrialStagePlan.class);
        subTrialStagePlans = LoanTrialService.calcSubPlans(loanTrialBo, trialStagePlans);
        System.out.println(msg + ":" + JSONObject.toJSONString(subTrialStagePlans));
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getCoupGuarFeeIn().intValue(), 179);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getAdjGuarFeeOut().intValue(), 0);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getAdjGuarFeeIn().intValue(), 606);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeOut().intValue(), 621);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getOrigSchdGuarFeeIn().intValue(), 785);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeOut().intValue(), 0);
        Assert.assertEquals(msg,subTrialStagePlans.get(0).getSchdTotalGuarFeeIn().intValue(), 0);
    }

    /**
     * 返现金额不为0
     */
    @Test
    public void calcRealAnnualFeeRateWithoutRebateAmountTest1(){
        msg = "返现金额不为0";
        // 有券有调整,券>保2，券+调=保1+保2，券800，调606
        trialStagePlans = JSONObject.parseArray("[{\"principal\":33057,\"originalPrincipal\":33057,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":50,\"interest\":833,\"originalInterest\":833,\"couponInterest\":0,\"schdTotRebateInterest\":50,\"adjustInterest\":0,\"warrantyFee\":0,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":800,\"schdTotRebateWarrantyFee\":50,\"adjustWarrantyFee\":606,\"totalAmount\":34296,\"originalTotalAmount\":35296,\"stageNo\":1,\"repaymentDate\":1640966400000,\"cutInterestRates\":56},{\"principal\":33332,\"originalPrincipal\":33332,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":558,\"originalInterest\":558,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":2,\"repaymentDate\":1643644800000,\"cutInterestRates\":56},{\"principal\":33611,\"originalPrincipal\":33611,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":200,\"adjustPrincipal\":0,\"interest\":280,\"originalInterest\":280,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35297,\"originalTotalAmount\":35297,\"stageNo\":3,\"repaymentDate\":1646064000000,\"cutInterestRates\":56}]", TrialStagePlan.class);
        BigDecimal realRateWithRebateAmount = LoanTrialService.calcRealAnnualFeeRateWithRebateAmount(trialStagePlans);
        BigDecimal realRate = LoanTrialService.calcRealAnnualFeeRate(trialStagePlans);
        System.out.println(msg + ",realRateWithRebateAmount:" + realRateWithRebateAmount + "realRate:" + realRate);
        Assert.assertNotEquals(msg,realRate, realRateWithRebateAmount);

    }

    /**
     * 返现金额为0
     */
    @Test
    public void calcRealAnnualFeeRateWithoutRebateAmountTest2(){
        msg = "返现金额为0";
        // 有券有调整,券>保2，券+调=保1+保2，券800，调606
        trialStagePlans = JSONObject.parseArray("[{\"principal\":33057,\"originalPrincipal\":33057,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":833,\"originalInterest\":833,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":0,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":800,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":606,\"totalAmount\":34296,\"originalTotalAmount\":35296,\"stageNo\":1,\"repaymentDate\":1640966400000,\"cutInterestRates\":56},{\"principal\":33332,\"originalPrincipal\":33332,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":558,\"originalInterest\":558,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35296,\"originalTotalAmount\":35296,\"stageNo\":2,\"repaymentDate\":1643644800000,\"cutInterestRates\":56},{\"principal\":33611,\"originalPrincipal\":33611,\"couponPrincipal\":0,\"schdTotRebatePrincipal\":0,\"adjustPrincipal\":0,\"interest\":280,\"originalInterest\":280,\"couponInterest\":0,\"schdTotRebateInterest\":0,\"adjustInterest\":0,\"warrantyFee\":1406,\"originalWarrantyFee\":1406,\"couponWarrantyFee\":0,\"schdTotRebateWarrantyFee\":0,\"adjustWarrantyFee\":0,\"totalAmount\":35297,\"originalTotalAmount\":35297,\"stageNo\":3,\"repaymentDate\":1646064000000,\"cutInterestRates\":56}]", TrialStagePlan.class);
        BigDecimal realRateWithRebateAmount = LoanTrialService.calcRealAnnualFeeRateWithRebateAmount(trialStagePlans);
        BigDecimal realRate = LoanTrialService.calcRealAnnualFeeRate(trialStagePlans);
        System.out.println(msg + ",realRateWithRebateAmount:" + realRateWithRebateAmount + "realRate:" + realRate);
        Assert.assertEquals(msg,realRate, realRateWithRebateAmount);

    }
}